
package com.roadseva.controller;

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

import com.roadseva.entity.RegistrationCertificate;
import com.roadseva.entity.User;
import com.roadseva.repository.RegistrationCertificateRepository;
import com.roadseva.repository.UserRepository;
import com.roadseva.service.RegistrationCertificatePdfService;

@RestController
@RequestMapping("/api/registration-certificates")
public class RegistrationCertificateDownloadController {

    private final RegistrationCertificateRepository certificateRepository;
    private final UserRepository userRepository;
    private final RegistrationCertificatePdfService pdfService;

    public RegistrationCertificateDownloadController(
            RegistrationCertificateRepository certificateRepository,
            UserRepository userRepository,
            RegistrationCertificatePdfService pdfService) {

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

        RegistrationCertificate certificate =
                certificateRepository.findById(certificateId)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Registration certificate not found"));

        if (!certificate.getVehicle().getCitizen().getUserId()
                .equals(citizen.getUserId())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not allowed to download this certificate");
        }

        byte[] pdfBytes =
                pdfService.generateCertificatePdf(certificate);

        String fileName =
                certificate.getCertificateNumber() + ".pdf";

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + fileName + "\"")
                .body(pdfBytes);
    }
}
