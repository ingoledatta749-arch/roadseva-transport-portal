
package com.roadseva.service;

import java.util.List;

import com.roadseva.dto.FancyNumberBookingRequest;
import com.roadseva.dto.FancyNumberBookingResponse;
import com.roadseva.dto.FancyNumberBookingReviewRequest;
import com.roadseva.entity.FancyNumber;

public interface FancyNumberService {

    FancyNumber addFancyNumber(FancyNumber fancyNumber, String adminEmail);

    List<FancyNumber> getAvailableNumbers();

    List<FancyNumber> getAllNumbers();

    FancyNumberBookingResponse bookFancyNumber(
            FancyNumberBookingRequest request, String citizenEmail);

    List<FancyNumberBookingResponse> getMyBookings(String citizenEmail);

    List<FancyNumberBookingResponse> getAllBookings();

    FancyNumberBookingResponse reviewBooking(
            Long bookingId,
            FancyNumberBookingReviewRequest request,
            String adminEmail);
}
