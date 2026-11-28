
package com.roadseva.service.impl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.roadseva.dto.RegistrationCertificateRequest;
import com.roadseva.dto.RegistrationCertificateResponse;
import com.roadseva.entity.RegistrationCertificate;
import com.roadseva.entity.User;
import com.roadseva.entity.VehicleRegistration;
import com.roadseva.repository.RegistrationCertificateRepository;
import com.roadseva.repository.UserRepository;
import com.roadseva.repository.VehicleRegistrationRepository;
import com.roadseva.service.RegistrationCertificateService;

@Service
@Transactional
public class RegistrationCertificateServiceImpl
        implements RegistrationCertificateService {

    private final RegistrationCertificateRepository certificateRepository;
    private final VehicleRegistrationRepository vehicleRepository;
    private final UserRepository userRepository;

    public RegistrationCertificateServiceImpl(
            RegistrationCertificateRepository certificateRepository,
            VehicleRegistrationRepository vehicleRepository,
            UserRepository userRepository) {

        this.certificateRepository = certificateRepository;
        this.vehicleRepository = vehicleRepository;
        this.userRepository = userRepository;
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    private void checkAdmin(User user) {
        if (!"ADMIN".equalsIgnoreCase(user.getRole())) {
            throw new RuntimeException("Only admin can perform this action");
        }
    }

    @Override
    public RegistrationCertificateResponse issueCertificate(
            Long vehicleId,
            RegistrationCertificateRequest request,
            String adminEmail) {

        User admin = getUser(adminEmail);
        checkAdmin(admin);

        VehicleRegistration vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new RuntimeException("Vehicle not found"));

        if (!"APPROVED".equalsIgnoreCase(vehicle.getStatus())) {
            throw new RuntimeException(
                    "RC can only be issued for an approved vehicle");
        }

        if (certificateRepository.existsByVehicleVehicleId(vehicleId)) {
            throw new RuntimeException(
                    "RC certificate already exists for this vehicle");
        }

        if (request.getValidityDate() == null
                || !request.getValidityDate().isAfter(LocalDate.now())) {
            throw new RuntimeException(
                    "Validity date must be a future date");
        }

        RegistrationCertificate certificate =
                new RegistrationCertificate();

        certificate.setVehicle(vehicle);
        certificate.setCertificateNumber(
                "RC-" + UUID.randomUUID()
                        .toString()
                        .substring(0, 8)
                        .toUpperCase());

        certificate.setRegistrationNumber(
                vehicle.getRegistrationNumber());

        certificate.setIssueDate(LocalDate.now());
        certificate.setValidityDate(request.getValidityDate());
        certificate.setCertificateStatus("ACTIVE");
        certificate.setIssuedBy(adminEmail);
        certificate.setIssuedAt(LocalDateTime.now());

        RegistrationCertificate saved =
                certificateRepository.save(certificate);

        return mapToResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RegistrationCertificateResponse> getMyCertificates(
            String citizenEmail) {

        User citizen = getUser(citizenEmail);

        return certificateRepository
                .findByVehicleCitizenUserIdOrderByIssuedAtDesc(
                        citizen.getUserId())
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<RegistrationCertificateResponse> getAllCertificates() {

        return certificateRepository.findAllByOrderByIssuedAtDesc()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public RegistrationCertificateResponse getCertificateById(
            Long certificateId,
            String citizenEmail) {

        User citizen = getUser(citizenEmail);

        RegistrationCertificate certificate =
                certificateRepository.findById(certificateId)
                        .orElseThrow(() -> new RuntimeException(
                                "Registration certificate not found"));

        if (!certificate.getVehicle().getCitizen()
                .getUserId().equals(citizen.getUserId())) {
            throw new RuntimeException(
                    "You are not authorized to view this certificate");
        }

        return mapToResponse(certificate);
    }

    private RegistrationCertificateResponse mapToResponse(
            RegistrationCertificate certificate) {

        VehicleRegistration vehicle = certificate.getVehicle();

        RegistrationCertificateResponse response =
                new RegistrationCertificateResponse();

        response.setCertificateId(certificate.getCertificateId());
        response.setVehicleId(vehicle.getVehicleId());
        response.setCertificateNumber(
                certificate.getCertificateNumber());
        response.setRegistrationNumber(
                certificate.getRegistrationNumber());
        response.setOwnerName(vehicle.getOwnerName());
        response.setVehicleMake(vehicle.getVehicleMake());
        response.setVehicleModel(vehicle.getVehicleModel());
        response.setVehicleType(vehicle.getVehicleType());
        response.setChassisNumber(vehicle.getChassisNumber());
        response.setEngineNumber(vehicle.getEngineNumber());
        response.setRtoOffice(vehicle.getRtoOffice());
        response.setIssueDate(certificate.getIssueDate());
        response.setValidityDate(certificate.getValidityDate());
        response.setCertificateStatus(
                certificate.getCertificateStatus());
        response.setIssuedBy(certificate.getIssuedBy());
        response.setIssuedAt(certificate.getIssuedAt());

        return response;
    }
}
