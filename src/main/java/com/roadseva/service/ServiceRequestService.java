
package com.roadseva.service;

import java.util.List;

import com.roadseva.dto.ServiceRequestRequest;
import com.roadseva.dto.ServiceRequestResponse;

public interface ServiceRequestService {

    ServiceRequestResponse createRequest(
            ServiceRequestRequest request,
            String citizenEmail
    );

    List<ServiceRequestResponse> getMyRequests(String citizenEmail);

}
