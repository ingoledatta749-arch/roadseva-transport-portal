
package com.roadseva.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.roadseva.dto.DrivingLicencePaymentRequest;
import com.roadseva.dto.DrivingLicencePaymentResponse;
import com.roadseva.dto.DrivingLicencePaymentUpdateRequest;
import com.roadseva.entity.DrivingLicenceApplication;
import com.roadseva.entity.DrivingLicencePayment;
import com.roadseva.entity.User;
import com.roadseva.repository.DrivingLicencePaymentRepository;
import com.roadseva.repository.DrivingLicenceRepository;
import com.roadseva.repository.UserRepository;
import com.roadseva.service.DrivingLicencePaymentService;

@Service
@Transactional
public class DrivingLicencePaymentServiceImpl
        implements DrivingLicencePaymentService {

    private final DrivingLicencePaymentRepository paymentRepository;
    private final DrivingLicenceRepository licenceRepository;
    private final UserRepository userRepository;

    public DrivingLicencePaymentServiceImpl(
            DrivingLicencePaymentRepository paymentRepository,
            DrivingLicenceRepository licenceRepository,
            UserRepository userRepository) {

        this.paymentRepository = paymentRepository;
        this.licenceRepository = licenceRepository;
        this.userRepository = userRepository;
    }

    @Override
    public DrivingLicencePaymentResponse createPayment(
            Long applicationId,
            DrivingLicencePaymentRequest request,
            String citizenEmail) {

        User citizen = userRepository.findByEmail(citizenEmail)
                .orElseThrow(() -> new RuntimeException("Citizen not found"));

        DrivingLicenceApplication application = licenceRepository
                .findById(applicationId)
                .orElseThrow(() ->
                        new RuntimeException("Driving licence application not found"));

        if (!application.getCitizen().getUserId()
                .equals(citizen.getUserId())) {
            throw new RuntimeException("Access denied");
        }

        if (request.getPaymentMethod() == null
                || request.getPaymentMethod().isBlank()) {
            throw new RuntimeException("Payment method is required");
        }

        String paymentMethod =
                request.getPaymentMethod().trim().toUpperCase();

        if (!List.of("UPI", "CARD", "NET_BANKING", "CASH")
                .contains(paymentMethod)) {
            throw new RuntimeException("Invalid payment method");
        }

        if (paymentRepository
                .existsByApplicationApplicationIdAndPaymentStatus(
                        applicationId, "PAID")) {
            throw new RuntimeException(
                    "Payment has already been completed for this application");
        }

        double feeAmount = calculateFee(application.getApplicationType());

        DrivingLicencePayment payment = new DrivingLicencePayment();

        payment.setApplication(application);
        payment.setPaymentReference(
                "RS-" + UUID.randomUUID().toString()
                        .replace("-", "").substring(0, 12).toUpperCase());
        payment.setFeeAmount(feeAmount);
        payment.setPaymentStatus("PENDING");
        payment.setPaymentMethod(paymentMethod);
        payment.setTransactionRemarks("Demo payment request created");

        return convertToResponse(paymentRepository.save(payment));
    }

    private double calculateFee(String applicationType) {

        if (applicationType == null) {
            throw new RuntimeException("Application type is missing");
        }

        return switch (applicationType.toUpperCase()) {
            case "LEARNER" -> 200.00;
            case "PERMANENT" -> 500.00;
            case "RENEWAL" -> 300.00;
            default -> throw new RuntimeException(
                    "Fee not configured for application type: "
                            + applicationType);
        };
    }

    @Override
    @Transactional(readOnly = true)
    public List<DrivingLicencePaymentResponse> getMyPayments(
            String citizenEmail) {

        User citizen = userRepository.findByEmail(citizenEmail)
                .orElseThrow(() -> new RuntimeException("Citizen not found"));

        return paymentRepository
                .findByApplicationCitizenUserIdOrderByCreatedAtDesc(
                        citizen.getUserId())
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DrivingLicencePaymentResponse getPaymentById(
            Long paymentId,
            String citizenEmail) {

        User citizen = userRepository.findByEmail(citizenEmail)
                .orElseThrow(() -> new RuntimeException("Citizen not found"));

        DrivingLicencePayment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        if (!payment.getApplication().getCitizen().getUserId()
                .equals(citizen.getUserId())) {
            throw new RuntimeException("Access denied");
        }

        return convertToResponse(payment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DrivingLicencePaymentResponse> getAllPayments() {

        return paymentRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    @Override
    public DrivingLicencePaymentResponse updatePaymentStatus(
            Long paymentId,
            DrivingLicencePaymentUpdateRequest request,
            String adminEmail) {

        DrivingLicencePayment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        if (!"PENDING".equals(payment.getPaymentStatus())) {
            throw new RuntimeException(
                    "Only pending payments can be updated");
        }

        if (request.getPaymentStatus() == null
                || request.getPaymentStatus().isBlank()) {
            throw new RuntimeException("Payment status is required");
        }

        String status = request.getPaymentStatus().trim().toUpperCase();

        if (!List.of("PAID", "FAILED", "CANCELLED").contains(status)) {
            throw new RuntimeException("Invalid payment status");
        }

        if (request.getTransactionRemarks() == null
                || request.getTransactionRemarks().isBlank()) {
            throw new RuntimeException("Transaction remarks are required");
        }

        payment.setPaymentStatus(status);
        payment.setTransactionRemarks(
                request.getTransactionRemarks().trim());

        if ("PAID".equals(status)) {
            payment.setPaidAt(LocalDateTime.now());
        }

        return convertToResponse(paymentRepository.save(payment));
    }

    private DrivingLicencePaymentResponse convertToResponse(
            DrivingLicencePayment payment) {

        DrivingLicencePaymentResponse response =
                new DrivingLicencePaymentResponse();

        response.setPaymentId(payment.getPaymentId());
        response.setApplicationId(
                payment.getApplication().getApplicationId());
        response.setPaymentReference(payment.getPaymentReference());
        response.setFeeAmount(payment.getFeeAmount());
        response.setPaymentStatus(payment.getPaymentStatus());
        response.setPaymentMethod(payment.getPaymentMethod());
        response.setTransactionRemarks(payment.getTransactionRemarks());
        response.setCreatedAt(payment.getCreatedAt());
        response.setPaidAt(payment.getPaidAt());

        return response;
    }
}
