package com.rishit.order_service.ORDER_SERVICE.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rishit.common.event.OrderCreateEvent;
import com.rishit.common.event.OrderStatusEvent;
import com.rishit.common.event.PaymentCompletedEvent;
import com.rishit.common.event.SagaCommand;
import com.rishit.order_service.ORDER_SERVICE.dto.OrderEventResponse;
import com.rishit.order_service.ORDER_SERVICE.dto.OrderRequest;
import com.rishit.order_service.ORDER_SERVICE.dto.OrderResponse;
import com.rishit.order_service.ORDER_SERVICE.dto.UserResponse;
import com.rishit.order_service.ORDER_SERVICE.entity.*;
import com.rishit.order_service.ORDER_SERVICE.repository.OrderEventRepository;
import com.rishit.order_service.ORDER_SERVICE.repository.OrderRepository;
import com.rishit.order_service.ORDER_SERVICE.repository.OutboxRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserClientService userClientService;
    private final OutboxRepository outboxRepository;
    private final OrderEventRepository orderEventRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    public OrderResponse createOrder(OrderRequest request) {

        UserResponse user =
                userClientService.getUser(
                        request.getUserId()
                );

        Order order = Order.builder()
                .userId(request.getUserId())
                .productId(request.getProductId())
                .amount(request.getAmount())
                .status(OrderStatus.PAYMENT_PENDING)
                .createdAt(LocalDateTime.now())
                .build();

        Order saveOrder =
                orderRepository.save(order);

        recordEvent(
                saveOrder.getId(),
                "ORDER_CREATED",
                "SUCCESS"
        );
        recordEvent(
                saveOrder.getId(),
                "PAYMENT",
                "PENDING"
        );

        OrderCreateEvent event =
                OrderCreateEvent.builder()
                        .eventId(UUID.randomUUID().toString())
                        .orderId(saveOrder.getId())
                        .userId(saveOrder.getUserId())
                        .productId(saveOrder.getProductId())
                        .amount(saveOrder.getAmount())
                        .build();

        String payload;

        try {

            payload =
                    objectMapper.writeValueAsString(event);

        } catch (JsonProcessingException e) {

            throw new RuntimeException(
                    "Failed to serialize order event",
                    e
            );
        }

        OutboxEvent outbox =
                OutboxEvent.builder()
                        .aggregateType("ORDER")
                        .aggregateId(saveOrder.getId())
                        .eventType("order-created")
                        .payload(payload)
                        .status(OutboxStatus.PENDING)
                        .createdAt(LocalDateTime.now())
                        .build();

        outboxRepository.save(outbox);

        return OrderResponse.builder()
                .orderId(saveOrder.getId())
                .userId(saveOrder.getUserId())
                .productId(saveOrder.getProductId())
                .amount(saveOrder.getAmount())
                .status(saveOrder.getStatus().name())
                .build();
    }

    public List<OrderResponse> getAllOrders() {

        return orderRepository.findAll()
                .stream()
                .map(order -> OrderResponse.builder()
                        .orderId(order.getId())
                        .userId(order.getUserId())
                        .productId(order.getProductId())
                        .amount(order.getAmount())
                        .status(order.getStatus().name())
                        .build())
                .toList();
    }

    public OrderResponse getOrder(Long id) {

        Order order = orderRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Order not found")
                );

        return buildOrderResponse(order);
    }

    private OrderResponse buildOrderResponse(Order order) {

        List<OrderEventResponse> events =
                orderEventRepository
                        .findByOrderIdOrderByTimestampAsc(order.getId())
                        .stream()
                        .map(event -> OrderEventResponse.builder()
                                .step(event.getStep())
                                .status(event.getStatus())
                                .timestamp(event.getTimestamp())
                                .build())
                        .toList();

        return OrderResponse.builder()
                .orderId(order.getId())
                .userId(order.getUserId())
                .productId(order.getProductId())
                .amount(order.getAmount())
                .status(order.getStatus().name())
                .events(events)
                .build();
    }

    private void recordEvent(
            Long orderId,
            String step,
            String status
    ) {

        OrderEvent event = OrderEvent.builder()
                .orderId(orderId)
                .step(step)
                .status(status)
                .timestamp(LocalDateTime.now())
                .build();

        orderEventRepository.save(event);
    }

    @Transactional
    public void handleSagaEvent(OrderStatusEvent event) {
        Order order = orderRepository.findById(event.getOrderId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Order not found: " + event.getOrderId()
                ));

        recordEvent(event.getOrderId(), event.getStep(), event.getStatus());

        switch (event.getStep()) {
            case "PAYMENT" -> handlePaymentResult(order, event.getStatus());
            case "INVENTORY" -> handleInventoryResult(order, event.getStatus());
            case "REFUND" -> handleRefundResult(order, event.getStatus());
        }
    }

    private void handlePaymentResult(Order order, String result) {
        if (order.getStatus() != OrderStatus.PAYMENT_PENDING) {
            return;
        }

        if ("SUCCESS".equals(result)) {
            order.setStatus(OrderStatus.INVENTORY_PENDING);
            addOutboxEvent(order, "inventory-reserve", buildOrderEvent(order));
        } else if ("FAILED".equals(result)) {
            order.setStatus(OrderStatus.PAYMENT_FAILED);
            recordEvent(order.getId(), "ORDER_CANCELLED", "SUCCESS");
            order.setStatus(OrderStatus.CANCELLED);
        }
    }

    private void handleInventoryResult(Order order, String result) {
        if (order.getStatus() != OrderStatus.INVENTORY_PENDING) {
            return;
        }

        if ("SUCCESS".equals(result)) {
            order.setStatus(OrderStatus.CONFIRMED);
            addOutboxEvent(order, "order-confirmed", PaymentCompletedEvent.builder()
                    .orderId(order.getId())
                    .userId(order.getUserId())
                    .productId(order.getProductId())
                    .amount(order.getAmount())
                    .build());
        } else if ("FAILED".equals(result)) {
            order.setStatus(OrderStatus.INVENTORY_FAILED);
            recordEvent(order.getId(), "REFUND", "PENDING");
            order.setStatus(OrderStatus.REFUND_PENDING);
            addOutboxEvent(order, "payment-refund",
                    SagaCommand.builder().orderId(order.getId()).build());
        }
    }

    private void handleRefundResult(Order order, String result) {
        if (order.getStatus() != OrderStatus.REFUND_PENDING) {
            return;
        }

        if ("SUCCESS".equals(result)) {
            recordEvent(order.getId(), "ORDER_CANCELLED", "SUCCESS");
            order.setStatus(OrderStatus.CANCELLED);
        } else if ("FAILED".equals(result)) {
            recordEvent(order.getId(), "COMPENSATION", "FAILED");
            order.setStatus(OrderStatus.REFUND_FAILED);
        }
    }

    private OrderCreateEvent buildOrderEvent(Order order) {
        return OrderCreateEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .orderId(order.getId())
                .userId(order.getUserId())
                .productId(order.getProductId())
                .amount(order.getAmount())
                .build();
    }

    private void addOutboxEvent(Order order, String topic, Object event) {
        try {
            outboxRepository.save(OutboxEvent.builder()
                    .aggregateType("ORDER")
                    .aggregateId(order.getId())
                    .eventType(topic)
                    .payload(objectMapper.writeValueAsString(event))
                    .status(OutboxStatus.PENDING)
                    .createdAt(LocalDateTime.now())
                    .build());
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to serialize saga command for " + topic, e);
        }
    }
}