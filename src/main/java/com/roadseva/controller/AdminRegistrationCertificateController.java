
package com.roadseva.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.roadseva.dto.RegistrationCertificateRequest;
import com.roadseva.dto.RegistrationCertificateResponse;
import com.roadseva.service.RegistrationCertificateService;

@RestController
@RequestMapping("/api/admin/registration-certificates")
public class AdminRegistrationCertificateController {

    private final RegistrationCertificateService certificateService;

    public AdminRegistrationCertificateController(
            RegistrationCertificateService certificateService) {
        this.certificateService = certificateService;
    }

    @PostMapping("/vehicles/{vehicleId}/issue")
    public ResponseEntity<RegistrationCertificateResponse>
            issueCertificate(
                    @PathVariable Long vehicleId,
                    @RequestBody RegistrationCertificateRequest request,
                    Authentication authentication) {

        RegistrationCertificateResponse response =
                certificateService.issueCertificate(
                        vehicleId,
                        request,
                        authentication.getName());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<RegistrationCertificateResponse>>
            getAllCertificates() {

        return ResponseEntity.ok(
                certificateService.getAllCertificates());
    }
}
