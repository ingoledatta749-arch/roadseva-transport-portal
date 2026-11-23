
package com.roadseva.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.roadseva.dto.DrivingLicenceRequest;
import com.roadseva.dto.DrivingLicenceResponse;
import com.roadseva.dto.DrivingLicenceStatusHistoryResponse;
import com.roadseva.service.DrivingLicenceService;

@RestController
@RequestMapping("/api/driving-licences")
public class DrivingLicenceController {

    private final DrivingLicenceService drivingLicenceService;

    public DrivingLicenceController(
            DrivingLicenceService drivingLicenceService) {
        this.drivingLicenceService = drivingLicenceService;
    }

    // Citizen applies for a driving licence
    @PostMapping("/apply")
    public ResponseEntity<DrivingLicenceResponse> applyForLicence(
            @RequestBody DrivingLicenceRequest request,
            Authentication authentication) {

        return ResponseEntity.ok(
                drivingLicenceService.applyForLicence(
                        request,
                        authentication.getName()));
    }

    // Citizen views their own applications
    @GetMapping("/my-applications")
    public ResponseEntity<List<DrivingLicenceResponse>> getMyApplications(
            Authentication authentication) {

        return ResponseEntity.ok(
                drivingLicenceService.getMyApplications(
                        authentication.getName()));
    }

    // Citizen tracks one of their applications
    @GetMapping("/track/{applicationId}")
    public ResponseEntity<DrivingLicenceResponse> trackApplication(
            @PathVariable Long applicationId,
            Authentication authentication) {

        List<DrivingLicenceResponse> applications =
                drivingLicenceService.getMyApplications(
                        authentication.getName());

        DrivingLicenceResponse response = applications.stream()
                .filter(application ->
                        application.getApplicationId().equals(applicationId))
                .findFirst()
                .orElseThrow(() ->
                        new RuntimeException("Application not found"));

        return ResponseEntity.ok(response);
    }

    // Citizen views complete application status history
    @GetMapping("/track/{applicationId}/history")
    public ResponseEntity<List<DrivingLicenceStatusHistoryResponse>>
            getApplicationHistory(
                    @PathVariable Long applicationId,
                    Authentication authentication) {

        return ResponseEntity.ok(
                drivingLicenceService.getApplicationHistory(
                        applicationId,
                        authentication.getName()));
    }
}
