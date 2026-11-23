
package com.roadseva.service;

import java.util.List;

import com.roadseva.dto.DrivingLicenceAppointmentRequest;
import com.roadseva.dto.DrivingLicenceAppointmentResponse;
import com.roadseva.dto.DrivingLicenceAppointmentReviewRequest;

public interface DrivingLicenceAppointmentService {

    DrivingLicenceAppointmentResponse requestAppointment(
            Long applicationId,
            DrivingLicenceAppointmentRequest request,
            String citizenEmail);

    List<DrivingLicenceAppointmentResponse> getMyAppointments(
            String citizenEmail);

    List<DrivingLicenceAppointmentResponse> getAllAppointments();

    DrivingLicenceAppointmentResponse reviewAppointment(
            Long appointmentId,
            DrivingLicenceAppointmentReviewRequest request,
            String adminEmail);
}

