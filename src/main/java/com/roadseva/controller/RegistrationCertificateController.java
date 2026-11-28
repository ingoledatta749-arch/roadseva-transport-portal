
package com.roadseva.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.roadseva.dto.RegistrationCertificateResponse;
import com.roadseva.service.RegistrationCertificateService;

@RestController
@RequestMapping("/api/registration-certificates")
public class RegistrationCertificateController {

    private final RegistrationCertificateService certificateService;

    public RegistrationCertificateController(
            RegistrationCertificateService certificateService) {
        this.certificateService = certificateService;
    }

    @GetMapping("/my")
    public ResponseEntity<List<RegistrationCertificateResponse>>
            getMyCertificates(Authentication authentication) {

        return ResponseEntity.ok(
                certificateService.getMyCertificates(
                        authentication.getName()));
    }

    @GetMapping("/{certificateId}")
    public ResponseEntity<RegistrationCertificateResponse>
            getCertificateById(
                    @PathVariable Long certificateId,
                    Authentication authentication) {

        return ResponseEntity.ok(
                certificateService.getCertificateById(
                        certificateId,
                        authentication.getName()));
    }
}
