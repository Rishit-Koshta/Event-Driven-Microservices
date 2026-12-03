package com.rishit.inventory_service.INVENTORY_SERVICE.consumer;

import com.rishit.common.event.PaymentCompletedEvent;
import com.rishit.common.event.PaymentFailedEvent;
import com.rishit.inventory_service.INVENTORY_SERVICE.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class InventoryReservationLifecycleConsumer {

    private final InventoryService inventoryService;

    @KafkaListener(topics = "payment-failed", groupId = "inventory-compensation-group")
    public void compensatePaymentFailure(PaymentFailedEvent event) {
        inventoryService.releaseReservation(event.getOrderId());
    }

    @KafkaListener(topics = "order-confirmed", groupId = "inventory-confirmation-group")
    public void confirmOrder(PaymentCompletedEvent event) {
        inventoryService.confirmReservation(event.getOrderId());
    }
}
