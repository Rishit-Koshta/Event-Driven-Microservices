package com.rishit.order_service.ORDER_SERVICE.controller;

import com.rishit.order_service.ORDER_SERVICE.dto.OrderRequest;
import com.rishit.order_service.ORDER_SERVICE.dto.OrderResponse;
import com.rishit.order_service.ORDER_SERVICE.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@Valid @RequestBody OrderRequest request){
        return ResponseEntity.ok(orderService.createOrder(request));
    }

    @GetMapping
    public List<OrderResponse> getAllOrders() {

        return orderService.getAllOrders();
    }

    @GetMapping("/{id}")
    public OrderResponse getOrder(
            @PathVariable Long id
    ) {
        return orderService.getOrder(id);
    }
}
