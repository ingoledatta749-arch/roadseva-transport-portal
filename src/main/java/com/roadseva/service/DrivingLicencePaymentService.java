
package com.roadseva.service;

import java.util.List;

import com.roadseva.dto.DrivingLicencePaymentRequest;
import com.roadseva.dto.DrivingLicencePaymentResponse;
import com.roadseva.dto.DrivingLicencePaymentUpdateRequest;

public interface DrivingLicencePaymentService {

    DrivingLicencePaymentResponse createPayment(
            Long applicationId,
            DrivingLicencePaymentRequest request,
            String citizenEmail);

    List<DrivingLicencePaymentResponse> getMyPayments(
            String citizenEmail);

    DrivingLicencePaymentResponse getPaymentById(
            Long paymentId,
            String citizenEmail);

    List<DrivingLicencePaymentResponse> getAllPayments();

    DrivingLicencePaymentResponse updatePaymentStatus(
            Long paymentId,
            DrivingLicencePaymentUpdateRequest request,
            String adminEmail);
}
