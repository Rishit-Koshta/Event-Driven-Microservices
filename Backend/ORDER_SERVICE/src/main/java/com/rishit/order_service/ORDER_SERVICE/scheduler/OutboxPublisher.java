package com.rishit.order_service.ORDER_SERVICE.scheduler;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rishit.common.event.OrderCreateEvent;
import com.rishit.common.event.PaymentCompletedEvent;
import com.rishit.common.event.SagaCommand;
import com.rishit.order_service.ORDER_SERVICE.entity.OrderEvent;
import com.rishit.order_service.ORDER_SERVICE.entity.OutboxEvent;
import com.rishit.order_service.ORDER_SERVICE.entity.OutboxStatus;
import com.rishit.order_service.ORDER_SERVICE.repository.OrderEventRepository;
import com.rishit.order_service.ORDER_SERVICE.repository.OutboxRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class OutboxPublisher {

    private final OutboxRepository repository;

    private final KafkaTemplate<String, Object> kafkaTemplate;

    private final OrderEventRepository orderEventRepository;

    private final ObjectMapper objectMapper;


    @Scheduled(fixedRate = 5000)
    public void publish() {

        List<OutboxEvent> events =
                repository.findByStatus(
                        OutboxStatus.PENDING
                );


        for (OutboxEvent outbox : events) {

            try {

                Object event = switch (outbox.getEventType()) {
                    case "OrderCreated", "order-created", "inventory-reserve" ->
                            objectMapper.readValue(outbox.getPayload(), OrderCreateEvent.class);
                    case "payment-refund" ->
                            objectMapper.readValue(outbox.getPayload(), SagaCommand.class);
                    case "order-confirmed" ->
                            objectMapper.readValue(outbox.getPayload(), PaymentCompletedEvent.class);
                    default -> throw new IllegalArgumentException(
                            "Unsupported outbox topic: " + outbox.getEventType()
                    );
                };


                // Wait until Kafka confirms the message
                kafkaTemplate
                        .send(
                                "OrderCreated".equals(outbox.getEventType())
                                        ? "order-created" : outbox.getEventType(),
                                outbox.getAggregateId().toString(),
                                event
                        )
                        .get();


                // Kafka publish succeeded
                outbox.setStatus(
                        OutboxStatus.SENT
                );

                repository.save(outbox);


                // Record OUTBOX success
                orderEventRepository.save(
                        OrderEvent.builder()
                                .orderId(outbox.getAggregateId())
                                .step("OUTBOX")
                                .status("SUCCESS")
                                .timestamp(LocalDateTime.now())
                                .build()
                );


            } catch (Exception e) {

                System.out.println(
                        "Outbox publishing failed: "
                                + e.getMessage()
                );
            }
        }
    }
}