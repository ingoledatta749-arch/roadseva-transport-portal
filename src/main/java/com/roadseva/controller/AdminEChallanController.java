
package com.roadseva.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.roadseva.dto.EChallanRequest;
import com.roadseva.dto.EChallanResponse;
import com.roadseva.service.EChallanService;

import org.springframework.security.core.Authentication;

@RestController
@RequestMapping("/api/admin/e-challans")
public class AdminEChallanController {

    private final EChallanService eChallanService;

    public AdminEChallanController(EChallanService eChallanService) {
        this.eChallanService = eChallanService;
    }

    // Admin: Create a new e-challan
    @PostMapping
    public EChallanResponse createChallan(
            @RequestBody EChallanRequest request,
            Authentication authentication) {
        return eChallanService.createChallan(
                request, authentication.getName());
    }

    // Admin: View all e-challans
    @GetMapping
    public List<EChallanResponse> getAllChallans() {
        return eChallanService.getAllChallans();
    }

    // Admin: Cancel an e-challan
    @PutMapping("/{challanId}/cancel")
    public EChallanResponse cancelChallan(
            @PathVariable Long challanId,
            Authentication authentication) {
        return eChallanService.cancelChallan(
                challanId, authentication.getName());
    }
}
