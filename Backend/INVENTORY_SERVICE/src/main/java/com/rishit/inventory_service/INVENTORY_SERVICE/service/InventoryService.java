package com.rishit.inventory_service.INVENTORY_SERVICE.service;

import com.rishit.inventory_service.INVENTORY_SERVICE.dto.InventoryRequest;
import com.rishit.inventory_service.INVENTORY_SERVICE.dto.InventoryResponse;
import com.rishit.inventory_service.INVENTORY_SERVICE.entity.Inventory;
import com.rishit.inventory_service.INVENTORY_SERVICE.entity.InventoryReservation;
import com.rishit.inventory_service.INVENTORY_SERVICE.entity.ReservationStatus;
import com.rishit.inventory_service.INVENTORY_SERVICE.repository.InventoryRepository;
import com.rishit.inventory_service.INVENTORY_SERVICE.repository.InventoryReservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryRepository repository;
    private final InventoryReservationRepository reservationRepository;

    @Value("${inventory.reservation.ttl:PT15M}")
    private Duration reservationTtl = Duration.ofMinutes(15);

    @Transactional
    public InventoryReservation reserveStock(Long orderId, Long productId) {
        InventoryReservation existing = reservationRepository.findByOrderId(orderId).orElse(null);
        if (existing != null) {
            return existing;
        }

        boolean reserved = repository.reserveOne(productId) == 1;
        LocalDateTime now = LocalDateTime.now();
        return reservationRepository.save(InventoryReservation.builder()
                .orderId(orderId)
                .productId(productId)
                .status(reserved ? ReservationStatus.RESERVED : ReservationStatus.REJECTED)
                .expiresAt(reserved ? now.plus(reservationTtl) : null)
                .build());
    }

    @Transactional
    public boolean releaseReservation(Long orderId) {
        InventoryReservation reservation = reservationRepository.findByOrderId(orderId).orElse(null);
        if (reservation == null) {
            return false;
        }

        return transitionAndRelease(reservation, ReservationStatus.RELEASED);
    }

    @Transactional
    public boolean confirmReservation(Long orderId) {
        return reservationRepository.transition(
                orderId,
                ReservationStatus.RESERVED,
                ReservationStatus.CONFIRMED
        ) == 1;
    }

    @Transactional
    public int releaseExpiredReservations() {
        LocalDateTime now = LocalDateTime.now();
        List<InventoryReservation> expired = reservationRepository
                .findByStatusAndExpiresAtLessThanEqual(ReservationStatus.RESERVED, now);
        int released = 0;

        for (InventoryReservation reservation : expired) {
            if (reservationRepository.expire(
                    reservation.getReservationId(),
                    ReservationStatus.RESERVED,
                    ReservationStatus.EXPIRED,
                    now
            ) == 1) {
                releaseStock(reservation.getProductId());
                released++;
            }
        }

        return released;
    }

    private boolean transitionAndRelease(InventoryReservation reservation, ReservationStatus newStatus) {
        if (reservationRepository.transition(
                reservation.getOrderId(),
                ReservationStatus.RESERVED,
                newStatus
        ) != 1) {
            return false;
        }

        releaseStock(reservation.getProductId());
        return true;
    }

    private void releaseStock(Long productId) {
        if (repository.releaseOne(productId) != 1) {
            throw new IllegalStateException("Inventory not found for product " + productId);
        }
    }

    public List<InventoryResponse> getAllInventory() {

        return repository.findAll()
                .stream()
                .map(inventory -> InventoryResponse.builder()
                        .productId(inventory.getProductId())
                        .quantity(inventory.getQuantity())
                        .build())
                .toList();
    }


    public InventoryResponse addInventory(
            InventoryRequest request
    ) {

        validateQuantity(request.getQuantity());
        if (repository.findByProductId(request.getProductId()).isPresent()) {
            throw new RuntimeException("Inventory already exists for this product.");
        }

        Inventory inventory = Inventory.builder()
                .productId(request.getProductId())
                .quantity(request.getQuantity())
                .build();

        repository.save(inventory);

        return InventoryResponse.builder()
                .productId(inventory.getProductId())
                .quantity(inventory.getQuantity())
                .build();
    }


    public InventoryResponse getInventory(
            Long productId
    ) {

        Inventory inventory = repository.findByProductId(productId)
                .orElseThrow();

        return InventoryResponse.builder()
                .productId(inventory.getProductId())
                .quantity(inventory.getQuantity())
                .build();
    }


    public InventoryResponse updateInventory(
            Long productId,
            InventoryRequest request
    ) {

        validateQuantity(request.getQuantity());
        Inventory inventory = repository.findByProductId(productId)
                .orElseThrow();

        inventory.setQuantity(request.getQuantity());

        repository.save(inventory);

        return InventoryResponse.builder()
                .productId(inventory.getProductId())
                .quantity(inventory.getQuantity())
                .build();
    }

    private void validateQuantity(Integer quantity) {
        if (quantity == null || quantity < 0) {
            throw new IllegalArgumentException("Inventory quantity must be zero or greater.");
        }
    }
}
