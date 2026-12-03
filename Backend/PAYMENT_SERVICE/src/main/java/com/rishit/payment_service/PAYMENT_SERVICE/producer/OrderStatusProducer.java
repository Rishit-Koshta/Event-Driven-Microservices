package com.rishit.payment_service.PAYMENT_SERVICE.producer;

import com.rishit.common.event.OrderStatusEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.ExecutionException;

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

        publish(orderId, event);
    }

    public void publishPaymentFailed(Long orderId) {

        OrderStatusEvent event =
                OrderStatusEvent.builder()
                        .orderId(orderId)
                        .step("PAYMENT")
                        .status("FAILED")
                        .build();

        publish(orderId, event);
    }

    public void publishRefundResult(Long orderId, boolean success) {
        OrderStatusEvent event = OrderStatusEvent.builder()
                .orderId(orderId)
                .step("REFUND")
                .status(success ? "SUCCESS" : "FAILED")
                .build();

        publish(orderId, event);
    }

    private void publish(Long orderId, OrderStatusEvent event) {
        try {
            kafkaTemplate.send("order-status", orderId.toString(), event).get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while publishing order status", e);
        } catch (ExecutionException e) {
            throw new IllegalStateException("Failed to publish order status", e);
        }
    }
}
