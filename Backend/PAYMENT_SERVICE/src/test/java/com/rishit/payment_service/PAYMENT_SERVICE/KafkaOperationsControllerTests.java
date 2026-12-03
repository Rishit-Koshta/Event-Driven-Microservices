package com.rishit.payment_service.PAYMENT_SERVICE;

import com.rishit.common.event.OrderCreateEvent;
import com.rishit.payment_service.PAYMENT_SERVICE.controller.KafkaOperationsController;
import com.rishit.payment_service.PAYMENT_SERVICE.service.KafkaConsumerLagService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class KafkaOperationsControllerTests {

    @Test
    void replayPublishesTheOriginalEventToTheSourceTopic() {
        KafkaTemplate<String, Object> kafkaTemplate = mock(KafkaTemplate.class);
        KafkaOperationsController controller = new KafkaOperationsController(
                kafkaTemplate,
                mock(KafkaConsumerLagService.class)
        );
        OrderCreateEvent event = OrderCreateEvent.builder()
                .eventId("event-42")
                .orderId(42L)
                .build();
        when(kafkaTemplate.send(eq("order-created"), eq("42"), same(event)))
                .thenReturn(CompletableFuture.completedFuture(null));

        var response = controller.replayOrderCreated(event);

        assertEquals(HttpStatus.ACCEPTED, response.getStatusCode());
        assertEquals("event-42", response.getBody().eventId());
        verify(kafkaTemplate).send("order-created", "42", event);
    }

    @Test
    void replayRejectsEventsWithoutAnIdempotencyKey() {
        KafkaOperationsController controller = new KafkaOperationsController(
                mock(KafkaTemplate.class),
                mock(KafkaConsumerLagService.class)
        );
        OrderCreateEvent event = OrderCreateEvent.builder().orderId(42L).build();

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> controller.replayOrderCreated(event)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
    }
}
