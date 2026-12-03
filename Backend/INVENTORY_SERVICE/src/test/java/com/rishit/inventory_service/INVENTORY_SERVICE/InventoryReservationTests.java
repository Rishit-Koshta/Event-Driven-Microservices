package com.rishit.inventory_service.INVENTORY_SERVICE;

import com.rishit.inventory_service.INVENTORY_SERVICE.entity.Inventory;
import com.rishit.inventory_service.INVENTORY_SERVICE.entity.InventoryReservation;
import com.rishit.inventory_service.INVENTORY_SERVICE.repository.InventoryRepository;
import com.rishit.inventory_service.INVENTORY_SERVICE.repository.InventoryReservationRepository;
import com.rishit.inventory_service.INVENTORY_SERVICE.service.InventoryService;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

class InventoryReservationTests {

    @Test
    void duplicateReserveCommandDoesNotDecrementStockTwice() {
        InventoryRepository inventoryRepository = mock(InventoryRepository.class);
        InventoryReservationRepository reservationRepository = mock(InventoryReservationRepository.class);
        Inventory inventory = Inventory.builder()
                .id(1L)
                .productId(99L)
                .quantity(1)
                .build();
        InventoryReservation reservation = InventoryReservation.builder()
                .orderId(42L)
                .productId(99L)
                .reserved(true)
                .build();

        when(reservationRepository.findById(42L))
                .thenReturn(Optional.empty(), Optional.of(reservation));
        when(inventoryRepository.findByProductIdForUpdate(99L)).thenReturn(Optional.of(inventory));

        InventoryService service = new InventoryService(inventoryRepository, reservationRepository);

        assertTrue(service.reserveStock(42L, 99L));
        assertTrue(service.reserveStock(42L, 99L));

        verify(inventoryRepository, times(1)).save(inventory);
        verify(reservationRepository, times(1)).save(any(InventoryReservation.class));
    }
}
