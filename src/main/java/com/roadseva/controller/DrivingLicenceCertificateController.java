
package com.roadseva.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.roadseva.dto.DrivingLicenceCertificateResponse;
import com.roadseva.service.DrivingLicenceCertificateService;

@RestController
@RequestMapping("/api/driving-licences/certificates")
public class DrivingLicenceCertificateController {

    private final DrivingLicenceCertificateService certificateService;

    public DrivingLicenceCertificateController(
            DrivingLicenceCertificateService certificateService) {
        this.certificateService = certificateService;
    }

    @GetMapping("/my-certificates")
    public ResponseEntity<List<DrivingLicenceCertificateResponse>>
            getMyCertificates(Authentication authentication) {

        return ResponseEntity.ok(
                certificateService.getMyCertificates(
                        authentication.getName()));
    }

    @GetMapping("/{certificateId}")
    public ResponseEntity<DrivingLicenceCertificateResponse>
            getCertificate(
                    @PathVariable Long certificateId,
                    Authentication authentication) {

        return ResponseEntity.ok(
                certificateService.getCertificateById(
                        certificateId, authentication.getName()));
    }
}
