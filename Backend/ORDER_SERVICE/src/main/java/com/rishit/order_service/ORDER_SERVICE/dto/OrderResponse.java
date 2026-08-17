package com.rishit.order_service.ORDER_SERVICE.dto;


import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class OrderResponse {

    private Long orderId;
    private Double amount;
    private String status;
    private Long userId;
    private Long productId;

    private List<OrderEventResponse> events;

}
