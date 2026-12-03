package com.rishit.common.event;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SagaCommand {

    private Long orderId;
}
