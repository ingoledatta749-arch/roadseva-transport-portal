
package com.roadseva.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.roadseva.dto.DrivingLicenceAppointmentRequest;
import com.roadseva.dto.DrivingLicenceAppointmentResponse;
import com.roadseva.service.DrivingLicenceAppointmentService;

@RestController
@RequestMapping("/api/driving-licences/appointments")
public class DrivingLicenceAppointmentController {

    private final DrivingLicenceAppointmentService appointmentService;

    public DrivingLicenceAppointmentController(
            DrivingLicenceAppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    // Citizen requests a test appointment
    @PostMapping("/{applicationId}")
    public ResponseEntity<DrivingLicenceAppointmentResponse>
            requestAppointment(
                    @PathVariable Long applicationId,
                    @RequestBody DrivingLicenceAppointmentRequest request,
                    Authentication authentication) {

        return ResponseEntity.ok(
                appointmentService.requestAppointment(
                        applicationId,
                        request,
                        authentication.getName()));
    }

    // Citizen views their appointments
    @GetMapping("/my-appointments")
    public ResponseEntity<List<DrivingLicenceAppointmentResponse>>
            getMyAppointments(Authentication authentication) {

        return ResponseEntity.ok(
                appointmentService.getMyAppointments(
                        authentication.getName()));
    }
}
