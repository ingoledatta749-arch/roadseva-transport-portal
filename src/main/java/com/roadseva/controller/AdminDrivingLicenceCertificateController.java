
package com.roadseva.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.roadseva.dto.DrivingLicenceCertificateResponse;
import com.roadseva.service.DrivingLicenceCertificateService;

@RestController
@RequestMapping("/api/admin/driving-licence-certificates")
public class AdminDrivingLicenceCertificateController {

    private final DrivingLicenceCertificateService certificateService;

    public AdminDrivingLicenceCertificateController(
            DrivingLicenceCertificateService certificateService) {
        this.certificateService = certificateService;
    }

    @PostMapping("/issue/{applicationId}")
    public ResponseEntity<DrivingLicenceCertificateResponse>
            issueCertificate(
                    @PathVariable Long applicationId,
                    Authentication authentication) {

        return ResponseEntity.status(HttpStatus.CREATED).body(
                certificateService.issueCertificate(
                        applicationId, authentication.getName()));
    }

    @GetMapping
    public ResponseEntity<List<DrivingLicenceCertificateResponse>>
            getAllCertificates() {

        return ResponseEntity.ok(
                certificateService.getAllCertificates());
    }
}
