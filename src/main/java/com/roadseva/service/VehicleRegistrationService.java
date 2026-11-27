
package com.roadseva.service;

import java.util.List;

import com.roadseva.dto.VehicleRegistrationRequest;
import com.roadseva.dto.VehicleRegistrationResponse;
import com.roadseva.dto.VehicleRegistrationStatusRequest;

public interface VehicleRegistrationService {

    VehicleRegistrationResponse registerVehicle(
            VehicleRegistrationRequest request,
            String citizenEmail);

    List<VehicleRegistrationResponse> getMyVehicles(
            String citizenEmail);

    VehicleRegistrationResponse getMyVehicleById(
            Long vehicleId,
            String citizenEmail);

    List<VehicleRegistrationResponse> getAllVehicles();

    VehicleRegistrationResponse updateVehicleStatus(
            Long vehicleId,
            VehicleRegistrationStatusRequest request,
            String adminEmail);
}
