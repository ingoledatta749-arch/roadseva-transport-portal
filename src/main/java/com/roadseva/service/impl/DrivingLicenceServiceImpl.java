
package com.roadseva.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.roadseva.dto.DrivingLicenceRequest;
import com.roadseva.dto.DrivingLicenceResponse;
import com.roadseva.entity.DrivingLicenceApplication;
import com.roadseva.entity.User;
import com.roadseva.repository.DrivingLicenceRepository;
import com.roadseva.repository.UserRepository;
import com.roadseva.service.DrivingLicenceService;

@Service
@Transactional
public class DrivingLicenceServiceImpl implements DrivingLicenceService {

    private final DrivingLicenceRepository drivingLicenceRepository;
    private final UserRepository userRepository;

    public DrivingLicenceServiceImpl(
            DrivingLicenceRepository drivingLicenceRepository,
            UserRepository userRepository) {
        this.drivingLicenceRepository = drivingLicenceRepository;
        this.userRepository = userRepository;
    }

    @Override
    public DrivingLicenceResponse applyForLicence(
            DrivingLicenceRequest request,
            String citizenEmail) {

        User citizen = userRepository.findByEmail(citizenEmail)
                .orElseThrow(() -> new RuntimeException("Citizen not found"));

        if (!List.of("LEARNER", "PERMANENT", "RENEWAL")
                .contains(request.getApplicationType())) {
            throw new RuntimeException("Invalid application type");
        }

        DrivingLicenceApplication application =
                new DrivingLicenceApplication();

        application.setApplicationType(request.getApplicationType());
        application.setApplicantName(request.getApplicantName());
        application.setDateOfBirth(request.getDateOfBirth());
        application.setAddress(request.getAddress());
        application.setRtoOffice(request.getRtoOffice());
        application.setVehicleClass(request.getVehicleClass());
        application.setStatus("SUBMITTED");
        application.setCitizen(citizen);

        DrivingLicenceApplication saved =
                drivingLicenceRepository.save(application);

        return mapToResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DrivingLicenceResponse> getMyApplications(
            String citizenEmail) {

        User citizen = userRepository.findByEmail(citizenEmail)
                .orElseThrow(() -> new RuntimeException("Citizen not found"));

        return drivingLicenceRepository
                .findByCitizenUserId(citizen.getUserId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<DrivingLicenceResponse> getAllApplications() {

        return drivingLicenceRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DrivingLicenceResponse getApplicationById(Long applicationId) {

        DrivingLicenceApplication application =
                drivingLicenceRepository.findById(applicationId)
                .orElseThrow(() ->
                        new RuntimeException("Application not found"));

        return mapToResponse(application);
    }

    @Override
    public DrivingLicenceResponse updateApplicationStatus(
            Long applicationId,
            String status) {

        List<String> allowedStatuses = List.of(
                "SUBMITTED",
                "UNDER_REVIEW",
                "APPROVED",
                "REJECTED",
                "TEST_SCHEDULED",
                "COMPLETED"
        );

        if (!allowedStatuses.contains(status)) {
            throw new RuntimeException("Invalid application status");
        }

        DrivingLicenceApplication application =
                drivingLicenceRepository.findById(applicationId)
                .orElseThrow(() ->
                        new RuntimeException("Application not found"));

        application.setStatus(status);

        DrivingLicenceApplication updated =
                drivingLicenceRepository.save(application);

        return mapToResponse(updated);
    }

    private DrivingLicenceResponse mapToResponse(
            DrivingLicenceApplication application) {

        DrivingLicenceResponse response =
                new DrivingLicenceResponse();

        response.setApplicationId(application.getApplicationId());
        response.setApplicationType(application.getApplicationType());
        response.setApplicantName(application.getApplicantName());
        response.setDateOfBirth(application.getDateOfBirth());
        response.setAddress(application.getAddress());
        response.setRtoOffice(application.getRtoOffice());
        response.setVehicleClass(application.getVehicleClass());
        response.setStatus(application.getStatus());
        response.setSubmittedAt(application.getSubmittedAt());
        response.setCitizenId(application.getCitizen().getUserId());

        return response;
    }
}
