package com.rishit.inventory_service.INVENTORY_SERVICE.producer;

import com.rishit.common.event.OrderStatusEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OrderStatusProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void publishInventorySuccess(Long orderId) {

        OrderStatusEvent event =
                OrderStatusEvent.builder()
                        .orderId(orderId)
                        .step("INVENTORY")
                        .status("SUCCESS")
                        .build();

        kafkaTemplate.send(
                "order-status",
                event
        );
    }

    public void publishInventoryFailed(Long orderId) {

        OrderStatusEvent event =
                OrderStatusEvent.builder()
                        .orderId(orderId)
                        .step("INVENTORY")
                        .status("FAILED")
                        .build();

        kafkaTemplate.send(
                "order-status",
                event
        );
    }
}