
package com.roadseva.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.roadseva.entity.DrivingLicenceStatusHistory;

public interface DrivingLicenceStatusHistoryRepository
        extends JpaRepository<DrivingLicenceStatusHistory, Long> {

    List<DrivingLicenceStatusHistory>
        findByApplicationApplicationIdOrderByChangedAtAsc(
            Long applicationId
        );
}
