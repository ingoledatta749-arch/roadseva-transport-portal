
package com.roadseva.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.roadseva.dto.DrivingLicenceRequest;
import com.roadseva.dto.DrivingLicenceResponse;
import com.roadseva.dto.DrivingLicenceStatusHistoryResponse;
import com.roadseva.entity.DrivingLicenceApplication;
import com.roadseva.entity.DrivingLicenceStatusHistory;
import com.roadseva.entity.User;
import com.roadseva.repository.DrivingLicenceRepository;
import com.roadseva.repository.DrivingLicenceStatusHistoryRepository;
import com.roadseva.repository.UserRepository;
import com.roadseva.service.DrivingLicenceService;

@Service
@Transactional
public class DrivingLicenceServiceImpl implements DrivingLicenceService {

    private final DrivingLicenceRepository drivingLicenceRepository;
    private final UserRepository userRepository;
    private final DrivingLicenceStatusHistoryRepository historyRepository;

    public DrivingLicenceServiceImpl(
            DrivingLicenceRepository drivingLicenceRepository,
            UserRepository userRepository,
            DrivingLicenceStatusHistoryRepository historyRepository) {

        this.drivingLicenceRepository = drivingLicenceRepository;
        this.userRepository = userRepository;
        this.historyRepository = historyRepository;
    }

    // Citizen applies for a driving licence
    @Override
    public DrivingLicenceResponse applyForLicence(
            DrivingLicenceRequest request,
            String citizenEmail) {

        User citizen = userRepository.findByEmail(citizenEmail)
                .orElseThrow(() ->
                        new RuntimeException("Citizen not found"));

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
        application.setCitizen(citizen);
        application.setStatus("SUBMITTED");

        DrivingLicenceApplication savedApplication =
                drivingLicenceRepository.save(application);

        // Save initial application status history
        DrivingLicenceStatusHistory history =
                new DrivingLicenceStatusHistory();

        history.setApplication(savedApplication);
        history.setPreviousStatus(null);
        history.setNewStatus("SUBMITTED");
        history.setRemarks("Driving licence application submitted");
        history.setChangedBy(citizenEmail);

        historyRepository.save(history);

        return mapToResponse(savedApplication);
    }

    // Citizen views their own applications
    @Override
    @Transactional(readOnly = true)
    public List<DrivingLicenceResponse> getMyApplications(
            String citizenEmail) {

        User citizen = userRepository.findByEmail(citizenEmail)
                .orElseThrow(() ->
                        new RuntimeException("Citizen not found"));

        return drivingLicenceRepository
                .findByCitizenUserId(citizen.getUserId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Admin views all applications
    @Override
    @Transactional(readOnly = true)
    public List<DrivingLicenceResponse> getAllApplications() {

        return drivingLicenceRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get application by ID
    @Override
    @Transactional(readOnly = true)
    public DrivingLicenceResponse getApplicationById(
            Long applicationId) {

        DrivingLicenceApplication application =
                drivingLicenceRepository.findById(applicationId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Application not found"));

        return mapToResponse(application);
    }

    // Original status update method
    @Override
    public DrivingLicenceResponse updateApplicationStatus(
            Long applicationId,
            String status) {

        return updateApplicationStatus(
                applicationId,
                status,
                "Application status updated",
                "SYSTEM"
        );
    }

    // Admin updates application status with remarks
    @Override
    public DrivingLicenceResponse updateApplicationStatus(
            Long applicationId,
            String status,
            String remarks,
            String adminEmail) {

        List<String> allowedStatuses = List.of(
                "SUBMITTED",
                "UNDER_REVIEW",
                "APPROVED",
                "REJECTED",
                "TEST_SCHEDULED",
                "COMPLETED"
        );

        if (status == null || !allowedStatuses.contains(status)) {
            throw new RuntimeException("Invalid application status");
        }

        DrivingLicenceApplication application =
                drivingLicenceRepository.findById(applicationId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Application not found"));

        String previousStatus = application.getStatus();

        // Update application status
        application.setStatus(status);

        DrivingLicenceApplication updatedApplication =
                drivingLicenceRepository.save(application);

        // Save status history
        DrivingLicenceStatusHistory history =
                new DrivingLicenceStatusHistory();

        history.setApplication(updatedApplication);
        history.setPreviousStatus(previousStatus);
        history.setNewStatus(status);
        history.setRemarks(remarks);
        history.setChangedBy(adminEmail);

        historyRepository.save(history);

        return mapToResponse(updatedApplication);
    }

    // Citizen views their own application status history
    @Override
    @Transactional(readOnly = true)
    public List<DrivingLicenceStatusHistoryResponse> getApplicationHistory(
            Long applicationId,
            String citizenEmail) {

        DrivingLicenceApplication application =
                drivingLicenceRepository.findById(applicationId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Application not found"));

        User citizen = userRepository.findByEmail(citizenEmail)
                .orElseThrow(() ->
                        new RuntimeException("Citizen not found"));

        // Verify application ownership
        if (!application.getCitizen().getUserId()
                .equals(citizen.getUserId())) {

            throw new RuntimeException("Access denied");
        }

        return historyRepository
                .findByApplicationApplicationIdOrderByChangedAtAsc(
                        applicationId)
                .stream()
                .map(history -> {

                    DrivingLicenceStatusHistoryResponse response =
                            new DrivingLicenceStatusHistoryResponse();

                    response.setHistoryId(history.getHistoryId());
                    response.setApplicationId(applicationId);
                    response.setPreviousStatus(
                            history.getPreviousStatus());
                    response.setNewStatus(history.getNewStatus());
                    response.setRemarks(history.getRemarks());
                    response.setChangedBy(history.getChangedBy());
                    response.setChangedAt(history.getChangedAt());

                    return response;
                })
                .toList();
    }

    // Convert entity to response DTO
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
        response.setCitizenId(
                application.getCitizen().getUserId());

        return response;
    }
}
