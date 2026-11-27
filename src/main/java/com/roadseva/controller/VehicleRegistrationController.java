
package com.roadseva.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import org.springframework.security.core.Authentication;

import com.roadseva.dto.VehicleRegistrationRequest;
import com.roadseva.dto.VehicleRegistrationResponse;
import com.roadseva.service.VehicleRegistrationService;

@RestController
@RequestMapping("/api/vehicles")
public class VehicleRegistrationController {

    private final VehicleRegistrationService vehicleService;

    public VehicleRegistrationController(
            VehicleRegistrationService vehicleService) {
        this.vehicleService = vehicleService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public VehicleRegistrationResponse registerVehicle(
            @RequestBody VehicleRegistrationRequest request,
            Authentication authentication) {

        return vehicleService.registerVehicle(
                request, authentication.getName());
    }

    @GetMapping("/my-vehicles")
    public List<VehicleRegistrationResponse> getMyVehicles(
            Authentication authentication) {

        return vehicleService.getMyVehicles(authentication.getName());
    }

    @GetMapping("/{vehicleId}")
    public VehicleRegistrationResponse getMyVehicleById(
            @PathVariable Long vehicleId,
            Authentication authentication) {

        return vehicleService.getMyVehicleById(
                vehicleId, authentication.getName());
    }
}
