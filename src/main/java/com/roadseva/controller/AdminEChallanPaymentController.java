
package com.roadseva.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.roadseva.dto.EChallanPaymentResponse;
import com.roadseva.service.EChallanService;

@RestController
@RequestMapping("/api/admin/e-challans")
public class AdminEChallanPaymentController {

    private final EChallanService eChallanService;

    public AdminEChallanPaymentController(EChallanService eChallanService) {
        this.eChallanService = eChallanService;
    }

    // Admin: View payment history for a particular challan
    @GetMapping("/{challanId}/payments")
    public ResponseEntity<List<EChallanPaymentResponse>> getPaymentsByChallan(
            @PathVariable Long challanId) {

        return ResponseEntity.ok(
                eChallanService.getPaymentsByChallan(challanId)
        );
    }
}
