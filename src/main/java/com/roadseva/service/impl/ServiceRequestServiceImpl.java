
package com.roadseva.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.roadseva.dto.ServiceRequestRequest;
import com.roadseva.dto.ServiceRequestResponse;
import com.roadseva.entity.ServiceRequest;
import com.roadseva.entity.User;
import com.roadseva.repository.ServiceRequestRepository;
import com.roadseva.repository.UserRepository;

@Service
@Transactional
public class ServiceRequestServiceImpl implements ServiceRequestService {

    private final ServiceRequestRepository serviceRequestRepository;
    private final UserRepository userRepository;

    public ServiceRequestServiceImpl(
            ServiceRequestRepository serviceRequestRepository,
            UserRepository userRepository) {

        this.serviceRequestRepository = serviceRequestRepository;
        this.userRepository = userRepository;
    }

    @Override
    public ServiceRequestResponse createRequest(
            ServiceRequestRequest request,
            String citizenEmail) {

        User citizen = userRepository.findByEmail(citizenEmail)
                .orElseThrow(() ->
                        new RuntimeException("Citizen not found"));

        ServiceRequest serviceRequest = new ServiceRequest();

        serviceRequest.setTitle(request.getTitle());
        serviceRequest.setDescription(request.getDescription());
        serviceRequest.setCategory(request.getCategory());
        serviceRequest.setLocation(request.getLocation());
        serviceRequest.setCitizen(citizen);

        ServiceRequest savedRequest =
                serviceRequestRepository.save(serviceRequest);

        return convertToResponse(savedRequest);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ServiceRequestResponse> getMyRequests(String citizenEmail) {

        User citizen = userRepository.findByEmail(citizenEmail)
                .orElseThrow(() ->
                        new RuntimeException("Citizen not found"));

        List<ServiceRequest> requests =
                serviceRequestRepository.findByCitizenUserId(
                        citizen.getUserId());

        return requests.stream()
                .map(this::convertToResponse)
                .toList();
    }

    private ServiceRequestResponse convertToResponse(
            ServiceRequest request) {

        return new ServiceRequestResponse(
                request.getRequestId(),
                request.getTitle(),
                request.getDescription(),
                request.getCategory(),
                request.getLocation(),
                request.getStatus(),
                request.getCreatedAt(),
                request.getCitizen().getUserId()
        );
    }
}
