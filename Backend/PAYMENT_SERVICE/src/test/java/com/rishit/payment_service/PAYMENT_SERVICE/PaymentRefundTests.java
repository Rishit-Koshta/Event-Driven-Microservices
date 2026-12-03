package com.rishit.payment_service.PAYMENT_SERVICE;

import com.rishit.payment_service.PAYMENT_SERVICE.entity.Payment;
import com.rishit.payment_service.PAYMENT_SERVICE.entity.PaymentStatus;
import com.rishit.payment_service.PAYMENT_SERVICE.producer.OrderStatusProducer;
import com.rishit.payment_service.PAYMENT_SERVICE.repository.PaymentRepository;
import com.rishit.payment_service.PAYMENT_SERVICE.service.PaymentService;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class PaymentRefundTests {

    @Test
    void refundIsIdempotentForRepeatedCommands() {
        PaymentRepository repository = mock(PaymentRepository.class);
        OrderStatusProducer producer = mock(OrderStatusProducer.class);
        Payment payment = Payment.builder()
                .id(1L)
                .orderId(42L)
                .status(PaymentStatus.SUCCESS)
                .build();
        when(repository.findByOrderId(42L)).thenReturn(Optional.of(payment));

        PaymentService service = new PaymentService(repository, producer);
        service.refundPayment(42L);
        service.refundPayment(42L);

        assertEquals(PaymentStatus.REFUNDED, payment.getStatus());
        verify(repository, times(1)).save(payment);
        verify(producer, times(2)).publishRefundResult(42L, true);
    }
}
