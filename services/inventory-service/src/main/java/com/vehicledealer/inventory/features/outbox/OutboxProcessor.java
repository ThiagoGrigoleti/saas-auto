package com.vehicledealer.inventory.features.outbox;

import com.vehicledealer.inventory.config.RabbitMQConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class OutboxProcessor {

    private final OutboxRepository outboxRepository;
    private final RabbitTemplate rabbitTemplate;

    @Scheduled(fixedDelay = 5000)
    @Transactional
    public void processOutboxEvents() {
        List<OutboxEvent> pendingEvents =
                new ArrayList<>(outboxRepository.findByStatusOrderByCreatedAtAsc(OutboxEvent.OutboxStatus.PENDING));

        List<OutboxEvent> failedEvents =
                outboxRepository.findByStatusOrderByCreatedAtAsc(OutboxEvent.OutboxStatus.FAILED);
        pendingEvents.addAll(failedEvents);

        for (OutboxEvent event : pendingEvents) {
            try {
                rabbitTemplate.convertAndSend(RabbitMQConfig.QUEUE_PUBLISH, event.getPayload());
                event.setStatus(OutboxEvent.OutboxStatus.PROCESSED);
                event.setProcessedAt(LocalDateTime.now());
                log.info("Outbox event processed: aggregateId={}, type={}",
                        event.getAggregateId(), event.getAggregateType());
            } catch (Exception e) {
                event.setStatus(OutboxEvent.OutboxStatus.FAILED);
                log.error("Failed to process outbox event: aggregateId={}, error={}",
                        event.getAggregateId(), e.getMessage());
            }
            outboxRepository.save(event);
        }
    }
}
