
package com.roadseva.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.roadseva.dto.VehicleInsuranceResponse;
import com.roadseva.service.VehicleInsuranceService;

@RestController
@RequestMapping("/api/admin/vehicle-insurances")
public class AdminVehicleInsuranceController {

    private final VehicleInsuranceService insuranceService;

    public AdminVehicleInsuranceController(
            VehicleInsuranceService insuranceService) {
        this.insuranceService = insuranceService;
    }

    // Admin: View all vehicle insurance records
    @GetMapping
    public ResponseEntity<List<VehicleInsuranceResponse>> getAllInsurances() {

        return ResponseEntity.ok(
                insuranceService.getAllInsurances());
    }

    // Admin: Verify insurance
    @PutMapping("/{insuranceId}/verify")
    public ResponseEntity<VehicleInsuranceResponse> verifyInsurance(
            @PathVariable Long insuranceId,
            @RequestParam(required = false) String remarks,
            Authentication authentication) {

        VehicleInsuranceResponse response =
                insuranceService.verifyInsurance(
                        insuranceId,
                        remarks,
                        authentication.getName());

        return ResponseEntity.ok(response);
    }

    // Admin: Reject insurance
    @PutMapping("/{insuranceId}/reject")
    public ResponseEntity<VehicleInsuranceResponse> rejectInsurance(
            @PathVariable Long insuranceId,
            @RequestParam String remarks,
            Authentication authentication) {

        VehicleInsuranceResponse response =
                insuranceService.rejectInsurance(
                        insuranceId,
                        remarks,
                        authentication.getName());

        return ResponseEntity.ok(response);
    }
}
