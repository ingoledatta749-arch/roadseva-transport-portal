
package com.roadseva.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.roadseva.dto.ServiceRequestRequest;
import com.roadseva.dto.ServiceRequestResponse;
import com.roadseva.entity.ServiceRequest;
import com.roadseva.entity.User;
import com.roadseva.repository.ServiceRequestRepository;
import com.roadseva.repository.UserRepository;
import com.roadseva.service.ServiceRequestService;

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

    // Citizen: Create complaint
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

        serviceRequest.setStatus("SUBMITTED");

        ServiceRequest savedRequest =
                serviceRequestRepository.save(serviceRequest);

        return mapToResponse(savedRequest);
    }

    // Citizen: View own complaints
    @Override
    @Transactional(readOnly = true)
    public List<ServiceRequestResponse> getMyRequests(String citizenEmail) {

        User citizen = userRepository.findByEmail(citizenEmail)
                .orElseThrow(() ->
                        new RuntimeException("Citizen not found"));

        return serviceRequestRepository
                .findByCitizenUserId(citizen.getUserId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Admin: View all complaints
    @Override
    @Transactional(readOnly = true)
    public List<ServiceRequestResponse> getAllRequests() {

        return serviceRequestRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Admin: View complaint by ID
    @Override
    @Transactional(readOnly = true)
    public ServiceRequestResponse getRequestById(Long requestId) {

        ServiceRequest request = serviceRequestRepository
                .findById(requestId)
                .orElseThrow(() ->
                        new RuntimeException("Complaint not found: " + requestId));

        return mapToResponse(request);
    }

    // Admin: Update complaint status
    @Override
    public ServiceRequestResponse updateRequestStatus(
            Long requestId,
            String status) {

        List<String> allowedStatuses = List.of(
                "SUBMITTED",
                "IN_PROGRESS",
                "RESOLVED",
                "REJECTED"
        );

        String updatedStatus = status.toUpperCase().trim();

        if (!allowedStatuses.contains(updatedStatus)) {
            throw new RuntimeException("Invalid complaint status");
        }

        ServiceRequest request = serviceRequestRepository
                .findById(requestId)
                .orElseThrow(() ->
                        new RuntimeException("Complaint not found: " + requestId));

        request.setStatus(updatedStatus);

        ServiceRequest updatedRequest =
                serviceRequestRepository.save(request);

        return mapToResponse(updatedRequest);
    }

    // Convert entity to response DTO
    private ServiceRequestResponse mapToResponse(ServiceRequest request) {

        ServiceRequestResponse response = new ServiceRequestResponse();

        response.setRequestId(request.getRequestId());
        response.setTitle(request.getTitle());
        response.setDescription(request.getDescription());
        response.setCategory(request.getCategory());
        response.setLocation(request.getLocation());
        response.setStatus(request.getStatus());
        response.setCreatedAt(request.getCreatedAt());
        response.setCitizenId(request.getCitizen().getUserId());

        return response;
    }
}
