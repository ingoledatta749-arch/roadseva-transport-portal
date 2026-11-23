
package com.roadseva.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.roadseva.dto.ServiceRequestResponse;
import com.roadseva.service.ServiceRequestService;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final ServiceRequestService serviceRequestService;

    public AdminController(ServiceRequestService serviceRequestService) {
        this.serviceRequestService = serviceRequestService;
    }

    // View all citizen complaints
    @GetMapping("/service-requests")
    public ResponseEntity<List<ServiceRequestResponse>> getAllRequests() {
        return ResponseEntity.ok(
                serviceRequestService.getAllRequests()
        );
    }

    // View complaint details by ID
    @GetMapping("/service-requests/{requestId}")
    public ResponseEntity<ServiceRequestResponse> getRequestById(
            @PathVariable Long requestId) {

        return ResponseEntity.ok(
                serviceRequestService.getRequestById(requestId)
        );
    }

    // Update complaint status
    @PutMapping("/service-requests/{requestId}/status")
    public ResponseEntity<ServiceRequestResponse> updateRequestStatus(
            @PathVariable Long requestId,
            @RequestParam String status) {

        return ResponseEntity.ok(
                serviceRequestService.updateRequestStatus(requestId, status)
        );
    }
}
