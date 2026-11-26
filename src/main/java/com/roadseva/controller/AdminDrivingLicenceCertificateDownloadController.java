
package com.roadseva.controller;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.roadseva.entity.DrivingLicenceCertificate;
import com.roadseva.repository.DrivingLicenceCertificateRepository;
import com.roadseva.service.DrivingLicenceCertificatePdfService;

@RestController
@RequestMapping("/api/admin/driving-licence-certificates")
public class AdminDrivingLicenceCertificateDownloadController {

    private final DrivingLicenceCertificateRepository certificateRepository;
    private final DrivingLicenceCertificatePdfService pdfService;

    public AdminDrivingLicenceCertificateDownloadController(
            DrivingLicenceCertificateRepository certificateRepository,
            DrivingLicenceCertificatePdfService pdfService) {

        this.certificateRepository = certificateRepository;
        this.pdfService = pdfService;
    }

    @GetMapping("/{certificateId}/download")
    public ResponseEntity<byte[]> downloadCertificate(
            @PathVariable Long certificateId) {

        DrivingLicenceCertificate certificate =
                certificateRepository.findById(certificateId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Certificate not found"));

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
