
package com.roadseva.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.roadseva.entity.FancyNumber;

public interface FancyNumberRepository
        extends JpaRepository<FancyNumber, Long> {

    List<FancyNumber> findByStatusOrderByBookingFeeAsc(String status);

    Optional<FancyNumber> findByRegistrationNumber(String registrationNumber);

    boolean existsByRegistrationNumber(String registrationNumber);
}
