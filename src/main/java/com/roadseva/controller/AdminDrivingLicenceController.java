
package com.roadseva.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.roadseva.dto.DrivingLicenceResponse;
import com.roadseva.dto.DrivingLicenceStatusUpdateRequest;
import com.roadseva.service.DrivingLicenceService;

@RestController
@RequestMapping("/api/admin/driving-licences")
public class AdminDrivingLicenceController {

    private final DrivingLicenceService drivingLicenceService;

    public AdminDrivingLicenceController(
            DrivingLicenceService drivingLicenceService) {
        this.drivingLicenceService = drivingLicenceService;
    }

    // Admin views all driving licence applications
    @GetMapping
    public ResponseEntity<List<DrivingLicenceResponse>> getAllApplications() {

        return ResponseEntity.ok(
                drivingLicenceService.getAllApplications());
    }

    // Admin views one application
    @GetMapping("/{applicationId}")
    public ResponseEntity<DrivingLicenceResponse> getApplicationById(
            @PathVariable Long applicationId) {

        return ResponseEntity.ok(
                drivingLicenceService.getApplicationById(applicationId));
    }

    // Admin updates status and saves remarks in history
    @PutMapping("/{applicationId}/status")
    public ResponseEntity<DrivingLicenceResponse> updateApplicationStatus(
            @PathVariable Long applicationId,
            @RequestBody DrivingLicenceStatusUpdateRequest request,
            Authentication authentication) {

        DrivingLicenceResponse response =
                drivingLicenceService.updateApplicationStatus(
                        applicationId,
                        request.getStatus(),
                        request.getRemarks(),
                        authentication.getName()
                );

        return ResponseEntity.ok(response);
    }
}
