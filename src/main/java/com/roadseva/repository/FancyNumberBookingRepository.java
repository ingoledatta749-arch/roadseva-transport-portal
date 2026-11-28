
package com.roadseva.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.roadseva.entity.FancyNumberBooking;

public interface FancyNumberBookingRepository
        extends JpaRepository<FancyNumberBooking, Long> {

    List<FancyNumberBooking> findByCitizenUserIdOrderByRequestedAtDesc(Long userId);

    List<FancyNumberBooking> findAllByOrderByRequestedAtDesc();

    boolean existsByFancyNumberFancyNumberIdAndBookingStatus(
            Long fancyNumberId, String bookingStatus);

    boolean existsByVehicleVehicleIdAndBookingStatus(
            Long vehicleId, String bookingStatus);
}
