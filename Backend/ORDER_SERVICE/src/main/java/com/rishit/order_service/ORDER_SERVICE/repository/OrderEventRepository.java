package com.rishit.order_service.ORDER_SERVICE.repository;

import com.rishit.order_service.ORDER_SERVICE.entity.OrderEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderEventRepository
        extends JpaRepository<OrderEvent, Long> {

    List<OrderEvent> findByOrderIdOrderByTimestampAsc(Long orderId);
}