package com.rishit.inventory_service.INVENTORY_SERVICE.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InventoryReservation {

    @Id
    private Long orderId;

    private Long productId;

    private boolean reserved;
}
