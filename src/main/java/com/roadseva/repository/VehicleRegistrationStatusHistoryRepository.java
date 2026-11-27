
package com.roadseva.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.roadseva.entity.VehicleRegistrationStatusHistory;

public interface VehicleRegistrationStatusHistoryRepository
        extends JpaRepository<VehicleRegistrationStatusHistory, Long> {

    List<VehicleRegistrationStatusHistory>
    findByVehicleVehicleIdOrderByChangedAtAsc(Long vehicleId);
}
