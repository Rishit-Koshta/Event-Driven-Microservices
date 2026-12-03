package com.rishit.payment_service.PAYMENT_SERVICE.service;

import lombok.RequiredArgsConstructor;
import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.OffsetSpec;
import org.apache.kafka.clients.consumer.OffsetAndMetadata;
import org.apache.kafka.common.KafkaException;
import org.apache.kafka.common.TopicPartition;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaAdmin;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class KafkaConsumerLagService {

    private static final String ORDER_CREATED_TOPIC = "order-created";

    private final KafkaAdmin kafkaAdmin;

    @Value("${app.kafka.consumer.group-id:payment-group}")
    private String consumerGroupId;

    @Value("${app.kafka.monitoring.timeout:5s}")
    private Duration requestTimeout;

    public ConsumerLagSnapshot getLag() {
        try (AdminClient adminClient = AdminClient.create(kafkaAdmin.getConfigurationProperties())) {
            Set<String> topics = adminClient.listTopics()
                    .names()
                    .get(requestTimeout.toMillis(), TimeUnit.MILLISECONDS)
                    .stream()
                    .filter(this::isPaymentInputTopic)
                    .collect(Collectors.toSet());

            Map<TopicPartition, OffsetAndMetadata> committedOffsets = adminClient
                    .listConsumerGroupOffsets(consumerGroupId)
                    .partitionsToOffsetAndMetadata()
                    .get(requestTimeout.toMillis(), TimeUnit.MILLISECONDS);

            Map<String, org.apache.kafka.clients.admin.TopicDescription> descriptions = adminClient
                    .describeTopics(topics)
                    .allTopicNames()
                    .get(requestTimeout.toMillis(), TimeUnit.MILLISECONDS);

            List<TopicPartition> partitions = descriptions.values().stream()
                    .flatMap(description -> description.partitions().stream()
                            .map(partition -> new TopicPartition(
                                    description.name(),
                                    partition.partition()
                            )))
                    .toList();

            Map<TopicPartition, OffsetSpec> offsetRequests = new HashMap<>();
            partitions.forEach(partition -> offsetRequests.put(partition, OffsetSpec.latest()));
            Map<TopicPartition, Long> latestOffsets = adminClient.listOffsets(offsetRequests)
                    .all()
                    .get(requestTimeout.toMillis(), TimeUnit.MILLISECONDS)
                    .entrySet()
                    .stream()
                    .collect(Collectors.toMap(Map.Entry::getKey, entry -> entry.getValue().offset()));

            partitions.forEach(partition -> offsetRequests.put(partition, OffsetSpec.earliest()));
            Map<TopicPartition, Long> earliestOffsets = adminClient.listOffsets(offsetRequests)
                    .all()
                    .get(requestTimeout.toMillis(), TimeUnit.MILLISECONDS)
                    .entrySet()
                    .stream()
                    .collect(Collectors.toMap(Map.Entry::getKey, entry -> entry.getValue().offset()));

            List<PartitionLag> partitionLags = new ArrayList<>();
            for (TopicPartition partition : partitions) {
                long latest = latestOffsets.get(partition);
                OffsetAndMetadata committed = committedOffsets.get(partition);
                long consumedThrough = committed == null
                        ? earliestOffsets.get(partition)
                        : committed.offset();
                partitionLags.add(new PartitionLag(
                        partition.topic(),
                        partition.partition(),
                        committed == null ? null : committed.offset(),
                        latest,
                        Math.max(0, latest - consumedThrough)
                ));
            }

            long totalLag = partitionLags.stream().mapToLong(PartitionLag::lag).sum();
            return new ConsumerLagSnapshot(consumerGroupId, totalLag, partitionLags, Instant.now());
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(
                    "Interrupted while reading Kafka lag for consumer group " + consumerGroupId,
                    exception
            );
        } catch (ExecutionException | TimeoutException | KafkaException exception) {
            throw new IllegalStateException(
                    "Unable to read Kafka lag for consumer group " + consumerGroupId,
                    exception
            );
        }
    }

    private boolean isPaymentInputTopic(String topic) {
        return topic.equals(ORDER_CREATED_TOPIC)
                || topic.startsWith(ORDER_CREATED_TOPIC + "-retry-")
                || topic.equals(ORDER_CREATED_TOPIC + ".DLT");
    }

    public record PartitionLag(
            String topic,
            int partition,
            Long committedOffset,
            long latestOffset,
            long lag
    ) {
    }

    public record ConsumerLagSnapshot(
            String groupId,
            long totalLag,
            List<PartitionLag> partitions,
            Instant checkedAt
    ) {
    }
}
