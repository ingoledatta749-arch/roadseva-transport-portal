
package com.roadseva.service;

import java.util.List;

import com.roadseva.dto.DrivingLicenceRequest;
import com.roadseva.dto.DrivingLicenceResponse;

public interface DrivingLicenceService {

    // Citizen applies for a driving licence
    DrivingLicenceResponse applyForLicence(
            DrivingLicenceRequest request,
            String citizenEmail
    );

    // Citizen views their own applications
    List<DrivingLicenceResponse> getMyApplications(
            String citizenEmail
    );

    // Admin views all applications
    List<DrivingLicenceResponse> getAllApplications();

    // Get application details by ID
    DrivingLicenceResponse getApplicationById(
            Long applicationId
    );

    // Admin updates application status
    DrivingLicenceResponse updateApplicationStatus(
            Long applicationId,
            String status
    );
}
