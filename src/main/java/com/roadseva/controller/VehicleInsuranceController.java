
package com.roadseva.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.roadseva.dto.VehicleInsuranceRequest;
import com.roadseva.dto.VehicleInsuranceResponse;
import com.roadseva.service.VehicleInsuranceService;

@RestController
@RequestMapping("/api/vehicle-insurances")
public class VehicleInsuranceController {

    private final VehicleInsuranceService insuranceService;

    public VehicleInsuranceController(
            VehicleInsuranceService insuranceService) {
        this.insuranceService = insuranceService;
    }

    // Citizen: Add vehicle insurance
    @PostMapping
    public ResponseEntity<VehicleInsuranceResponse> addInsurance(
            @RequestBody VehicleInsuranceRequest request,
            Authentication authentication) {

        VehicleInsuranceResponse response =
                insuranceService.addInsurance(
                        request,
                        authentication.getName());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // Citizen: View own insurance records
    @GetMapping
    public ResponseEntity<List<VehicleInsuranceResponse>> getMyInsurances(
            Authentication authentication) {

        return ResponseEntity.ok(
                insuranceService.getMyInsurances(
                        authentication.getName()));
    }

    // Citizen: View one insurance record
    @GetMapping("/{insuranceId}")
    public ResponseEntity<VehicleInsuranceResponse> getMyInsuranceById(
            @PathVariable Long insuranceId,
            Authentication authentication) {

        return ResponseEntity.ok(
                insuranceService.getMyInsuranceById(
                        insuranceId,
                        authentication.getName()));
    }
}
