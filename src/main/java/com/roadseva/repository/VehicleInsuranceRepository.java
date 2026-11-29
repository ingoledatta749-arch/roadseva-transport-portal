
package com.roadseva.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;


import com.roadseva.entity.VehicleInsurance;


public interface VehicleInsuranceRepository
        extends JpaRepository<VehicleInsurance, Long> {

    // Citizen: View own insurance records
    List<VehicleInsurance> findByVehicleCitizenUserIdOrderByCreatedAtDesc(
            Long userId);

    // Admin: View all insurance records
    List<VehicleInsurance> findAllByOrderByCreatedAtDesc();

    // Find insurance using policy number
    Optional<VehicleInsurance> findByPolicyNumber(String policyNumber);

    // Check duplicate policy number
    boolean existsByPolicyNumber(String policyNumber);

    // Check insurance ownership
    boolean existsByInsuranceIdAndVehicleCitizenUserId(
            Long insuranceId,
            Long userId);
}
