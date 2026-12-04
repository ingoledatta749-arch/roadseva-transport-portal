
package com.roadseva.service.impl;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.roadseva.dto.DrivingLicenceCertificateResponse;
import com.roadseva.entity.DrivingLicenceApplication;

import com.roadseva.entity.DrivingLicenceCertificate;
import com.roadseva.entity.DrivingLicenceDocument;
import com.roadseva.entity.User;
import com.roadseva.repository.DrivingLicenceAppointmentRepository;
import com.roadseva.repository.DrivingLicenceCertificateRepository;
import com.roadseva.repository.DrivingLicenceDocumentRepository;
import com.roadseva.repository.DrivingLicencePaymentRepository;
import com.roadseva.repository.DrivingLicenceRepository;
import com.roadseva.repository.UserRepository;
import com.roadseva.service.DrivingLicenceCertificateService;

@Service
@Transactional
public class DrivingLicenceCertificateServiceImpl
        implements DrivingLicenceCertificateService {

    private final DrivingLicenceCertificateRepository certificateRepository;
    private final DrivingLicenceRepository licenceRepository;
    private final DrivingLicenceDocumentRepository documentRepository;
    private final DrivingLicencePaymentRepository paymentRepository;
    private final DrivingLicenceAppointmentRepository appointmentRepository;
    private final UserRepository userRepository;

    public DrivingLicenceCertificateServiceImpl(
            DrivingLicenceCertificateRepository certificateRepository,
            DrivingLicenceRepository licenceRepository,
            DrivingLicenceDocumentRepository documentRepository,
            DrivingLicencePaymentRepository paymentRepository,
            DrivingLicenceAppointmentRepository appointmentRepository,
            UserRepository userRepository) {

        this.certificateRepository = certificateRepository;
        this.licenceRepository = licenceRepository;
        this.documentRepository = documentRepository;
        this.paymentRepository = paymentRepository;
        this.appointmentRepository = appointmentRepository;
        this.userRepository = userRepository;
    }

    @Override
    public DrivingLicenceCertificateResponse issueCertificate(
            Long applicationId, String adminEmail) {

        // 1. Verify admin
        User admin = userRepository.findByEmail(adminEmail)
                .orElseThrow(() ->
                        new RuntimeException("Admin not found"));

        if (!"ADMIN".equalsIgnoreCase(admin.getRole())) {
            throw new RuntimeException(
                    "Only admin can issue driving licence certificates");
        }

        // 2. Find application
        DrivingLicenceApplication application = licenceRepository
                .findById(applicationId)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Driving licence application not found"));

        // 3. Application must be completed
        if (!"COMPLETED".equalsIgnoreCase(application.getStatus())) {
            throw new RuntimeException(
                    "Application must be COMPLETED before certificate issuance");
        }

        // 4. Prevent duplicate certificate
        if (certificateRepository
                .existsByApplicationApplicationId(applicationId)) {
            throw new RuntimeException(
                    "Certificate already exists for this application");
        }

        // 5. Verify payment
        boolean paymentCompleted = paymentRepository
                .existsByApplicationApplicationIdAndPaymentStatus(
                        applicationId, "PAID");

        if (!paymentCompleted) {
            throw new RuntimeException(
                    "Certificate cannot be issued. Payment is not completed");
        }

        // 6. Verify uploaded documents
        List<DrivingLicenceDocument> applicationDocuments =
                documentRepository.findAll()
                        .stream()
                        .filter(document -> document.getApplication()
                                .getApplicationId().equals(applicationId))
                        .collect(Collectors.toList());

        if (applicationDocuments.isEmpty()) {
            throw new RuntimeException(
                    "Certificate cannot be issued. No documents uploaded");
        }

        boolean allDocumentsApproved = applicationDocuments.stream()
                .allMatch(document ->
                        "APPROVED".equalsIgnoreCase(
                                document.getVerificationStatus()));

        if (!allDocumentsApproved) {
            throw new RuntimeException(
                    "Certificate cannot be issued. All documents must be APPROVED");
        }

        // 7. Verify completed driving test
        boolean drivingTestCompleted = appointmentRepository.findAll()
                .stream()
                .filter(appointment -> appointment.getApplication()
                        .getApplicationId().equals(applicationId))
                .anyMatch(appointment ->
                        "DRIVING_TEST".equalsIgnoreCase(
                                appointment.getAppointmentType())
                        && "COMPLETED".equalsIgnoreCase(
                                appointment.getStatus()));

        if (!drivingTestCompleted) {
            throw new RuntimeException(
                    "Certificate cannot be issued. Driving test is not completed");
        }

        // 8. Create certificate
        DrivingLicenceCertificate certificate =
                new DrivingLicenceCertificate();

        certificate.setApplication(application);

        certificate.setCertificateNumber(
                "RS-DL-" + UUID.randomUUID()
                        .toString()
                        .replace("-", "")
                        .substring(0, 12)
                        .toUpperCase());

        certificate.setCertificateStatus("ACTIVE");
        certificate.setIssuedBy(adminEmail);

        return mapToResponse(
                certificateRepository.save(certificate));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DrivingLicenceCertificateResponse> getMyCertificates(
            String citizenEmail) {

        User citizen = userRepository.findByEmail(citizenEmail)
                .orElseThrow(() ->
                        new RuntimeException("Citizen not found"));

        return certificateRepository
                .findByApplicationCitizenUserIdOrderByIssuedAtDesc(
                        citizen.getUserId())
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public DrivingLicenceCertificateResponse getCertificateById(
            Long certificateId, String citizenEmail) {

        User citizen = userRepository.findByEmail(citizenEmail)
                .orElseThrow(() ->
                        new RuntimeException("Citizen not found"));

        DrivingLicenceCertificate certificate = certificateRepository
                .findById(certificateId)
                .orElseThrow(() ->
                        new RuntimeException("Certificate not found"));

        if (!certificate.getApplication().getCitizen().getUserId()
                .equals(citizen.getUserId())) {
            throw new RuntimeException("Access denied");
        }

        return mapToResponse(certificate);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DrivingLicenceCertificateResponse> getAllCertificates() {

        return certificateRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private DrivingLicenceCertificateResponse mapToResponse(
            DrivingLicenceCertificate certificate) {

        DrivingLicenceApplication application =
                certificate.getApplication();

        DrivingLicenceCertificateResponse response =
                new DrivingLicenceCertificateResponse();

        response.setCertificateId(certificate.getCertificateId());
        response.setApplicationId(application.getApplicationId());
        response.setCertificateNumber(certificate.getCertificateNumber());
        response.setApplicantName(application.getApplicantName());
        response.setVehicleClass(application.getVehicleClass());
        response.setRtoOffice(application.getRtoOffice());
        response.setIssueDate(certificate.getIssueDate());
        response.setCertificateStatus(certificate.getCertificateStatus());
        response.setIssuedBy(certificate.getIssuedBy());
        response.setIssuedAt(certificate.getIssuedAt());

        return response;
    }
}
