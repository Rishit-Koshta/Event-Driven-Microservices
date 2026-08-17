package com.rishit.notification_service.NOTIFICATION_SERVICE.consumer;

import com.rishit.common.event.PaymentCompletedEvent;
import com.rishit.notification_service.NOTIFICATION_SERVICE.producer.OrderStatusProducer;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PaymentCompletedConsumer {

    private final OrderStatusProducer orderStatusProducer;

    @KafkaListener(
            topics = "payment-completed",
            groupId = "notification-group"
    )
    public void consume(PaymentCompletedEvent event) {

        System.out.println("--------------------------------");

        try {

            // Your current notification logic
            System.out.println("EMAIL SENT");

            System.out.println(
                    "Payment successful for order "
                            + event.getOrderId()
            );

            // Notification succeeded
            orderStatusProducer.publishNotificationSuccess(
                    event.getOrderId()
            );

            System.out.println("--------------------------------");

        } catch (Exception e) {

            // Notification failed
            orderStatusProducer.publishNotificationFailed(
                    event.getOrderId()
            );

            System.out.println(
                    "EMAIL FAILED for order "
                            + event.getOrderId()
            );

            throw e;
        }
    }
}