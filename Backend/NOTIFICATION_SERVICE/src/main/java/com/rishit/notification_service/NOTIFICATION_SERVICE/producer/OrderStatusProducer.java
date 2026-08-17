package com.rishit.notification_service.NOTIFICATION_SERVICE.producer;

import com.rishit.common.event.OrderStatusEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OrderStatusProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void publishNotificationSuccess(Long orderId) {

        OrderStatusEvent event =
                OrderStatusEvent.builder()
                        .orderId(orderId)
                        .step("NOTIFICATION")
                        .status("SUCCESS")
                        .build();

        kafkaTemplate.send(
                "order-status",
                event
        );
    }

    public void publishNotificationFailed(Long orderId) {

        OrderStatusEvent event =
                OrderStatusEvent.builder()
                        .orderId(orderId)
                        .step("NOTIFICATION")
                        .status("FAILED")
                        .build();

        kafkaTemplate.send(
                "order-status",
                event
        );
    }
}