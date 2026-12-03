package com.rishit.inventory_service.INVENTORY_SERVICE.repository;

import com.rishit.inventory_service.INVENTORY_SERVICE.entity.InventoryReservation;
import com.rishit.inventory_service.INVENTORY_SERVICE.entity.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InventoryReservationRepository extends JpaRepository<InventoryReservation, UUID> {

    Optional<InventoryReservation> findByOrderId(Long orderId);

    List<InventoryReservation> findByStatusAndExpiresAtLessThanEqual(
            ReservationStatus status,
            LocalDateTime expiresAt
    );

    @Modifying
    @Query("""
            update InventoryReservation r
            set r.status = :newStatus, r.version = r.version + 1
            where r.orderId = :orderId and r.status = :expectedStatus
            """)
    int transition(
            @Param("orderId") Long orderId,
            @Param("expectedStatus") ReservationStatus expectedStatus,
            @Param("newStatus") ReservationStatus newStatus
    );

    @Modifying
    @Query("""
            update InventoryReservation r
            set r.status = :newStatus, r.version = r.version + 1
            where r.reservationId = :reservationId
              and r.status = :expectedStatus
              and r.expiresAt <= :now
            """)
    int expire(
            @Param("reservationId") UUID reservationId,
            @Param("expectedStatus") ReservationStatus expectedStatus,
            @Param("newStatus") ReservationStatus newStatus,
            @Param("now") LocalDateTime now
    );
}
