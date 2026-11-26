
package com.roadseva.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.roadseva.dto.DrivingLicencePaymentResponse;
import com.roadseva.dto.DrivingLicencePaymentUpdateRequest;
import com.roadseva.service.DrivingLicencePaymentService;

import org.springframework.security.core.Authentication;

@RestController
@RequestMapping("/api/admin/driving-licence-payments")
public class AdminDrivingLicencePaymentController {

    private final DrivingLicencePaymentService paymentService;

    public AdminDrivingLicencePaymentController(
            DrivingLicencePaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @GetMapping
    public List<DrivingLicencePaymentResponse> getAllPayments() {
        return paymentService.getAllPayments();
    }

    @PutMapping("/{paymentId}/status")
    public DrivingLicencePaymentResponse updatePaymentStatus(
            @PathVariable Long paymentId,
            @RequestBody DrivingLicencePaymentUpdateRequest request,
            Authentication authentication) {

        return paymentService.updatePaymentStatus(
                paymentId, request, authentication.getName());
    }
}
