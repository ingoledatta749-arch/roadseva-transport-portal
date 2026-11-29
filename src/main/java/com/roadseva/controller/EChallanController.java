
package com.roadseva.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.roadseva.dto.EChallanResponse;
import com.roadseva.service.EChallanService;

import org.springframework.security.core.Authentication;

@RestController
@RequestMapping("/api/e-challans")
public class EChallanController {

    private final EChallanService eChallanService;

    public EChallanController(EChallanService eChallanService) {
        this.eChallanService = eChallanService;
    }

    // Citizen: View all my e-challans
    @GetMapping("/my")
    public List<EChallanResponse> getMyChallans(
            Authentication authentication) {
        return eChallanService.getMyChallans(authentication.getName());
    }

    // Citizen: View one e-challan
    @GetMapping("/{challanId}")
    public EChallanResponse getChallanById(
            @PathVariable Long challanId,
            Authentication authentication) {
        return eChallanService.getChallanById(
                challanId, authentication.getName());
    }

    // Citizen: Simulate e-challan payment (demo only)
    @PostMapping("/{challanId}/pay")
    public EChallanResponse payChallan(
            @PathVariable Long challanId,
            Authentication authentication) {
        return eChallanService.payChallan(
                challanId, authentication.getName());
    }
}
