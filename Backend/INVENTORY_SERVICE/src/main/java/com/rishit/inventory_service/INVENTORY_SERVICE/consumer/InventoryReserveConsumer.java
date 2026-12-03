package com.rishit.inventory_service.INVENTORY_SERVICE.consumer;
import com.rishit.common.event.OrderCreateEvent;
import com.rishit.inventory_service.INVENTORY_SERVICE.entity.InventoryReservation;
import com.rishit.inventory_service.INVENTORY_SERVICE.entity.ReservationStatus;
import com.rishit.inventory_service.INVENTORY_SERVICE.producer.OrderStatusProducer;
import com.rishit.inventory_service.INVENTORY_SERVICE.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class InventoryReserveConsumer {

    private final InventoryService inventoryService;

    private final OrderStatusProducer orderStatusProducer;


    @KafkaListener(topics = "inventory-reserve", groupId = "inventory-group")
    public void consume(OrderCreateEvent event) {

        InventoryReservation reservation = inventoryService.reserveStock(
                event.getOrderId(),
                event.getProductId()
        );


        if (reservation.getStatus() == ReservationStatus.RESERVED) {

            orderStatusProducer.publishInventorySuccess(
                    event.getOrderId(),
                    reservation.getReservationId().toString()
            );

            System.out.println(
                    "Inventory reserved for order "
                            + event.getOrderId()
            );

        } else {

            orderStatusProducer.publishInventoryFailed(
                    event.getOrderId()
            );

            System.out.println(
                    "Inventory unavailable for order "
                            + event.getOrderId()
            );
        }
    }
}