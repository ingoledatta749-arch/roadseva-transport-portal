
package com.roadseva.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.roadseva.dto.DrivingLicencePaymentRequest;
import com.roadseva.dto.DrivingLicencePaymentResponse;
import com.roadseva.service.DrivingLicencePaymentService;

import org.springframework.security.core.Authentication;

@RestController
@RequestMapping("/api/driving-licences")
public class DrivingLicencePaymentController {

    private final DrivingLicencePaymentService paymentService;

    public DrivingLicencePaymentController(
            DrivingLicencePaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/{applicationId}/payments")
    @ResponseStatus(HttpStatus.CREATED)
    public DrivingLicencePaymentResponse createPayment(
            @PathVariable Long applicationId,
            @RequestBody DrivingLicencePaymentRequest request,
            Authentication authentication) {

        return paymentService.createPayment(
                applicationId, request, authentication.getName());
    }

    @GetMapping("/payments/my-payments")
    public List<DrivingLicencePaymentResponse> getMyPayments(
            Authentication authentication) {

        return paymentService.getMyPayments(authentication.getName());
    }

    @GetMapping("/payments/{paymentId}")
    public DrivingLicencePaymentResponse getPaymentById(
            @PathVariable Long paymentId,
            Authentication authentication) {

        return paymentService.getPaymentById(
                paymentId, authentication.getName());
    }
}
