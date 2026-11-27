
package com.roadseva.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.roadseva.dto.VehicleRegistrationHistoryResponse;
import com.roadseva.entity.User;
import com.roadseva.entity.VehicleRegistration;
import com.roadseva.entity.VehicleRegistrationStatusHistory;
import com.roadseva.repository.UserRepository;
import com.roadseva.repository.VehicleRegistrationRepository;
import com.roadseva.repository.VehicleRegistrationStatusHistoryRepository;
import com.roadseva.service.VehicleRegistrationHistoryService;

@Service
@Transactional(readOnly = true)
public class VehicleRegistrationHistoryServiceImpl
        implements VehicleRegistrationHistoryService {

    private final UserRepository userRepository;
    private final VehicleRegistrationRepository vehicleRepository;
    private final VehicleRegistrationStatusHistoryRepository historyRepository;

    public VehicleRegistrationHistoryServiceImpl(
            UserRepository userRepository,
            VehicleRegistrationRepository vehicleRepository,
            VehicleRegistrationStatusHistoryRepository historyRepository) {

        this.userRepository = userRepository;
        this.vehicleRepository = vehicleRepository;
        this.historyRepository = historyRepository;
    }

    @Override
    public List<VehicleRegistrationHistoryResponse> getMyVehicleHistory(
            Long vehicleId, String citizenEmail) {

        User citizen = userRepository.findByEmail(citizenEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Citizen not found"));

        VehicleRegistration vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Vehicle not found"));

        if (!vehicle.getCitizen().getUserId().equals(citizen.getUserId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not allowed to access this vehicle history");
        }

        return getHistory(vehicleId);
    }

    @Override
    public List<VehicleRegistrationHistoryResponse> getAllVehicleHistory(
            Long vehicleId) {

        if (!vehicleRepository.existsById(vehicleId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Vehicle not found");
        }

        return getHistory(vehicleId);
    }

    private List<VehicleRegistrationHistoryResponse> getHistory(
            Long vehicleId) {

        return historyRepository
                .findByVehicleVehicleIdOrderByChangedAtAsc(vehicleId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private VehicleRegistrationHistoryResponse mapToResponse(
            VehicleRegistrationStatusHistory history) {

        VehicleRegistrationHistoryResponse response =
                new VehicleRegistrationHistoryResponse();

        response.setHistoryId(history.getHistoryId());
        response.setVehicleId(history.getVehicle().getVehicleId());
        response.setPreviousStatus(history.getPreviousStatus());
        response.setNewStatus(history.getNewStatus());
        response.setRemarks(history.getRemarks());
        response.setChangedBy(history.getChangedBy());
        response.setChangedAt(history.getChangedAt());

        return response;
    }
}
