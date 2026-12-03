package com.rishit.inventory_service.INVENTORY_SERVICE.repository;

import com.rishit.inventory_service.INVENTORY_SERVICE.entity.InventoryReservation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InventoryReservationRepository extends JpaRepository<InventoryReservation, Long> {
}
