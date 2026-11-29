
package com.roadseva.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.roadseva.entity.EChallan;

public interface EChallanRepository
        extends JpaRepository<EChallan, Long> {

    List<EChallan> findByVehicleCitizenUserIdOrderByIssuedAtDesc(
            Long userId);

    List<EChallan> findAllByOrderByIssuedAtDesc();

    Optional<EChallan> findByChallanNumber(String challanNumber);

    boolean existsByChallanNumber(String challanNumber);

    List<EChallan> findByVehicleVehicleIdOrderByIssuedAtDesc(
            Long vehicleId);
}
