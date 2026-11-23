
package com.roadseva.service;

import java.util.List;

import com.roadseva.dto.DrivingLicenceRequest;
import com.roadseva.dto.DrivingLicenceResponse;
import com.roadseva.dto.DrivingLicenceStatusHistoryResponse;

public interface DrivingLicenceService {

    DrivingLicenceResponse applyForLicence(
            DrivingLicenceRequest request,
            String citizenEmail);

    List<DrivingLicenceResponse> getMyApplications(
            String citizenEmail);

    List<DrivingLicenceResponse> getAllApplications();

    DrivingLicenceResponse getApplicationById(
            Long applicationId);

    // Existing status update method
    DrivingLicenceResponse updateApplicationStatus(
            Long applicationId,
            String status);

    // Status update with remarks and admin email
    DrivingLicenceResponse updateApplicationStatus(
            Long applicationId,
            String status,
            String remarks,
            String adminEmail);

    // Citizen application status history
    List<DrivingLicenceStatusHistoryResponse> getApplicationHistory(
            Long applicationId,
            String citizenEmail);
}
