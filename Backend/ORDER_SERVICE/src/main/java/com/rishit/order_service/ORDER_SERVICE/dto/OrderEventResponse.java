package com.rishit.order_service.ORDER_SERVICE.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderEventResponse {

    private String step;

    private String status;

    private LocalDateTime timestamp;
}