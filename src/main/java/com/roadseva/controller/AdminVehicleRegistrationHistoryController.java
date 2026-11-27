
package com.roadseva.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.roadseva.dto.VehicleRegistrationHistoryResponse;
import com.roadseva.service.VehicleRegistrationHistoryService;

@RestController
@RequestMapping("/api/admin/vehicles")
public class AdminVehicleRegistrationHistoryController {

    private final VehicleRegistrationHistoryService historyService;

    public AdminVehicleRegistrationHistoryController(
            VehicleRegistrationHistoryService historyService) {
        this.historyService = historyService;
    }

    @GetMapping("/{vehicleId}/history")
    public List<VehicleRegistrationHistoryResponse> getVehicleHistory(
            @PathVariable Long vehicleId) {

        return historyService.getAllVehicleHistory(vehicleId);
    }
}
