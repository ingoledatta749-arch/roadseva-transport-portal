
package com.roadseva.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.roadseva.entity.DrivingLicencePayment;

public interface DrivingLicencePaymentRepository
        extends JpaRepository<DrivingLicencePayment, Long> {

    List<DrivingLicencePayment>
        findByApplicationCitizenUserIdOrderByCreatedAtDesc(Long userId);

    List<DrivingLicencePayment> findAllByOrderByCreatedAtDesc();

    boolean existsByApplicationApplicationIdAndPaymentStatus(
            Long applicationId, String paymentStatus);
}
