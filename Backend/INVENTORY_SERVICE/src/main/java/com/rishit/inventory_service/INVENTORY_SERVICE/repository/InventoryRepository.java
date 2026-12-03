package com.rishit.inventory_service.INVENTORY_SERVICE.repository;

import com.rishit.inventory_service.INVENTORY_SERVICE.entity.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface InventoryRepository
        extends JpaRepository<Inventory, Long> {

    Optional<Inventory> findByProductId(Long productId);

    @Modifying
    @Query(value = """
            update inventory
            set quantity = quantity - 1, lock_version = lock_version + 1
            where product_id = :productId and quantity > 0
            """, nativeQuery = true)
    int reserveOne(@Param("productId") Long productId);

    @Modifying
    @Query(value = """
            update inventory
            set quantity = quantity + 1, lock_version = lock_version + 1
            where product_id = :productId
            """, nativeQuery = true)
    int releaseOne(@Param("productId") Long productId);
}