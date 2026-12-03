package com.rishit.payment_service.PAYMENT_SERVICE.repository;

import com.rishit.payment_service.PAYMENT_SERVICE.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByOrderId(Long orderId);
}
