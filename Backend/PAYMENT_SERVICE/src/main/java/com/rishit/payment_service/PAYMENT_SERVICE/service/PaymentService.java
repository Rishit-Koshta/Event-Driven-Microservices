package com.rishit.payment_service.PAYMENT_SERVICE.service;


import com.rishit.common.event.OrderCreateEvent;
import com.rishit.payment_service.PAYMENT_SERVICE.entity.Payment;
import com.rishit.payment_service.PAYMENT_SERVICE.entity.PaymentStatus;
import com.rishit.payment_service.PAYMENT_SERVICE.producer.OrderStatusProducer;
import com.rishit.payment_service.PAYMENT_SERVICE.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository repository;

    private final OrderStatusProducer orderStatusProducer;


    public void processPayment(
            OrderCreateEvent event) {

        Payment payment = repository.findByOrderId(event.getOrderId())
                .orElseGet(() -> {
                    boolean success = Math.random() > 0.3;
                    Payment created = Payment.builder()
                            .orderId(event.getOrderId())
                            .userId(event.getUserId())
                            .amount(event.getAmount())
                            .status(success ? PaymentStatus.SUCCESS : PaymentStatus.FAILED)
                            .build();
                    return repository.save(created);
                });

        if (payment.getStatus() == PaymentStatus.SUCCESS) {
            orderStatusProducer.publishPaymentSuccess(event.getOrderId());
        } else {
            orderStatusProducer.publishPaymentFailed(event.getOrderId());
        }
    }

    @Transactional
    public void refundPayment(Long orderId) {
        Payment payment = repository.findByOrderId(orderId).orElse(null);
        boolean refunded = false;

        if (payment != null && payment.getStatus() == PaymentStatus.REFUNDED) {
            refunded = true;
        } else if (payment != null && payment.getStatus() == PaymentStatus.SUCCESS) {
            payment.setStatus(PaymentStatus.REFUNDED);
            repository.save(payment);
            refunded = true;
        }

        orderStatusProducer.publishRefundResult(orderId, refunded);
    }
}