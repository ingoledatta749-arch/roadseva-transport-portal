
package com.roadseva.service;

import java.util.List;

import com.roadseva.dto.VehicleRegistrationHistoryResponse;

public interface VehicleRegistrationHistoryService {

    List<VehicleRegistrationHistoryResponse> getMyVehicleHistory(
            Long vehicleId,
            String citizenEmail);

    List<VehicleRegistrationHistoryResponse> getAllVehicleHistory(
            Long vehicleId);
}
