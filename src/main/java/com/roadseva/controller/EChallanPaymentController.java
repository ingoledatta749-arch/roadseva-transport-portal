
package com.roadseva.controller;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.roadseva.dto.EChallanPaymentResponse;
import com.roadseva.service.EChallanService;

@RestController
@RequestMapping("/api/e-challan-payments")
public class EChallanPaymentController {

    private final EChallanService eChallanService;

    public EChallanPaymentController(
            EChallanService eChallanService) {
        this.eChallanService = eChallanService;
    }

    // Citizen: View my payment history
    @GetMapping("/my")
    public List<EChallanPaymentResponse> getMyPaymentHistory(
            Authentication authentication) {

        return eChallanService.getMyPaymentHistory(
                authentication.getName());
    }
}
