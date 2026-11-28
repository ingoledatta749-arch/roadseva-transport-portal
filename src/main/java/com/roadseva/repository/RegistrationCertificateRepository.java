
package com.roadseva.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.roadseva.entity.RegistrationCertificate;

public interface RegistrationCertificateRepository
        extends JpaRepository<RegistrationCertificate, Long> {

    List<RegistrationCertificate>
    findByVehicleCitizenUserIdOrderByIssuedAtDesc(Long userId);

    Optional<RegistrationCertificate> findByVehicleVehicleId(Long vehicleId);

    boolean existsByVehicleVehicleId(Long vehicleId);

    List<RegistrationCertificate> findAllByOrderByIssuedAtDesc();
}
