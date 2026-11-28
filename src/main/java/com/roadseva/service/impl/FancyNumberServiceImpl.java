
package com.roadseva.service.impl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.roadseva.dto.FancyNumberBookingRequest;
import com.roadseva.dto.FancyNumberBookingResponse;
import com.roadseva.dto.FancyNumberBookingReviewRequest;
import com.roadseva.entity.FancyNumber;
import com.roadseva.entity.FancyNumberBooking;
import com.roadseva.entity.User;
import com.roadseva.entity.VehicleRegistration;
import com.roadseva.repository.FancyNumberBookingRepository;
import com.roadseva.repository.FancyNumberRepository;
import com.roadseva.repository.UserRepository;
import com.roadseva.repository.VehicleRegistrationRepository;
import com.roadseva.service.FancyNumberService;

@Service
public class FancyNumberServiceImpl implements FancyNumberService {

    private final FancyNumberRepository fancyNumberRepository;
    private final FancyNumberBookingRepository bookingRepository;
    private final VehicleRegistrationRepository vehicleRepository;
    private final UserRepository userRepository;

    public FancyNumberServiceImpl(
            FancyNumberRepository fancyNumberRepository,
            FancyNumberBookingRepository bookingRepository,
            VehicleRegistrationRepository vehicleRepository,
            UserRepository userRepository) {

        this.fancyNumberRepository = fancyNumberRepository;
        this.bookingRepository = bookingRepository;
        this.vehicleRepository = vehicleRepository;
        this.userRepository = userRepository;
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    private void checkAdmin(User user) {
        if (!"ADMIN".equalsIgnoreCase(user.getRole())) {
            throw new RuntimeException("Admin access required");
        }
    }

    @Override
    @Transactional
    public FancyNumber addFancyNumber(FancyNumber fancyNumber, String adminEmail) {

        User admin = getUser(adminEmail);
        checkAdmin(admin);

        if (fancyNumber.getRegistrationNumber() == null
                || fancyNumber.getRegistrationNumber().isBlank()) {
            throw new RuntimeException("Registration number is required");
        }

        if (fancyNumber.getNumberCategory() == null
                || fancyNumber.getNumberCategory().isBlank()) {
            throw new RuntimeException("Number category is required");
        }

        if (fancyNumber.getBookingFee() == null
                || fancyNumber.getBookingFee().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Booking fee must be greater than zero");
        }

        String registrationNumber = fancyNumber.getRegistrationNumber()
                .trim().toUpperCase(Locale.ROOT);

        if (fancyNumberRepository.existsByRegistrationNumber(registrationNumber)) {
            throw new RuntimeException("Fancy number already exists");
        }

        fancyNumber.setRegistrationNumber(registrationNumber);
        fancyNumber.setNumberCategory(
                fancyNumber.getNumberCategory().trim().toUpperCase(Locale.ROOT));
        fancyNumber.setStatus("AVAILABLE");

        return fancyNumberRepository.save(fancyNumber);
    }

    @Override
    public List<FancyNumber> getAvailableNumbers() {
        return fancyNumberRepository.findByStatusOrderByBookingFeeAsc("AVAILABLE");
    }

    @Override
    public List<FancyNumber> getAllNumbers() {
        return fancyNumberRepository.findAll();
    }

    @Override
    @Transactional
    public FancyNumberBookingResponse bookFancyNumber(
            FancyNumberBookingRequest request, String citizenEmail) {

        User citizen = getUser(citizenEmail);

        FancyNumber fancyNumber = fancyNumberRepository
                .findById(request.getFancyNumberId())
                .orElseThrow(() -> new RuntimeException("Fancy number not found"));

        if (!"AVAILABLE".equals(fancyNumber.getStatus())) {
            throw new RuntimeException("Fancy number is not available");
        }

        VehicleRegistration vehicle = vehicleRepository
                .findById(request.getVehicleId())
                .orElseThrow(() -> new RuntimeException("Vehicle not found"));

        if (!vehicle.getCitizen().getUserId().equals(citizen.getUserId())) {
            throw new RuntimeException("You cannot book a number for another citizen's vehicle");
        }

        if (bookingRepository.existsByVehicleVehicleIdAndBookingStatus(
                vehicle.getVehicleId(), "PENDING")
                || bookingRepository.existsByVehicleVehicleIdAndBookingStatus(
                vehicle.getVehicleId(), "APPROVED")) {
            throw new RuntimeException("This vehicle already has an active fancy number booking");
        }

        fancyNumber.setStatus("RESERVED");
        fancyNumberRepository.save(fancyNumber);

        FancyNumberBooking booking = new FancyNumberBooking();
        booking.setFancyNumber(fancyNumber);
        booking.setVehicle(vehicle);
        booking.setCitizen(citizen);
        booking.setBookingStatus("PENDING");

        FancyNumberBooking savedBooking = bookingRepository.save(booking);

        return mapBooking(savedBooking);
    }

    @Override
    public List<FancyNumberBookingResponse> getMyBookings(String citizenEmail) {

        User citizen = getUser(citizenEmail);

        return bookingRepository
                .findByCitizenUserIdOrderByRequestedAtDesc(citizen.getUserId())
                .stream()
                .map(this::mapBooking)
                .collect(Collectors.toList());
    }

    @Override
    public List<FancyNumberBookingResponse> getAllBookings() {

        return bookingRepository.findAllByOrderByRequestedAtDesc()
                .stream()
                .map(this::mapBooking)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public FancyNumberBookingResponse reviewBooking(
            Long bookingId,
            FancyNumberBookingReviewRequest request,
            String adminEmail) {

        User admin = getUser(adminEmail);
        checkAdmin(admin);

        FancyNumberBooking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        if (!"PENDING".equals(booking.getBookingStatus())) {
            throw new RuntimeException("Only pending bookings can be reviewed");
        }

        if (request.getBookingStatus() == null
                || request.getBookingStatus().isBlank()) {
            throw new RuntimeException("Booking status is required");
        }

        String newStatus = request.getBookingStatus()
                .trim().toUpperCase(Locale.ROOT);

        if (!newStatus.equals("APPROVED") && !newStatus.equals("REJECTED")) {
            throw new RuntimeException("Status must be APPROVED or REJECTED");
        }

        if (request.getRemarks() == null || request.getRemarks().isBlank()) {
            throw new RuntimeException("Review remarks are required");
        }

        FancyNumber fancyNumber = booking.getFancyNumber();

        if (!"RESERVED".equals(fancyNumber.getStatus())) {
            throw new RuntimeException("The reserved number is no longer available");
        }

        booking.setBookingStatus(newStatus);
        booking.setRemarks(request.getRemarks().trim());
        booking.setReviewedBy(adminEmail);
        booking.setReviewedAt(LocalDateTime.now());

        if ("APPROVED".equals(newStatus)) {
            fancyNumber.setStatus("BOOKED");
        } else {
            fancyNumber.setStatus("AVAILABLE");
        }

        fancyNumberRepository.save(fancyNumber);
        FancyNumberBooking savedBooking = bookingRepository.save(booking);

        return mapBooking(savedBooking);
    }

    private FancyNumberBookingResponse mapBooking(FancyNumberBooking booking) {

        FancyNumberBookingResponse response = new FancyNumberBookingResponse();

        FancyNumber fancyNumber = booking.getFancyNumber();
        VehicleRegistration vehicle = booking.getVehicle();

        response.setBookingId(booking.getBookingId());
        response.setFancyNumberId(fancyNumber.getFancyNumberId());
        response.setRegistrationNumber(fancyNumber.getRegistrationNumber());
        response.setNumberCategory(fancyNumber.getNumberCategory());
        response.setBookingFee(fancyNumber.getBookingFee());
        response.setVehicleId(vehicle.getVehicleId());
        response.setVehicleOwner(vehicle.getOwnerName());
        response.setBookingStatus(booking.getBookingStatus());
        response.setRemarks(booking.getRemarks());
        response.setReviewedBy(booking.getReviewedBy());
        response.setRequestedAt(booking.getRequestedAt());
        response.setReviewedAt(booking.getReviewedAt());

        return response;
    }
}
