
package com.roadseva.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.roadseva.dto.FancyNumberBookingRequest;
import com.roadseva.dto.FancyNumberBookingResponse;
import com.roadseva.entity.FancyNumber;
import com.roadseva.service.FancyNumberService;

@RestController
@RequestMapping("/api/fancy-numbers")
public class FancyNumberController {

    private final FancyNumberService fancyNumberService;

    public FancyNumberController(FancyNumberService fancyNumberService) {
        this.fancyNumberService = fancyNumberService;
    }

    // View available fancy numbers
    @GetMapping("/available")
    public ResponseEntity<List<FancyNumber>> getAvailableNumbers() {
        return ResponseEntity.ok(fancyNumberService.getAvailableNumbers());
    }

    // Book a fancy number
    @PostMapping("/book")
    public ResponseEntity<FancyNumberBookingResponse> bookFancyNumber(
            @RequestBody FancyNumberBookingRequest request,
            Authentication authentication) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(fancyNumberService.bookFancyNumber(
                        request, authentication.getName()));
    }

    // View citizen's bookings
    @GetMapping("/my-bookings")
    public ResponseEntity<List<FancyNumberBookingResponse>> getMyBookings(
            Authentication authentication) {

        return ResponseEntity.ok(
                fancyNumberService.getMyBookings(authentication.getName()));
    }
}
