package com.rishit.payment_service.PAYMENT_SERVICE.producer;

import com.rishit.common.event.OrderStatusEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OrderStatusProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void publishPaymentSuccess(Long orderId) {

        OrderStatusEvent event =
                OrderStatusEvent.builder()
                        .orderId(orderId)
                        .step("PAYMENT")
                        .status("SUCCESS")
                        .build();

        kafkaTemplate.send(
                "order-status",
                event
        );
    }

    public void publishPaymentFailed(Long orderId) {

        OrderStatusEvent event =
                OrderStatusEvent.builder()
                        .orderId(orderId)
                        .step("PAYMENT")
                        .status("FAILED")
                        .build();

        kafkaTemplate.send(
                "order-status",
                event
        );
    }
}
