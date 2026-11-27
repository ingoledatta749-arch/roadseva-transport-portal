
package com.roadseva.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import org.springframework.security.core.Authentication;

import com.roadseva.dto.VehicleRegistrationResponse;
import com.roadseva.dto.VehicleRegistrationStatusRequest;
import com.roadseva.service.VehicleRegistrationService;

@RestController
@RequestMapping("/api/admin/vehicles")
public class AdminVehicleRegistrationController {

    private final VehicleRegistrationService vehicleService;

    public AdminVehicleRegistrationController(
            VehicleRegistrationService vehicleService) {
        this.vehicleService = vehicleService;
    }

    @GetMapping
    public List<VehicleRegistrationResponse> getAllVehicles() {
        return vehicleService.getAllVehicles();
    }

    @GetMapping("/{vehicleId}")
    public VehicleRegistrationResponse getVehicleById(
            @PathVariable Long vehicleId) {

        return vehicleService.getAllVehicles()
                .stream()
                .filter(vehicle -> vehicle.getVehicleId().equals(vehicleId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Vehicle not found"));
    }

    @PutMapping("/{vehicleId}/status")
    public VehicleRegistrationResponse updateVehicleStatus(
            @PathVariable Long vehicleId,
            @RequestBody VehicleRegistrationStatusRequest request,
            Authentication authentication) {

        return vehicleService.updateVehicleStatus(
                vehicleId, request, authentication.getName());
    }
}
