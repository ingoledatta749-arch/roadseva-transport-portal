
package com.roadseva.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.roadseva.dto.DrivingLicenceAppointmentResponse;
import com.roadseva.dto.DrivingLicenceAppointmentReviewRequest;
import com.roadseva.service.DrivingLicenceAppointmentService;

@RestController
@RequestMapping("/api/admin/driving-licence-appointments")
public class AdminDrivingLicenceAppointmentController {

    private final DrivingLicenceAppointmentService appointmentService;

    public AdminDrivingLicenceAppointmentController(
            DrivingLicenceAppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    // Admin views all appointment requests
    @GetMapping
    public ResponseEntity<List<DrivingLicenceAppointmentResponse>>
            getAllAppointments() {

        return ResponseEntity.ok(
                appointmentService.getAllAppointments());
    }

    // Admin confirms, rejects, completes or reschedules
    @PutMapping("/{appointmentId}/review")
    public ResponseEntity<DrivingLicenceAppointmentResponse>
            reviewAppointment(
                    @PathVariable Long appointmentId,
                    @RequestBody DrivingLicenceAppointmentReviewRequest request,
                    Authentication authentication) {

        return ResponseEntity.ok(
                appointmentService.reviewAppointment(
                        appointmentId,
                        request,
                        authentication.getName()));
    }
}
