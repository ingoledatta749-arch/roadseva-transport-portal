
package com.roadseva.service.impl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.roadseva.dto.VehicleInsuranceRequest;
import com.roadseva.dto.VehicleInsuranceResponse;
import com.roadseva.entity.User;
import com.roadseva.entity.VehicleInsurance;
import com.roadseva.entity.VehicleRegistration;
import com.roadseva.repository.UserRepository;
import com.roadseva.repository.VehicleInsuranceRepository;
import com.roadseva.repository.VehicleRegistrationRepository;
import com.roadseva.service.VehicleInsuranceService;

@Service
@Transactional
public class VehicleInsuranceServiceImpl implements VehicleInsuranceService {

    private final VehicleInsuranceRepository insuranceRepository;
    private final VehicleRegistrationRepository vehicleRepository;
    private final UserRepository userRepository;

    public VehicleInsuranceServiceImpl(
            VehicleInsuranceRepository insuranceRepository,
            VehicleRegistrationRepository vehicleRepository,
            UserRepository userRepository) {

        this.insuranceRepository = insuranceRepository;
        this.vehicleRepository = vehicleRepository;
        this.userRepository = userRepository;
    }

    // Find user by email
    private User getUser(String email) {

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));
    }

    // Check admin role
    private void checkAdmin(User user) {

        if (!"ADMIN".equals(user.getRole())) {
            throw new RuntimeException(
                    "Only admin can perform this operation");
        }
    }

    // Find insurance by ID
    private VehicleInsurance getInsurance(Long insuranceId) {

        return insuranceRepository.findById(insuranceId)
                .orElseThrow(() ->
                        new RuntimeException("Insurance not found"));
    }

    // Automatically update expired insurance
    private void updateExpiryStatus(VehicleInsurance insurance) {

        if (insurance.getExpiryDate() != null
                && insurance.getExpiryDate().isBefore(LocalDate.now())
                && !"REJECTED".equals(insurance.getInsuranceStatus())
                && !"EXPIRED".equals(insurance.getInsuranceStatus())) {

            insurance.setInsuranceStatus("EXPIRED");

            insuranceRepository.save(insurance);
        }
    }

    // Citizen: Add vehicle insurance
    @Override
    public VehicleInsuranceResponse addInsurance(
            VehicleInsuranceRequest request,
            String citizenEmail) {

        if (request.getVehicleId() == null) {
            throw new RuntimeException("Vehicle ID is required");
        }

        if (request.getInsuranceCompany() == null
                || request.getInsuranceCompany().isBlank()) {
            throw new RuntimeException(
                    "Insurance company is required");
        }

        if (request.getPolicyNumber() == null
                || request.getPolicyNumber().isBlank()) {
            throw new RuntimeException("Policy number is required");
        }

        if (request.getPolicyType() == null
                || request.getPolicyType().isBlank()) {
            throw new RuntimeException("Policy type is required");
        }

        if (request.getStartDate() == null
                || request.getExpiryDate() == null) {
            throw new RuntimeException(
                    "Insurance start date and expiry date are required");
        }

        if (request.getExpiryDate().isBefore(request.getStartDate())) {
            throw new RuntimeException(
                    "Expiry date cannot be before start date");
        }

        if (request.getInsuredAmount() == null
                || request.getInsuredAmount().signum() <= 0) {
            throw new RuntimeException(
                    "Insured amount must be greater than zero");
        }

        if (request.getPremiumAmount() == null
                || request.getPremiumAmount().signum() <= 0) {
            throw new RuntimeException(
                    "Premium amount must be greater than zero");
        }

        if (insuranceRepository.existsByPolicyNumber(
                request.getPolicyNumber())) {
            throw new RuntimeException(
                    "Policy number already exists");
        }

        User citizen = getUser(citizenEmail);

        VehicleRegistration vehicle = vehicleRepository
                .findById(request.getVehicleId())
                .orElseThrow(() ->
                        new RuntimeException("Vehicle not found"));

        if (!vehicle.getCitizen().getUserId()
                .equals(citizen.getUserId())) {
            throw new RuntimeException(
                    "You are not authorized to add insurance for this vehicle");
        }

        if (!"APPROVED".equals(vehicle.getStatus())) {
            throw new RuntimeException(
                    "Vehicle registration must be approved first");
        }

        VehicleInsurance insurance = new VehicleInsurance();

        insurance.setVehicle(vehicle);
        insurance.setInsuranceCompany(
                request.getInsuranceCompany().trim());
        insurance.setPolicyNumber(
                request.getPolicyNumber().trim());
        insurance.setPolicyType(
                request.getPolicyType().trim());
        insurance.setStartDate(request.getStartDate());
        insurance.setExpiryDate(request.getExpiryDate());
        insurance.setInsuredAmount(request.getInsuredAmount());
        insurance.setPremiumAmount(request.getPremiumAmount());
        insurance.setInsuranceStatus("PENDING");

        VehicleInsurance savedInsurance =
                insuranceRepository.save(insurance);

        return mapToResponse(savedInsurance);
    }

    // Citizen: View own insurance records
    @Override
    public List<VehicleInsuranceResponse> getMyInsurances(
            String citizenEmail) {

        User citizen = getUser(citizenEmail);

        List<VehicleInsurance> insurances =
                insuranceRepository
                        .findByVehicleCitizenUserIdOrderByCreatedAtDesc(
                                citizen.getUserId());

        return insurances.stream()
                .map(insurance -> {
                    updateExpiryStatus(insurance);
                    return mapToResponse(insurance);
                })
                .collect(Collectors.toList());
    }

    // Citizen: View one insurance record
    @Override
    public VehicleInsuranceResponse getMyInsuranceById(
            Long insuranceId,
            String citizenEmail) {

        User citizen = getUser(citizenEmail);

        VehicleInsurance insurance = getInsurance(insuranceId);

        if (!insurance.getVehicle().getCitizen().getUserId()
                .equals(citizen.getUserId())) {
            throw new RuntimeException(
                    "You are not authorized to view this insurance");
        }

        updateExpiryStatus(insurance);

        return mapToResponse(insurance);
    }

    // Admin: View all insurance records
    @Override
    public List<VehicleInsuranceResponse> getAllInsurances() {

        List<VehicleInsurance> insurances =
                insuranceRepository.findAllByOrderByCreatedAtDesc();

        return insurances.stream()
                .map(insurance -> {
                    updateExpiryStatus(insurance);
                    return mapToResponse(insurance);
                })
                .collect(Collectors.toList());
    }

    // Admin: Verify insurance
    @Override
    public VehicleInsuranceResponse verifyInsurance(
            Long insuranceId,
            String remarks,
            String adminEmail) {

        User admin = getUser(adminEmail);

        checkAdmin(admin);

        VehicleInsurance insurance = getInsurance(insuranceId);

        updateExpiryStatus(insurance);

        if ("EXPIRED".equals(insurance.getInsuranceStatus())) {
            throw new RuntimeException(
                    "Expired insurance cannot be verified");
        }

        if ("REJECTED".equals(insurance.getInsuranceStatus())) {
            throw new RuntimeException(
                    "Rejected insurance cannot be verified");
        }

        insurance.setInsuranceStatus("VERIFIED");
        insurance.setAdminRemarks(remarks);
        insurance.setVerifiedBy(adminEmail);
        insurance.setVerifiedAt(LocalDateTime.now());

        VehicleInsurance savedInsurance =
                insuranceRepository.save(insurance);

        return mapToResponse(savedInsurance);
    }

    // Admin: Reject insurance
    @Override
    public VehicleInsuranceResponse rejectInsurance(
            Long insuranceId,
            String remarks,
            String adminEmail) {

        User admin = getUser(adminEmail);

        checkAdmin(admin);

        VehicleInsurance insurance = getInsurance(insuranceId);

        updateExpiryStatus(insurance);

        if ("EXPIRED".equals(insurance.getInsuranceStatus())) {
            throw new RuntimeException(
                    "Expired insurance cannot be rejected");
        }

        if (remarks == null || remarks.isBlank()) {
            throw new RuntimeException(
                    "Rejection remarks are required");
        }

        insurance.setInsuranceStatus("REJECTED");
        insurance.setAdminRemarks(remarks);
        insurance.setVerifiedBy(adminEmail);
        insurance.setVerifiedAt(LocalDateTime.now());

        VehicleInsurance savedInsurance =
                insuranceRepository.save(insurance);

        return mapToResponse(savedInsurance);
    }

    // Citizen: Upload insurance document
    @Override
    public VehicleInsuranceResponse uploadDocument(
            Long insuranceId,
            String documentPath,
            String citizenEmail) {

        User citizen = getUser(citizenEmail);

        VehicleInsurance insurance = getInsurance(insuranceId);

        if (!insurance.getVehicle().getCitizen().getUserId()
                .equals(citizen.getUserId())) {
            throw new RuntimeException(
                    "You are not authorized to upload this document");
        }

        if ("VERIFIED".equals(insurance.getInsuranceStatus())) {
            throw new RuntimeException(
                    "Verified insurance cannot be modified");
        }

        if ("REJECTED".equals(insurance.getInsuranceStatus())) {
            throw new RuntimeException(
                    "Rejected insurance cannot be modified");
        }

        insurance.setDocumentPath(documentPath);
        insurance.setInsuranceStatus("PENDING");

        VehicleInsurance savedInsurance =
                insuranceRepository.save(insurance);

        return mapToResponse(savedInsurance);
    }

    // Convert entity to response DTO
    private VehicleInsuranceResponse mapToResponse(
            VehicleInsurance insurance) {

        VehicleInsuranceResponse response =
                new VehicleInsuranceResponse();

        response.setInsuranceId(insurance.getInsuranceId());

        response.setVehicleId(
                insurance.getVehicle().getVehicleId());

        response.setRegistrationNumber(
                insurance.getVehicle().getRegistrationNumber());

        response.setOwnerName(
                insurance.getVehicle().getOwnerName());

        response.setInsuranceCompany(
                insurance.getInsuranceCompany());

        response.setPolicyNumber(
                insurance.getPolicyNumber());

        response.setPolicyType(
                insurance.getPolicyType());

        response.setStartDate(
                insurance.getStartDate());

        response.setExpiryDate(
                insurance.getExpiryDate());

        response.setInsuredAmount(
                insurance.getInsuredAmount());

        response.setPremiumAmount(
                insurance.getPremiumAmount());

        response.setDocumentPath(
                insurance.getDocumentPath());

        response.setInsuranceStatus(
                insurance.getInsuranceStatus());

        response.setAdminRemarks(
                insurance.getAdminRemarks());

        response.setVerifiedBy(
                insurance.getVerifiedBy());

        response.setVerifiedAt(
                insurance.getVerifiedAt());

        response.setCreatedAt(
                insurance.getCreatedAt());

        return response;
    }
}
