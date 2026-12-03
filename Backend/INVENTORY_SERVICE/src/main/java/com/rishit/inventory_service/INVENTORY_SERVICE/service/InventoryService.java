package com.rishit.inventory_service.INVENTORY_SERVICE.service;
import org.springframework.transaction.annotation.Transactional;
import com.rishit.inventory_service.INVENTORY_SERVICE.dto.InventoryRequest;
import com.rishit.inventory_service.INVENTORY_SERVICE.dto.InventoryResponse;
import com.rishit.inventory_service.INVENTORY_SERVICE.entity.Inventory;
import com.rishit.inventory_service.INVENTORY_SERVICE.entity.InventoryReservation;
import com.rishit.inventory_service.INVENTORY_SERVICE.repository.InventoryRepository;
import com.rishit.inventory_service.INVENTORY_SERVICE.repository.InventoryReservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryRepository repository;
    private final InventoryReservationRepository reservationRepository;

    @Transactional
    public boolean reserveStock(Long orderId, Long productId) {
        InventoryReservation existing = reservationRepository.findById(orderId).orElse(null);
        if (existing != null) {
            return existing.isReserved();
        }

        Inventory inventory = repository.findByProductIdForUpdate(productId)
                .orElse(null);

        if (inventory == null) {
            reservationRepository.save(InventoryReservation.builder()
                    .orderId(orderId).productId(productId).reserved(false).build());
            return false;
        }

        if (inventory.getQuantity() <= 0) {
            reservationRepository.save(InventoryReservation.builder()
                    .orderId(orderId).productId(productId).reserved(false).build());
            return false;
        }

        inventory.setQuantity(inventory.getQuantity() - 1);
        repository.save(inventory);
        reservationRepository.save(InventoryReservation.builder()
                .orderId(orderId).productId(productId).reserved(true).build());

        return true;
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

        Inventory inventory = repository.findByProductId(productId)
                .orElseThrow();

        inventory.setQuantity(request.getQuantity());

        repository.save(inventory);

        return InventoryResponse.builder()
                .productId(inventory.getProductId())
                .quantity(inventory.getQuantity())
                .build();
    }
}
