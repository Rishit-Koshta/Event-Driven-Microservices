package com.rishit.order_service.ORDER_SERVICE;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rishit.common.event.OrderStatusEvent;
import com.rishit.order_service.ORDER_SERVICE.entity.Order;
import com.rishit.order_service.ORDER_SERVICE.entity.OrderStatus;
import com.rishit.order_service.ORDER_SERVICE.entity.OutboxEvent;
import com.rishit.order_service.ORDER_SERVICE.repository.OrderEventRepository;
import com.rishit.order_service.ORDER_SERVICE.repository.OrderRepository;
import com.rishit.order_service.ORDER_SERVICE.repository.OutboxRepository;
import com.rishit.order_service.ORDER_SERVICE.service.OrderService;
import com.rishit.order_service.ORDER_SERVICE.service.UserClientService;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class OrderSagaCoordinatorTests {

    @Test
    void inventoryFailureStartsRefundCompensation() {
        OrderRepository orderRepository = mock(OrderRepository.class);
        OutboxRepository outboxRepository = mock(OutboxRepository.class);
        Order order = Order.builder()
                .id(42L)
                .userId(7L)
                .productId(99L)
                .amount(25.0)
                .status(OrderStatus.INVENTORY_PENDING)
                .build();
        when(orderRepository.findById(42L)).thenReturn(Optional.of(order));

        OrderService service = new OrderService(
                orderRepository,
                mock(UserClientService.class),
                outboxRepository,
                mock(OrderEventRepository.class),
                new ObjectMapper()
        );

        service.handleSagaEvent(OrderStatusEvent.builder()
                .orderId(42L)
                .step("INVENTORY")
                .status("FAILED")
                .build());

        assertEquals(OrderStatus.REFUND_PENDING, order.getStatus());
        verify(outboxRepository).save(argThat(outbox ->
                "payment-refund".equals(outbox.getEventType())
                        && outbox.getPayload().contains("\"orderId\":42")
        ));
        verify(outboxRepository, never()).save(argThat(outbox ->
                "order-confirmed".equals(outbox.getEventType())
        ));
    }

    @Test
    void duplicatePaymentResultDoesNotScheduleAnotherInventoryReservation() {
        OrderRepository orderRepository = mock(OrderRepository.class);
        OutboxRepository outboxRepository = mock(OutboxRepository.class);
        Order order = Order.builder()
                .id(42L)
                .status(OrderStatus.INVENTORY_PENDING)
                .build();
        when(orderRepository.findById(42L)).thenReturn(Optional.of(order));

        OrderService service = new OrderService(
                orderRepository,
                mock(UserClientService.class),
                outboxRepository,
                mock(OrderEventRepository.class),
                new ObjectMapper()
        );

        service.handleSagaEvent(OrderStatusEvent.builder()
                .orderId(42L)
                .step("PAYMENT")
                .status("SUCCESS")
                .build());

        verify(outboxRepository, never()).save(any(OutboxEvent.class));
    }

    @Test
    void successfulRefundCancelsTheOrder() {
        OrderRepository orderRepository = mock(OrderRepository.class);
        Order order = Order.builder()
                .id(42L)
                .status(OrderStatus.REFUND_PENDING)
                .build();
        when(orderRepository.findById(42L)).thenReturn(Optional.of(order));

        OrderService service = new OrderService(
                orderRepository,
                mock(UserClientService.class),
                mock(OutboxRepository.class),
                mock(OrderEventRepository.class),
                new ObjectMapper()
        );

        service.handleSagaEvent(OrderStatusEvent.builder()
                .orderId(42L)
                .step("REFUND")
                .status("SUCCESS")
                .build());

        assertEquals(OrderStatus.CANCELLED, order.getStatus());
    }
}
