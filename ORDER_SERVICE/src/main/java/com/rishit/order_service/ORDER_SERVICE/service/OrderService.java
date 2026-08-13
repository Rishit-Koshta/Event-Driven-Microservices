package com.rishit.order_service.ORDER_SERVICE.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rishit.common.event.OrderCreateEvent;
import com.rishit.order_service.ORDER_SERVICE.dto.OrderEventResponse;
import com.rishit.order_service.ORDER_SERVICE.dto.OrderRequest;
import com.rishit.order_service.ORDER_SERVICE.dto.OrderResponse;
import com.rishit.order_service.ORDER_SERVICE.dto.UserResponse;
import com.rishit.order_service.ORDER_SERVICE.entity.*;
import com.rishit.order_service.ORDER_SERVICE.kafka.OrderEventProducer;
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
                .status(OrderStatus.CREATED)
                .createdAt(LocalDateTime.now())
                .build();

        Order saveOrder =
                orderRepository.save(order);

        recordEvent(
                saveOrder.getId(),
                "ORDER_CREATED",
                "SUCCESS"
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
                        .eventType("OrderCreated")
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

    public void recordOrderEvent(
            Long orderId,
            String step,
            String status
    ) {

        recordEvent(
                orderId,
                step,
                status
        );
    }
}