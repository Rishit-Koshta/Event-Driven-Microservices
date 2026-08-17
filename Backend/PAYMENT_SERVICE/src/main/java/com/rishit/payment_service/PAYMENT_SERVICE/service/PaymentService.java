package com.rishit.payment_service.PAYMENT_SERVICE.service;


import com.rishit.common.event.OrderCreateEvent;
import com.rishit.common.event.PaymentCompletedEvent;
import com.rishit.common.event.PaymentFailedEvent;
import com.rishit.payment_service.PAYMENT_SERVICE.entity.Payment;
import com.rishit.payment_service.PAYMENT_SERVICE.entity.PaymentStatus;
import com.rishit.payment_service.PAYMENT_SERVICE.producer.OrderStatusProducer;
import com.rishit.payment_service.PAYMENT_SERVICE.producer.PaymentEventProducer;
import com.rishit.payment_service.PAYMENT_SERVICE.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository repository;

    private final PaymentEventProducer producer;

    private final OrderStatusProducer orderStatusProducer;


    public void processPayment(
            OrderCreateEvent event) {

        boolean success = Math.random() > 0.3;


        if (success) {

            Payment payment =
                    Payment.builder()
                            .orderId(event.getOrderId())
                            .userId(event.getUserId())
                            .amount(event.getAmount())
                            .status(PaymentStatus.SUCCESS)
                            .build();

            repository.save(payment);


            // Business event
            producer.publishPaymentCompleted(
                    PaymentCompletedEvent.builder()
                            .orderId(event.getOrderId())
                            .userId(event.getUserId())
                            .amount(event.getAmount())
                            .productId(event.getProductId())
                            .build()
            );


            // Order tracking event
            orderStatusProducer.publishPaymentSuccess(
                    event.getOrderId()
            );


            System.out.println(
                    "Payment completed for order "
                            + event.getOrderId()
            );


        } else {

            Payment payment =
                    Payment.builder()
                            .orderId(event.getOrderId())
                            .userId(event.getUserId())
                            .amount(event.getAmount())
                            .status(PaymentStatus.FAILED)
                            .build();

            repository.save(payment);


            // Business event
            producer.publishPaymentFailed(
                    PaymentFailedEvent.builder()
                            .orderId(event.getOrderId())
                            .userId(event.getUserId())
                            .reason("Payment declined")
                            .build()
            );


            // Order tracking event
            orderStatusProducer.publishPaymentFailed(
                    event.getOrderId()
            );


            System.out.println(
                    "Payment failed for order "
                            + event.getOrderId()
            );
        }
    }
}