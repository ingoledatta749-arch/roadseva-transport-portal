
package com.roadseva.controller;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.roadseva.dto.VehicleRegistrationHistoryResponse;
import com.roadseva.service.VehicleRegistrationHistoryService;

@RestController
@RequestMapping("/api/vehicles")
public class VehicleRegistrationHistoryController {

    private final VehicleRegistrationHistoryService historyService;

    public VehicleRegistrationHistoryController(
            VehicleRegistrationHistoryService historyService) {
        this.historyService = historyService;
    }

    @GetMapping("/{vehicleId}/history")
    public List<VehicleRegistrationHistoryResponse> getMyVehicleHistory(
            @PathVariable Long vehicleId,
            Authentication authentication) {

        return historyService.getMyVehicleHistory(
                vehicleId, authentication.getName());
    }
}
