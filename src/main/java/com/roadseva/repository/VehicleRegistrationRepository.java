
package com.roadseva.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.roadseva.entity.VehicleRegistration;

public interface VehicleRegistrationRepository
        extends JpaRepository<VehicleRegistration, Long> {

    List<VehicleRegistration>
        findByCitizenUserIdOrderByCreatedAtDesc(Long userId);

    Optional<VehicleRegistration>
        findByRegistrationNumber(String registrationNumber);

    boolean existsByRegistrationNumber(String registrationNumber);

    boolean existsByChassisNumber(String chassisNumber);

    List<VehicleRegistration>
        findAllByOrderByCreatedAtDesc();
}
