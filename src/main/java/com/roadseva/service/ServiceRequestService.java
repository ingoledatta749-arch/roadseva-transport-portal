
package com.roadseva.service;

import java.util.List;

import com.roadseva.dto.ServiceRequestRequest;
import com.roadseva.dto.ServiceRequestResponse;

public interface ServiceRequestService {

    // Citizen operations
    ServiceRequestResponse createRequest(
            ServiceRequestRequest request,
            String citizenEmail
    );

    List<ServiceRequestResponse> getMyRequests(
            String citizenEmail
    );

    // Admin operations
    List<ServiceRequestResponse> getAllRequests();

    ServiceRequestResponse getRequestById(Long requestId);

    ServiceRequestResponse updateRequestStatus(
            Long requestId,
            String status
    );
}
