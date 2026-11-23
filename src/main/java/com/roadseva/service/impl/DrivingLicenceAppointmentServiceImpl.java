
package com.roadseva.service.impl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.roadseva.dto.DrivingLicenceAppointmentRequest;
import com.roadseva.dto.DrivingLicenceAppointmentResponse;
import com.roadseva.dto.DrivingLicenceAppointmentReviewRequest;
import com.roadseva.entity.DrivingLicenceApplication;
import com.roadseva.entity.DrivingLicenceAppointment;
import com.roadseva.entity.User;
import com.roadseva.repository.DrivingLicenceAppointmentRepository;
import com.roadseva.repository.DrivingLicenceRepository;
import com.roadseva.repository.UserRepository;
import com.roadseva.service.DrivingLicenceAppointmentService;

@Service
@Transactional
public class DrivingLicenceAppointmentServiceImpl
        implements DrivingLicenceAppointmentService {

    private static final Set<String> APPOINTMENT_TYPES =
            Set.of("LEARNER_TEST", "DRIVING_TEST");

    private static final Set<String> REVIEW_STATUSES =
            Set.of("CONFIRMED", "REJECTED", "RESCHEDULED",
                    "COMPLETED", "CANCELLED");

    private final DrivingLicenceAppointmentRepository appointmentRepository;
    private final DrivingLicenceRepository applicationRepository;
    private final UserRepository userRepository;

    public DrivingLicenceAppointmentServiceImpl(
            DrivingLicenceAppointmentRepository appointmentRepository,
            DrivingLicenceRepository applicationRepository,
            UserRepository userRepository) {

        this.appointmentRepository = appointmentRepository;
        this.applicationRepository = applicationRepository;
        this.userRepository = userRepository;
    }

    @Override
    public DrivingLicenceAppointmentResponse requestAppointment(
            Long applicationId,
            DrivingLicenceAppointmentRequest request,
            String citizenEmail) {

        User citizen = userRepository.findByEmail(citizenEmail)
                .orElseThrow(() ->
                        new RuntimeException("Citizen not found"));

        DrivingLicenceApplication application =
                applicationRepository.findById(applicationId)
                        .orElseThrow(() ->
                                new RuntimeException("Application not found"));

        if (!application.getCitizen().getUserId()
                .equals(citizen.getUserId())) {
            throw new RuntimeException("Access denied");
        }

        if (request.getAppointmentType() == null ||
                !APPOINTMENT_TYPES.contains(
                        request.getAppointmentType().toUpperCase())) {
            throw new RuntimeException("Invalid appointment type");
        }

        if (request.getAppointmentDate() == null ||
                !request.getAppointmentDate().isAfter(LocalDate.now())) {
            throw new RuntimeException(
                    "Appointment date must be in the future");
        }

        if (request.getAppointmentTime() == null) {
            throw new RuntimeException("Appointment time is required");
        }

        if (request.getRtoOffice() == null ||
                request.getRtoOffice().isBlank()) {
            throw new RuntimeException("RTO office is required");
        }

        DrivingLicenceAppointment appointment =
                new DrivingLicenceAppointment();

        appointment.setApplication(application);
        appointment.setAppointmentType(
                request.getAppointmentType().toUpperCase());
        appointment.setAppointmentDate(request.getAppointmentDate());
        appointment.setAppointmentTime(request.getAppointmentTime());
        appointment.setRtoOffice(request.getRtoOffice().trim());
        appointment.setStatus("REQUESTED");
        appointment.setRemarks("Appointment request submitted");

        return mapToResponse(
                appointmentRepository.save(appointment));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DrivingLicenceAppointmentResponse> getMyAppointments(
            String citizenEmail) {

        User citizen = userRepository.findByEmail(citizenEmail)
                .orElseThrow(() ->
                        new RuntimeException("Citizen not found"));

        return appointmentRepository
                .findByApplicationCitizenUserIdOrderByRequestedAtDesc(
                        citizen.getUserId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<DrivingLicenceAppointmentResponse> getAllAppointments() {

        return appointmentRepository
                .findAllByOrderByRequestedAtDesc()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public DrivingLicenceAppointmentResponse reviewAppointment(
            Long appointmentId,
            DrivingLicenceAppointmentReviewRequest request,
            String adminEmail) {

        if (request.getStatus() == null) {
            throw new RuntimeException("Appointment status is required");
        }

        String status = request.getStatus().toUpperCase();

        if (!REVIEW_STATUSES.contains(status)) {
            throw new RuntimeException("Invalid appointment status");
        }

        DrivingLicenceAppointment appointment =
                appointmentRepository.findById(appointmentId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Appointment not found"));

        if ("RESCHEDULED".equals(status)) {
            if (request.getAppointmentDate() == null ||
                    !request.getAppointmentDate()
                            .isAfter(LocalDate.now())) {
                throw new RuntimeException(
                        "A future date is required for rescheduling");
            }

            if (request.getAppointmentTime() == null) {
                throw new RuntimeException(
                        "A new appointment time is required");
            }

            appointment.setAppointmentDate(
                    request.getAppointmentDate());
            appointment.setAppointmentTime(
                    request.getAppointmentTime());
        }

        if (request.getRemarks() == null ||
                request.getRemarks().isBlank()) {
            throw new RuntimeException("Review remarks are required");
        }

        appointment.setStatus(status);
        appointment.setRemarks(request.getRemarks().trim());
        appointment.setReviewedBy(adminEmail);
        appointment.setReviewedAt(LocalDateTime.now());

        return mapToResponse(
                appointmentRepository.save(appointment));
    }

    private DrivingLicenceAppointmentResponse mapToResponse(
            DrivingLicenceAppointment appointment) {

        DrivingLicenceAppointmentResponse response =
                new DrivingLicenceAppointmentResponse();

        response.setAppointmentId(appointment.getAppointmentId());
        response.setApplicationId(
                appointment.getApplication().getApplicationId());
        response.setAppointmentType(appointment.getAppointmentType());
        response.setAppointmentDate(appointment.getAppointmentDate());
        response.setAppointmentTime(appointment.getAppointmentTime());
        response.setRtoOffice(appointment.getRtoOffice());
        response.setStatus(appointment.getStatus());
        response.setRemarks(appointment.getRemarks());
        response.setRequestedAt(appointment.getRequestedAt());
        response.setReviewedBy(appointment.getReviewedBy());
        response.setReviewedAt(appointment.getReviewedAt());

        return response;
    }
}
