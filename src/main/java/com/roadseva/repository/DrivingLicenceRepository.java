
package com.roadseva.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.roadseva.entity.DrivingLicenceApplication;

public interface DrivingLicenceRepository
        extends JpaRepository<DrivingLicenceApplication, Long> {

    List<DrivingLicenceApplication> findByCitizenUserId(Long userId);

    long countByStatus(String status);
}
