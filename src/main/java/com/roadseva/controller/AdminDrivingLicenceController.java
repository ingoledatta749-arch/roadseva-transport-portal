
package com.roadseva.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.roadseva.dto.DrivingLicenceResponse;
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
                drivingLicenceService.getAllApplications()
        );
    }

    // Admin views one application
    @GetMapping("/{applicationId}")
    public ResponseEntity<DrivingLicenceResponse> getApplicationById(
            @PathVariable Long applicationId) {

        return ResponseEntity.ok(
                drivingLicenceService.getApplicationById(applicationId)
        );
    }

    // Admin updates application status
    @PutMapping("/{applicationId}/status")
    public ResponseEntity<DrivingLicenceResponse> updateApplicationStatus(
            @PathVariable Long applicationId,
            @RequestParam String status) {

        return ResponseEntity.ok(
                drivingLicenceService.updateApplicationStatus(
                        applicationId,
                        status
                )
        );
    }
}