package com.rishit.inventory_service.INVENTORY_SERVICE.scheduler;

import com.rishit.inventory_service.INVENTORY_SERVICE.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ReservationExpirationScheduler {

    private final InventoryService inventoryService;

    @Scheduled(fixedDelayString = "${inventory.reservation.expiration-scan-ms:60000}")
    public void releaseExpiredReservations() {
        inventoryService.releaseExpiredReservations();
    }
}
