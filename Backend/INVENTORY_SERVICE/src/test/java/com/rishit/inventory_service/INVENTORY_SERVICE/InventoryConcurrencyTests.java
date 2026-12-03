package com.rishit.inventory_service.INVENTORY_SERVICE;

import com.rishit.inventory_service.INVENTORY_SERVICE.entity.Inventory;
import com.rishit.inventory_service.INVENTORY_SERVICE.entity.InventoryReservation;
import com.rishit.inventory_service.INVENTORY_SERVICE.entity.ReservationStatus;
import com.rishit.inventory_service.INVENTORY_SERVICE.repository.InventoryRepository;
import com.rishit.inventory_service.INVENTORY_SERVICE.repository.InventoryReservationRepository;
import com.rishit.inventory_service.INVENTORY_SERVICE.service.InventoryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:inventory-concurrency;DB_CLOSE_DELAY=-1;LOCK_TIMEOUT=10000",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.cloud.config.enabled=false",
        "spring.config.import=optional:configserver:"
})
@Import(InventoryService.class)
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class InventoryConcurrencyTests {

    private static final int REQUEST_COUNT = 100;
    private static final int INITIAL_STOCK = 10;

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private InventoryReservationRepository reservationRepository;

    @Autowired
    private InventoryService inventoryService;

    @Test
    void simultaneousReservationsNeverOversell() throws Exception {
        reservationRepository.deleteAll();
        inventoryRepository.deleteAll();
        inventoryRepository.saveAndFlush(Inventory.builder()
                .productId(99L)
                .quantity(INITIAL_STOCK)
                .build());

        ExecutorService executor = Executors.newFixedThreadPool(REQUEST_COUNT);
        CountDownLatch ready = new CountDownLatch(REQUEST_COUNT);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<InventoryReservation>> results = new ArrayList<>();

        try {
            for (long orderId = 1; orderId <= REQUEST_COUNT; orderId++) {
                long requestOrderId = orderId;
                results.add(executor.submit(() -> {
                    ready.countDown();
                    start.await();
                    return inventoryService.reserveStock(requestOrderId, 99L);
                }));
            }

            ready.await();
            start.countDown();

            int successful = 0;
            int rejected = 0;
            Set<UUID> reservationIds = new HashSet<>();
            for (Future<InventoryReservation> result : results) {
                InventoryReservation reservation = result.get();
                assertNotNull(reservation.getReservationId());
                reservationIds.add(reservation.getReservationId());
                if (reservation.getStatus() == ReservationStatus.RESERVED) {
                    successful++;
                } else if (reservation.getStatus() == ReservationStatus.REJECTED) {
                    rejected++;
                }
            }

            assertEquals(INITIAL_STOCK, successful);
            assertEquals(REQUEST_COUNT - INITIAL_STOCK, rejected);
            assertEquals(REQUEST_COUNT, reservationIds.size());
            assertEquals(0, inventoryRepository.findByProductId(99L).orElseThrow().getQuantity());
            assertTrue(inventoryRepository.findByProductId(99L).orElseThrow().getQuantity() >= 0);
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void expirationReleasesReservedStockAndIsIdempotent() {
        inventoryRepository.saveAndFlush(Inventory.builder()
                .productId(101L)
                .quantity(1)
                .build());
        InventoryReservation reservation = inventoryService.reserveStock(202L, 101L);
        reservation.setExpiresAt(LocalDateTime.now().minusSeconds(1));
        reservationRepository.saveAndFlush(reservation);

        assertEquals(1, inventoryService.releaseExpiredReservations());
        assertEquals(0, inventoryService.releaseExpiredReservations());
        assertEquals(1, inventoryRepository.findByProductId(101L).orElseThrow().getQuantity());
        assertEquals(
                ReservationStatus.EXPIRED,
                reservationRepository.findByOrderId(202L).orElseThrow().getStatus()
        );
    }

    @Test
    void paymentFailureCompensatesReservationOnlyOnce() {
        inventoryRepository.saveAndFlush(Inventory.builder()
                .productId(102L)
                .quantity(1)
                .build());
        inventoryService.reserveStock(203L, 102L);

        assertTrue(inventoryService.releaseReservation(203L));
        assertFalse(inventoryService.releaseReservation(203L));
        assertEquals(1, inventoryRepository.findByProductId(102L).orElseThrow().getQuantity());
    }

    @Test
    void confirmedReservationIsNotExpired() {
        inventoryRepository.saveAndFlush(Inventory.builder()
                .productId(103L)
                .quantity(1)
                .build());
        InventoryReservation reservation = inventoryService.reserveStock(204L, 103L);

        assertTrue(inventoryService.confirmReservation(204L));
        reservation = reservationRepository.findByOrderId(204L).orElseThrow();
        reservation.setExpiresAt(LocalDateTime.now().minusSeconds(1));
        reservationRepository.saveAndFlush(reservation);

        assertEquals(0, inventoryService.releaseExpiredReservations());
        assertEquals(0, inventoryRepository.findByProductId(103L).orElseThrow().getQuantity());
        assertEquals(
                ReservationStatus.CONFIRMED,
                reservationRepository.findByOrderId(204L).orElseThrow().getStatus()
        );
    }
}
