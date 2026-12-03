package com.rishit.inventory_service.INVENTORY_SERVICE;

import com.rishit.inventory_service.INVENTORY_SERVICE.entity.InventoryReservation;
import com.rishit.inventory_service.INVENTORY_SERVICE.entity.ReservationStatus;
import com.rishit.inventory_service.INVENTORY_SERVICE.repository.InventoryRepository;
import com.rishit.inventory_service.INVENTORY_SERVICE.repository.InventoryReservationRepository;
import com.rishit.inventory_service.INVENTORY_SERVICE.service.InventoryService;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class InventoryReservationTests {

    @Test
    void duplicateReserveCommandDoesNotDecrementStockTwice() {
        InventoryRepository inventoryRepository = mock(InventoryRepository.class);
        InventoryReservationRepository reservationRepository = mock(InventoryReservationRepository.class);
        InventoryReservation reservation = InventoryReservation.builder()
                .orderId(42L)
                .productId(99L)
                .status(ReservationStatus.RESERVED)
                .build();

        when(reservationRepository.findByOrderId(42L))
                .thenReturn(Optional.empty(), Optional.of(reservation));
        when(inventoryRepository.reserveOne(99L)).thenReturn(1);
        when(reservationRepository.save(any(InventoryReservation.class))).thenReturn(reservation);

        InventoryService service = new InventoryService(inventoryRepository, reservationRepository);

        assertEquals(ReservationStatus.RESERVED, service.reserveStock(42L, 99L).getStatus());
        assertEquals(ReservationStatus.RESERVED, service.reserveStock(42L, 99L).getStatus());

        verify(inventoryRepository, times(1)).reserveOne(99L);
        verify(reservationRepository, times(1)).save(any(InventoryReservation.class));
    }
}
