
package com.roadseva.service;

import java.util.List;

import com.roadseva.dto.VehicleInsuranceRequest;
import com.roadseva.dto.VehicleInsuranceResponse;

public interface VehicleInsuranceService {

    // Citizen: Add vehicle insurance
    VehicleInsuranceResponse addInsurance(
            VehicleInsuranceRequest request,
            String citizenEmail);

    // Citizen: View own insurance records
    List<VehicleInsuranceResponse> getMyInsurances(
            String citizenEmail);

    // Citizen: View one insurance record
    VehicleInsuranceResponse getMyInsuranceById(
            Long insuranceId,
            String citizenEmail);

    // Admin: View all insurance records
    List<VehicleInsuranceResponse> getAllInsurances();

    // Admin: Verify insurance
    VehicleInsuranceResponse verifyInsurance(
            Long insuranceId,
            String remarks,
            String adminEmail);

    // Admin: Reject insurance
    VehicleInsuranceResponse rejectInsurance(
            Long insuranceId,
            String remarks,
            String adminEmail);
    
    VehicleInsuranceResponse uploadDocument(
            Long insuranceId,
            String documentPath,
            String citizenEmail);
}
