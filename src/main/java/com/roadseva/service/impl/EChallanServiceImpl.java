
package com.roadseva.service.impl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.roadseva.dto.EChallanRequest;
import com.roadseva.dto.EChallanResponse;
import com.roadseva.dto.EChallanPaymentResponse;

import com.roadseva.entity.EChallan;
import com.roadseva.entity.EChallanPayment;
import com.roadseva.entity.User;
import com.roadseva.entity.VehicleRegistration;

import com.roadseva.repository.EChallanRepository;
import com.roadseva.repository.EChallanPaymentRepository;
import com.roadseva.repository.UserRepository;
import com.roadseva.repository.VehicleRegistrationRepository;

import com.roadseva.service.EChallanService;

@Service
@Transactional
public class EChallanServiceImpl implements EChallanService {

    private final EChallanRepository eChallanRepository;
    private final VehicleRegistrationRepository vehicleRegistrationRepository;
    private final UserRepository userRepository;
    private final EChallanPaymentRepository paymentRepository;

    public EChallanServiceImpl(
            EChallanRepository eChallanRepository,
            VehicleRegistrationRepository vehicleRegistrationRepository,
            UserRepository userRepository,
            EChallanPaymentRepository paymentRepository) {

        this.eChallanRepository = eChallanRepository;
        this.vehicleRegistrationRepository = vehicleRegistrationRepository;
        this.userRepository = userRepository;
        this.paymentRepository = paymentRepository;
    }

    // Find user by email
    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    // Check admin role
    private void checkAdmin(User user) {
        if (!"ADMIN".equalsIgnoreCase(user.getRole())) {
            throw new RuntimeException("Only admin can perform this action");
        }
    }

    // Admin: Create challan
    @Override
    public EChallanResponse createChallan(
            EChallanRequest request,
            String adminEmail) {

        User admin = getUser(adminEmail);
        checkAdmin(admin);

        if (request.getVehicleId() == null) {
            throw new RuntimeException("Vehicle ID is required");
        }

        if (request.getOffenceType() == null
                || request.getOffenceType().isBlank()) {
            throw new RuntimeException("Offence type is required");
        }

        BigDecimal fineAmount = request.getFineAmount();

        if (fineAmount == null
                || fineAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException(
                    "Fine amount must be greater than zero");
        }

        if (request.getDueDate() == null
                || !request.getDueDate().isAfter(LocalDate.now())) {
            throw new RuntimeException(
                    "Due date must be a future date");
        }

        VehicleRegistration vehicle =
                vehicleRegistrationRepository.findById(request.getVehicleId())
                        .orElseThrow(() ->
                                new RuntimeException("Vehicle not found"));

        if (!"APPROVED".equalsIgnoreCase(vehicle.getStatus())) {
            throw new RuntimeException(
                    "Challan can only be created for approved vehicles");
        }

        EChallan challan = new EChallan();

        challan.setVehicle(vehicle);
        challan.setChallanNumber(
                "ECH-" + UUID.randomUUID()
                        .toString()
                        .substring(0, 10)
                        .toUpperCase());

        challan.setOffenceType(request.getOffenceType());
        challan.setDescription(request.getDescription());
        challan.setFineAmount(fineAmount);
        challan.setIssueDate(LocalDate.now());
        challan.setDueDate(request.getDueDate());
        challan.setChallanStatus("ACTIVE");
        challan.setPaymentStatus("UNPAID");
        challan.setIssuedBy(adminEmail);
        challan.setIssuedAt(LocalDateTime.now());

        EChallan savedChallan = eChallanRepository.save(challan);

        return mapToResponse(savedChallan);
    }

    // Citizen: View own challans
    @Override
    @Transactional(readOnly = true)
    public List<EChallanResponse> getMyChallans(String citizenEmail) {

        User citizen = getUser(citizenEmail);

        return eChallanRepository
                .findByVehicleCitizenUserIdOrderByIssuedAtDesc(
                        citizen.getUserId())
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // Admin: View all challans
    @Override
    @Transactional(readOnly = true)
    public List<EChallanResponse> getAllChallans() {

        return eChallanRepository
                .findAllByOrderByIssuedAtDesc()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // Citizen: View one challan
    @Override
    @Transactional(readOnly = true)
    public EChallanResponse getChallanById(
            Long challanId,
            String citizenEmail) {

        User citizen = getUser(citizenEmail);

        EChallan challan = eChallanRepository.findById(challanId)
                .orElseThrow(() ->
                        new RuntimeException("Challan not found"));

        if (!challan.getVehicle().getCitizen()
                .getUserId().equals(citizen.getUserId())) {
            throw new RuntimeException(
                    "You are not authorized to view this challan");
        }

        return mapToResponse(challan);
    }

    // Citizen: Pay challan
    @Override
    public EChallanResponse payChallan(
            Long challanId,
            String citizenEmail) {

        User citizen = getUser(citizenEmail);

        EChallan challan = eChallanRepository.findById(challanId)
                .orElseThrow(() ->
                        new RuntimeException("Challan not found"));

        if (!challan.getVehicle().getCitizen()
                .getUserId().equals(citizen.getUserId())) {
            throw new RuntimeException(
                    "You are not authorized to pay this challan");
        }

        if (!"ACTIVE".equalsIgnoreCase(challan.getChallanStatus())) {
            throw new RuntimeException(
                    "Only active challans can be paid");
        }

        if ("PAID".equalsIgnoreCase(challan.getPaymentStatus())) {
            throw new RuntimeException("Challan is already paid");
        }

        EChallanPayment payment = new EChallanPayment();

        payment.setChallan(challan);
        payment.setCitizen(citizen);
        payment.setAmount(challan.getFineAmount());
        payment.setPaymentMode("DEMO");

        payment.setTransactionReference(
                "DEMO-" + UUID.randomUUID()
                        .toString()
                        .substring(0, 12)
                        .toUpperCase());

        payment.setPaymentStatus("SUCCESS");

        paymentRepository.save(payment);

        challan.setPaymentStatus("PAID");
        challan.setPaidAt(LocalDateTime.now());

        EChallan savedChallan = eChallanRepository.save(challan);

        return mapToResponse(savedChallan);
    }

    // Admin: Cancel challan
    @Override
    public EChallanResponse cancelChallan(
            Long challanId,
            String adminEmail) {

        User admin = getUser(adminEmail);
        checkAdmin(admin);

        EChallan challan = eChallanRepository.findById(challanId)
                .orElseThrow(() ->
                        new RuntimeException("Challan not found"));

        if ("PAID".equalsIgnoreCase(challan.getPaymentStatus())) {
            throw new RuntimeException(
                    "Paid challan cannot be cancelled");
        }

        if ("CANCELLED".equalsIgnoreCase(challan.getChallanStatus())) {
            throw new RuntimeException(
                    "Challan is already cancelled");
        }

        challan.setChallanStatus("CANCELLED");

        return mapToResponse(eChallanRepository.save(challan));
    }

    // Citizen: View own payment history
    @Override
    @Transactional(readOnly = true)
    public List<EChallanPaymentResponse> getMyPaymentHistory(
            String citizenEmail) {

        User citizen = getUser(citizenEmail);

        return paymentRepository
                .findByCitizenUserIdOrderByPaymentDateDesc(
                        citizen.getUserId())
                .stream()
                .map(this::mapPaymentToResponse)
                .collect(Collectors.toList());
    }

    // Admin: View payment history with admin verification
    @Override
    @Transactional(readOnly = true)
    public List<EChallanPaymentResponse> getChallanPaymentHistory(
            Long challanId,
            String adminEmail) {

        User admin = getUser(adminEmail);
        checkAdmin(admin);

        if (!eChallanRepository.existsById(challanId)) {
            throw new RuntimeException("Challan not found");
        }

        return paymentRepository
                .findByChallanChallanIdOrderByPaymentDateDesc(challanId)
                .stream()
                .map(this::mapPaymentToResponse)
                .collect(Collectors.toList());
    }

    // Admin: View payments for a particular challan
    @Override
    @Transactional(readOnly = true)
    public List<EChallanPaymentResponse> getPaymentsByChallan(
            Long challanId) {

        if (!eChallanRepository.existsById(challanId)) {
            throw new RuntimeException("Challan not found");
        }

        return paymentRepository
                .findByChallanChallanIdOrderByPaymentDateDesc(challanId)
                .stream()
                .map(this::mapPaymentToResponse)
                .collect(Collectors.toList());
    }

    // Convert payment entity to response DTO
    private EChallanPaymentResponse mapPaymentToResponse(
            EChallanPayment payment) {

        EChallanPaymentResponse response =
                new EChallanPaymentResponse();

        response.setPaymentId(payment.getPaymentId());

        response.setChallanId(
                payment.getChallan().getChallanId());

        response.setChallanNumber(
                payment.getChallan().getChallanNumber());

        response.setAmount(payment.getAmount());
        response.setPaymentMode(payment.getPaymentMode());

        response.setTransactionReference(
                payment.getTransactionReference());

        response.setPaymentStatus(payment.getPaymentStatus());
        response.setPaymentDate(payment.getPaymentDate());

        return response;
    }

    // Convert challan entity to response DTO
    private EChallanResponse mapToResponse(EChallan challan) {

        EChallanResponse response = new EChallanResponse();

        response.setChallanId(challan.getChallanId());
        response.setChallanNumber(challan.getChallanNumber());

        response.setVehicleId(
                challan.getVehicle().getVehicleId());

        response.setRegistrationNumber(
                challan.getVehicle().getRegistrationNumber());

        response.setOwnerName(
                challan.getVehicle().getOwnerName());

        response.setOffenceType(challan.getOffenceType());
        response.setDescription(challan.getDescription());
        response.setFineAmount(challan.getFineAmount());
        response.setIssueDate(challan.getIssueDate());
        response.setDueDate(challan.getDueDate());
        response.setChallanStatus(challan.getChallanStatus());
        response.setPaymentStatus(challan.getPaymentStatus());
        response.setIssuedBy(challan.getIssuedBy());
        response.setIssuedAt(challan.getIssuedAt());
        response.setPaidAt(challan.getPaidAt());

        return response;
    }
}
