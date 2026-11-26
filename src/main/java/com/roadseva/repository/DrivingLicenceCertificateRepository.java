
package com.roadseva.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.roadseva.entity.DrivingLicenceCertificate;

public interface DrivingLicenceCertificateRepository
        extends JpaRepository<DrivingLicenceCertificate, Long> {

    List<DrivingLicenceCertificate>
        findByApplicationCitizenUserIdOrderByIssuedAtDesc(Long userId);

    Optional<DrivingLicenceCertificate>
        findByApplicationApplicationId(Long applicationId);

    boolean existsByApplicationApplicationId(Long applicationId);
}
