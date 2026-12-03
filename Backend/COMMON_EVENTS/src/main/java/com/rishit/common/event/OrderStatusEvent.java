package com.rishit.common.event;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderStatusEvent {

    private Long orderId;

    private String step;

    private String status;

    private String reservationId;
}