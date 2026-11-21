
package com.roadseva.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.roadseva.dto.ServiceRequestRequest;
import com.roadseva.dto.ServiceRequestResponse;
import com.roadseva.service.ServiceRequestService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/service-requests")
public class ServiceRequestController {

    private final ServiceRequestService serviceRequestService;

    public ServiceRequestController(
            ServiceRequestService serviceRequestService) {
        this.serviceRequestService = serviceRequestService;
    }

    @PostMapping
    public ResponseEntity<ServiceRequestResponse> createRequest(
            @Valid @RequestBody ServiceRequestRequest request,
            Authentication authentication) {

        String citizenEmail = authentication.getName();

        ServiceRequestResponse response =
                serviceRequestService.createRequest(
                        request,
                        citizenEmail
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/my-requests")
    public ResponseEntity<List<ServiceRequestResponse>> getMyRequests(
            Authentication authentication) {

        String citizenEmail = authentication.getName();

        List<ServiceRequestResponse> requests =
                serviceRequestService.getMyRequests(citizenEmail);

        return ResponseEntity.ok(requests);
    }
}
