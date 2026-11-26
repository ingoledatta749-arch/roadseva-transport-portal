
package com.roadseva.controller;

import java.util.Optional;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.roadseva.entity.DrivingLicenceCertificate;
import com.roadseva.entity.User;
import com.roadseva.repository.DrivingLicenceCertificateRepository;
import com.roadseva.repository.UserRepository;
import com.roadseva.service.DrivingLicenceCertificatePdfService;

@RestController
@RequestMapping("/api/driving-licences/certificates")
public class DrivingLicenceCertificateDownloadController {

    private final DrivingLicenceCertificateRepository certificateRepository;
    private final UserRepository userRepository;
    private final DrivingLicenceCertificatePdfService pdfService;

    public DrivingLicenceCertificateDownloadController(
            DrivingLicenceCertificateRepository certificateRepository,
            UserRepository userRepository,
            DrivingLicenceCertificatePdfService pdfService) {

        this.certificateRepository = certificateRepository;
        this.userRepository = userRepository;
        this.pdfService = pdfService;
    }

    @GetMapping("/{certificateId}/download")
    public ResponseEntity<byte[]> downloadMyCertificate(
            @PathVariable Long certificateId,
            Authentication authentication) {

        String citizenEmail = authentication.getName();

        User citizen = userRepository.findByEmail(citizenEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Citizen not found"));

        DrivingLicenceCertificate certificate =
                certificateRepository.findById(certificateId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Certificate not found"));

        if (!certificate.getApplication().getCitizen().getUserId()
                .equals(citizen.getUserId())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not allowed to download this certificate");
        }

        byte[] pdfBytes = pdfService.generateCertificatePdf(certificate);

        String fileName = certificate.getCertificateNumber() + ".pdf";

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + fileName + "\"")
                .body(pdfBytes);
    }
}
