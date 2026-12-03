package com.rishit.payment_service.PAYMENT_SERVICE.controller;

import com.rishit.common.event.OrderCreateEvent;
import com.rishit.payment_service.PAYMENT_SERVICE.service.KafkaConsumerLagService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@RestController
@RequestMapping("/internal/kafka")
@RequiredArgsConstructor
public class KafkaOperationsController {

    private static final String ORDER_CREATED_TOPIC = "order-created";
    private static final long REPLAY_SEND_TIMEOUT_SECONDS = 10;

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final KafkaConsumerLagService consumerLagService;

    @GetMapping("/consumer-lag")
    public KafkaConsumerLagService.ConsumerLagSnapshot consumerLag() {
        return consumerLagService.getLag();
    }

    @PostMapping("/order-created/replay")
    public ResponseEntity<ReplayResponse> replayOrderCreated(
            @RequestBody OrderCreateEvent event
    ) {
        if (event == null || event.getEventId() == null || event.getEventId().isBlank()
                || event.getOrderId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "eventId and orderId are required to replay an OrderCreated event"
            );
        }

        try {
            kafkaTemplate.send(
                    ORDER_CREATED_TOPIC,
                    event.getOrderId().toString(),
                    event
            ).get(REPLAY_SEND_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Interrupted while publishing the replay",
                    exception
            );
        } catch (ExecutionException | TimeoutException exception) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Could not publish the replay to Kafka",
                    exception
            );
        }

        return ResponseEntity.accepted()
                .body(new ReplayResponse(event.getEventId(), ORDER_CREATED_TOPIC));
    }

    public record ReplayResponse(String eventId, String publishedTopic) {
    }
}
