package com.rishit.payment_service.PAYMENT_SERVICE;

import com.rishit.common.event.OrderCreateEvent;
import com.rishit.payment_service.PAYMENT_SERVICE.consumer.OrderCreatedConsumer;
import com.rishit.payment_service.PAYMENT_SERVICE.repository.ProcessedEventRepository;
import com.rishit.payment_service.PAYMENT_SERVICE.service.PaymentService;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.*;

class OrderCreatedConsumerTests {

    @Test
    void duplicateEventAfterRestartDoesNotProcessPaymentAgain() {
        PaymentService paymentService = mock(PaymentService.class);
        ProcessedEventRepository processedEventRepository = mock(ProcessedEventRepository.class);
        OrderCreatedConsumer consumer = new OrderCreatedConsumer(
                paymentService,
                processedEventRepository
        );
        OrderCreateEvent event = OrderCreateEvent.builder()
                .eventId("event-42")
                .orderId(42L)
                .build();
        when(processedEventRepository.existsById("event-42")).thenReturn(true);

        consumer.consume(event);

        verifyNoInteractions(paymentService);
        verify(processedEventRepository, never()).save(any());
    }

    @Test
    void successfullyProcessedEventIsRecordedForRestartRecovery() {
        PaymentService paymentService = mock(PaymentService.class);
        ProcessedEventRepository processedEventRepository = mock(ProcessedEventRepository.class);
        OrderCreatedConsumer consumer = new OrderCreatedConsumer(
                paymentService,
                processedEventRepository
        );
        OrderCreateEvent event = OrderCreateEvent.builder()
                .eventId("event-43")
                .orderId(43L)
                .build();
        when(processedEventRepository.existsById("event-43")).thenReturn(false);

        consumer.consume(event);

        verify(paymentService).processPayment(event);
        verify(processedEventRepository).save(argThat(
                processedEvent -> "event-43".equals(processedEvent.getEventId())
        ));
    }
}
