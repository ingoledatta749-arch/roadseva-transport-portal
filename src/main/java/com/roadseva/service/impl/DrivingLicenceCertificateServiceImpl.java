
package com.roadseva.service.impl;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.roadseva.dto.DrivingLicenceCertificateResponse;
import com.roadseva.entity.DrivingLicenceApplication;
import com.roadseva.entity.DrivingLicenceCertificate;
import com.roadseva.entity.User;
import com.roadseva.repository.DrivingLicenceCertificateRepository;
import com.roadseva.repository.DrivingLicenceRepository;
import com.roadseva.repository.UserRepository;
import com.roadseva.service.DrivingLicenceCertificateService;

@Service
@Transactional
public class DrivingLicenceCertificateServiceImpl
        implements DrivingLicenceCertificateService {

    private final DrivingLicenceCertificateRepository certificateRepository;
    private final DrivingLicenceRepository licenceRepository;
    private final UserRepository userRepository;

    public DrivingLicenceCertificateServiceImpl(
            DrivingLicenceCertificateRepository certificateRepository,
            DrivingLicenceRepository licenceRepository,
            UserRepository userRepository) {
        this.certificateRepository = certificateRepository;
        this.licenceRepository = licenceRepository;
        this.userRepository = userRepository;
    }

    @Override
    public DrivingLicenceCertificateResponse issueCertificate(
            Long applicationId, String adminEmail) {

        DrivingLicenceApplication application = licenceRepository
                .findById(applicationId)
                .orElseThrow(() ->
                        new RuntimeException("Driving licence application not found"));

        if (!"COMPLETED".equalsIgnoreCase(application.getStatus())) {
            throw new RuntimeException(
                    "Certificate can only be issued for COMPLETED applications");
        }

        if (certificateRepository.existsByApplicationApplicationId(applicationId)) {
            throw new RuntimeException(
                    "Certificate already exists for this application");
        }

        User admin = userRepository.findByEmail(adminEmail)
                .orElseThrow(() -> new RuntimeException("Admin not found"));

        if (!"ADMIN".equalsIgnoreCase(admin.getRole())) {
            throw new RuntimeException("Only admin can issue certificates");
        }

        DrivingLicenceCertificate certificate =
                new DrivingLicenceCertificate();

        certificate.setApplication(application);
        certificate.setCertificateNumber(
                "RS-DL-" + UUID.randomUUID()
                        .toString().replace("-", "")
                        .substring(0, 12).toUpperCase());
        certificate.setCertificateStatus("ACTIVE");
        certificate.setIssuedBy(adminEmail);

        return mapToResponse(certificateRepository.save(certificate));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DrivingLicenceCertificateResponse> getMyCertificates(
            String citizenEmail) {

        User citizen = userRepository.findByEmail(citizenEmail)
                .orElseThrow(() -> new RuntimeException("Citizen not found"));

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
                .orElseThrow(() -> new RuntimeException("Citizen not found"));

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
