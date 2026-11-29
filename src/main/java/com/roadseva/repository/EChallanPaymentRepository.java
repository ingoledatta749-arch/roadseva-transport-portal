
package com.roadseva.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.roadseva.entity.EChallanPayment;

public interface EChallanPaymentRepository
        extends JpaRepository<EChallanPayment, Long> {

    List<EChallanPayment> findByCitizenUserIdOrderByPaymentDateDesc(
            Long userId);

    List<EChallanPayment> findByChallanChallanIdOrderByPaymentDateDesc(
            Long challanId);

    boolean existsByChallanChallanIdAndPaymentStatus(
            Long challanId, String paymentStatus);
}
