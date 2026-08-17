package com.rishit.order_service.ORDER_SERVICE.consumer;


import com.rishit.common.event.OrderStatusEvent;
import com.rishit.order_service.ORDER_SERVICE.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OrderStatusConsumer {

    private final OrderService orderService;

    @KafkaListener(
            topics = "order-status",
            groupId = "order-status-group"
    )
    public void consume(OrderStatusEvent event) {

        System.out.println(
                "Received order status: "
                        + event.getStep()
                        + " -> "
                        + event.getStatus()
        );

        orderService.recordOrderEvent(
                event.getOrderId(),
                event.getStep(),
                event.getStatus()
        );
    }
}