package com.rishit.payment_service.PAYMENT_SERVICE.consumer;

import com.rishit.common.event.SagaCommand;
import com.rishit.payment_service.PAYMENT_SERVICE.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PaymentRefundConsumer {

    private final PaymentService paymentService;

    @KafkaListener(topics = "payment-refund", groupId = "payment-refund-group")
    public void consume(SagaCommand command) {
        paymentService.refundPayment(command.getOrderId());
    }
}
