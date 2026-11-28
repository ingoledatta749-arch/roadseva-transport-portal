
package com.roadseva.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.roadseva.dto.FancyNumberBookingReviewRequest;
import com.roadseva.dto.FancyNumberBookingResponse;
import com.roadseva.entity.FancyNumber;
import com.roadseva.service.FancyNumberService;

@RestController
@RequestMapping("/api/admin/fancy-numbers")
public class AdminFancyNumberController {

    private final FancyNumberService fancyNumberService;

    public AdminFancyNumberController(FancyNumberService fancyNumberService) {
        this.fancyNumberService = fancyNumberService;
    }

    // Add a fancy number
    @PostMapping
    public ResponseEntity<FancyNumber> addFancyNumber(
            @RequestBody FancyNumber fancyNumber,
            Authentication authentication) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(fancyNumberService.addFancyNumber(
                        fancyNumber, authentication.getName()));
    }

    // View all fancy numbers
    @GetMapping
    public ResponseEntity<List<FancyNumber>> getAllNumbers() {
        return ResponseEntity.ok(fancyNumberService.getAllNumbers());
    }

    // View all booking requests
    @GetMapping("/bookings")
    public ResponseEntity<List<FancyNumberBookingResponse>> getAllBookings() {
        return ResponseEntity.ok(fancyNumberService.getAllBookings());
    }

    // Approve or reject a booking
    @PutMapping("/bookings/{bookingId}/review")
    public ResponseEntity<FancyNumberBookingResponse> reviewBooking(
            @PathVariable Long bookingId,
            @RequestBody FancyNumberBookingReviewRequest request,
            Authentication authentication) {

        return ResponseEntity.ok(
                fancyNumberService.reviewBooking(
                        bookingId, request, authentication.getName()));
    }
}
