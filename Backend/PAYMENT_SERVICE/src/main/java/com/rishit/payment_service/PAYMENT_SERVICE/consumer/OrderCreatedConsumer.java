package com.rishit.payment_service.PAYMENT_SERVICE.consumer;
import com.rishit.common.event.OrderCreateEvent;
import com.rishit.payment_service.PAYMENT_SERVICE.entity.ProcessedEvent;
import com.rishit.payment_service.PAYMENT_SERVICE.repository.ProcessedEventRepository;
import com.rishit.payment_service.PAYMENT_SERVICE.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.header.Header;
import org.springframework.kafka.annotation.BackOff;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.DltHandler;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.retrytopic.TopicSuffixingStrategy;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.kafka.support.serializer.DeserializationException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderCreatedConsumer {

    private final PaymentService paymentService;
    private final ProcessedEventRepository processedEventRepository;

    @Transactional
    @RetryableTopic(
            attempts = "${app.kafka.retry.max-attempts:4}",
            backOff = @BackOff(
                    delayString = "${app.kafka.retry.initial-interval:1000}",
                    multiplierString = "${app.kafka.retry.multiplier:2.0}",
                    maxDelayString = "${app.kafka.retry.max-interval:8000}"
            ),
            topicSuffixingStrategy = TopicSuffixingStrategy.SUFFIX_WITH_INDEX_VALUE,
            dltTopicSuffix = ".DLT",
            traversingCauses = "true",
            include = Exception.class,
            exclude = {DeserializationException.class, IllegalArgumentException.class}
    )
    @KafkaListener(
            topics = "order-created",
            groupId = "${app.kafka.consumer.group-id:payment-group}"
    )
    public void consume(OrderCreateEvent event) {
        if (processedEventRepository.existsById(event.getEventId())) {
            log.info("Skipping already processed order event {}", event.getEventId());
            return;
        }

        // Re-running a command republishes the persisted result without charging twice.
        paymentService.processPayment(event);

        ProcessedEvent processedEvent = ProcessedEvent.builder()
                .eventId(event.getEventId())
                .processedAt(LocalDateTime.now())
                .build();
        processedEventRepository.save(processedEvent);
    }

    @DltHandler
    public void handleDeadLetter(ConsumerRecord<String, Object> record) {
        log.error(
                "OrderCreated message sent to DLT originalTopic={} dltTopic={} partition={} "
                        + "offset={} key={} failure={}",
                headerValue(record, KafkaHeaders.DLT_ORIGINAL_TOPIC),
                record.topic(),
                record.partition(),
                record.offset(),
                record.key(),
                headerValue(record, KafkaHeaders.DLT_EXCEPTION_MESSAGE)
        );
    }

    private String headerValue(ConsumerRecord<String, Object> record, String name) {
        Header header = record.headers().lastHeader(name);
        return header == null ? "unknown" : new String(header.value(), StandardCharsets.UTF_8);
    }
}