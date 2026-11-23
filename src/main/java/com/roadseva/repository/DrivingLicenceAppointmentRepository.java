
package com.roadseva.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.roadseva.entity.DrivingLicenceAppointment;

public interface DrivingLicenceAppointmentRepository
        extends JpaRepository<DrivingLicenceAppointment, Long> {

    List<DrivingLicenceAppointment>
        findByApplicationCitizenUserIdOrderByRequestedAtDesc(
                Long userId);

    List<DrivingLicenceAppointment>
        findAllByOrderByRequestedAtDesc();
}
