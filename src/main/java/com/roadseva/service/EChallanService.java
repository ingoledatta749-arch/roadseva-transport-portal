
package com.roadseva.service;

import java.util.List;

import com.roadseva.dto.EChallanRequest;
import com.roadseva.dto.EChallanResponse;
import com.roadseva.dto.EChallanPaymentResponse;

public interface EChallanService {

    EChallanResponse createChallan(
            EChallanRequest request, String adminEmail);

    List<EChallanResponse> getMyChallans(String citizenEmail);

    List<EChallanResponse> getAllChallans();

    EChallanResponse getChallanById(
            Long challanId, String citizenEmail);

    EChallanResponse payChallan(
            Long challanId, String citizenEmail);

    EChallanResponse cancelChallan(
            Long challanId, String adminEmail);

    List<EChallanPaymentResponse> getMyPaymentHistory(
            String citizenEmail);
    
    List<EChallanPaymentResponse> getPaymentsByChallan(Long challanId);

    List<EChallanPaymentResponse> getChallanPaymentHistory(
            Long challanId, String adminEmail);
}
