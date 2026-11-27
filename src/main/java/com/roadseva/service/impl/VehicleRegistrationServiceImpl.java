
package com.roadseva.service.impl;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.roadseva.dto.VehicleRegistrationRequest;
import com.roadseva.dto.VehicleRegistrationResponse;
import com.roadseva.dto.VehicleRegistrationStatusRequest;
import com.roadseva.entity.User;
import com.roadseva.entity.VehicleRegistration;
import com.roadseva.entity.VehicleRegistrationStatusHistory;
import com.roadseva.repository.UserRepository;
import com.roadseva.repository.VehicleRegistrationRepository;
import com.roadseva.repository.VehicleRegistrationStatusHistoryRepository;
import com.roadseva.service.VehicleRegistrationService;

@Service
@Transactional
public class VehicleRegistrationServiceImpl
        implements VehicleRegistrationService {

    private final VehicleRegistrationRepository vehicleRepository;
    private final UserRepository userRepository;
    private final VehicleRegistrationStatusHistoryRepository historyRepository;

    private static final Set<String> VEHICLE_TYPES =
            Set.of("TWO_WHEELER", "FOUR_WHEELER", "COMMERCIAL");

    private static final Set<String> FUEL_TYPES =
            Set.of("PETROL", "DIESEL", "CNG", "ELECTRIC", "HYBRID");

    private static final Set<String> ALLOWED_STATUSES =
            Set.of("APPROVED", "REJECTED");

    public VehicleRegistrationServiceImpl(
            VehicleRegistrationRepository vehicleRepository,
            UserRepository userRepository,
            VehicleRegistrationStatusHistoryRepository historyRepository) {

        this.vehicleRepository = vehicleRepository;
        this.userRepository = userRepository;
        this.historyRepository = historyRepository;
    }

    @Override
    public VehicleRegistrationResponse registerVehicle(
            VehicleRegistrationRequest request,
            String citizenEmail) {

        User citizen = userRepository.findByEmail(citizenEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Citizen not found"));

        validateRequest(request);

        String registrationNumber =
                request.getRegistrationNumber().trim()
                        .toUpperCase(Locale.ROOT);

        String chassisNumber =
                request.getChassisNumber().trim()
                        .toUpperCase(Locale.ROOT);

        String engineNumber =
                request.getEngineNumber().trim()
                        .toUpperCase(Locale.ROOT);

        if (vehicleRepository.existsByRegistrationNumber(registrationNumber)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Registration number already exists");
        }

        if (vehicleRepository.existsByChassisNumber(chassisNumber)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Chassis number already exists");
        }

        VehicleRegistration vehicle = new VehicleRegistration();
        vehicle.setRegistrationNumber(registrationNumber);
        vehicle.setVehicleType(request.getVehicleType()
                .trim().toUpperCase(Locale.ROOT));
        vehicle.setVehicleMake(request.getVehicleMake().trim());
        vehicle.setVehicleModel(request.getVehicleModel().trim());
        vehicle.setFuelType(request.getFuelType()
                .trim().toUpperCase(Locale.ROOT));
        vehicle.setChassisNumber(chassisNumber);
        vehicle.setEngineNumber(engineNumber);
        vehicle.setManufacturingDate(request.getManufacturingDate());
        vehicle.setRegistrationDate(request.getRegistrationDate());
        vehicle.setRtoOffice(request.getRtoOffice().trim());
        vehicle.setOwnerName(request.getOwnerName().trim());
        vehicle.setStatus("PENDING");
        vehicle.setCitizen(citizen);

        VehicleRegistration saved = vehicleRepository.save(vehicle);

        // Record initial PENDING status.
        saveStatusHistory(
                saved,
                null,
                "PENDING",
                "Vehicle registration submitted",
                citizenEmail);

        return mapToResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehicleRegistrationResponse> getMyVehicles(
            String citizenEmail) {

        User citizen = userRepository.findByEmail(citizenEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Citizen not found"));

        return vehicleRepository
                .findByCitizenUserIdOrderByCreatedAtDesc(citizen.getUserId())
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public VehicleRegistrationResponse getMyVehicleById(
            Long vehicleId,
            String citizenEmail) {

        User citizen = userRepository.findByEmail(citizenEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Citizen not found"));

        VehicleRegistration vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Vehicle not found"));

        if (!vehicle.getCitizen().getUserId()
                .equals(citizen.getUserId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not allowed to access this vehicle");
        }

        return mapToResponse(vehicle);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehicleRegistrationResponse> getAllVehicles() {

        return vehicleRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public VehicleRegistrationResponse updateVehicleStatus(
            Long vehicleId,
            VehicleRegistrationStatusRequest request,
            String adminEmail) {

        User admin = userRepository.findByEmail(adminEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Admin not found"));

        if (!"ADMIN".equalsIgnoreCase(admin.getRole())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Admin access required");
        }

        if (request.getStatus() == null
                || !ALLOWED_STATUSES.contains(
                        request.getStatus().trim().toUpperCase(Locale.ROOT))) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Status must be APPROVED or REJECTED");
        }

        if (request.getRemarks() == null
                || request.getRemarks().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Review remarks are required");
        }

        VehicleRegistration vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Vehicle not found"));

        if (!"PENDING".equals(vehicle.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only pending vehicle registrations can be reviewed");
        }

        String previousStatus = vehicle.getStatus();
        String newStatus = request.getStatus().trim()
                .toUpperCase(Locale.ROOT);

        vehicle.setStatus(newStatus);

        VehicleRegistration saved = vehicleRepository.save(vehicle);

        // Record admin's status change.
        saveStatusHistory(
                saved,
                previousStatus,
                newStatus,
                request.getRemarks().trim(),
                adminEmail);

        return mapToResponse(saved);
    }

    private void saveStatusHistory(
            VehicleRegistration vehicle,
            String previousStatus,
            String newStatus,
            String remarks,
            String changedBy) {

        VehicleRegistrationStatusHistory history =
                new VehicleRegistrationStatusHistory();

        history.setVehicle(vehicle);
        history.setPreviousStatus(previousStatus);
        history.setNewStatus(newStatus);
        history.setRemarks(remarks);
        history.setChangedBy(changedBy);

        historyRepository.save(history);
    }

    private void validateRequest(VehicleRegistrationRequest request) {

        if (request == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Request body is required");
        }

        requireText(request.getRegistrationNumber(), "Registration number");
        requireText(request.getVehicleType(), "Vehicle type");
        requireText(request.getVehicleMake(), "Vehicle make");
        requireText(request.getVehicleModel(), "Vehicle model");
        requireText(request.getFuelType(), "Fuel type");
        requireText(request.getChassisNumber(), "Chassis number");
        requireText(request.getEngineNumber(), "Engine number");
        requireText(request.getRtoOffice(), "RTO office");
        requireText(request.getOwnerName(), "Owner name");

        String vehicleType =
                request.getVehicleType().trim().toUpperCase(Locale.ROOT);

        if (!VEHICLE_TYPES.contains(vehicleType)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Vehicle type must be TWO_WHEELER, FOUR_WHEELER or COMMERCIAL");
        }

        String fuelType =
                request.getFuelType().trim().toUpperCase(Locale.ROOT);

        if (!FUEL_TYPES.contains(fuelType)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid fuel type");
        }

        if (request.getManufacturingDate() == null
                || request.getManufacturingDate().isAfter(LocalDate.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Valid manufacturing date is required");
        }

        if (request.getRegistrationDate() != null
                && request.getRegistrationDate().isAfter(LocalDate.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Registration date cannot be in the future");
        }
    }

    private void requireText(String value, String fieldName) {

        if (value == null || value.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    fieldName + " is required");
        }
    }

    private VehicleRegistrationResponse mapToResponse(
            VehicleRegistration vehicle) {

        VehicleRegistrationResponse response =
                new VehicleRegistrationResponse();

        response.setVehicleId(vehicle.getVehicleId());
        response.setRegistrationNumber(vehicle.getRegistrationNumber());
        response.setVehicleType(vehicle.getVehicleType());
        response.setVehicleMake(vehicle.getVehicleMake());
        response.setVehicleModel(vehicle.getVehicleModel());
        response.setFuelType(vehicle.getFuelType());
        response.setChassisNumber(vehicle.getChassisNumber());
        response.setEngineNumber(vehicle.getEngineNumber());
        response.setManufacturingDate(vehicle.getManufacturingDate());
        response.setRegistrationDate(vehicle.getRegistrationDate());
        response.setRtoOffice(vehicle.getRtoOffice());
        response.setOwnerName(vehicle.getOwnerName());
        response.setStatus(vehicle.getStatus());
        response.setCreatedAt(vehicle.getCreatedAt());
        response.setCitizenId(vehicle.getCitizen().getUserId());

        return response;
    }
}
