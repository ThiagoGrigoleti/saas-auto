package com.vehicledealer.inventory.features.integration.messaging;

import com.vehicledealer.inventory.config.RabbitMQConfig;
import com.vehicledealer.inventory.features.integration.domain.enums.IntegrationPortal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class IntegrationListener {

    private final ChavesNaMaoPublisher chavesNaMaoPublisher;

    @RabbitListener(queues = RabbitMQConfig.QUEUE_PUBLISH)
    public void receive(IntegrationMessage message) {
        log.info("Integration event received: vehicleId={}, portal={}", message.vehicleId(), message.portal());

        if (message.portal() == IntegrationPortal.CHAVES_NA_MAO) {
            chavesNaMaoPublisher.publish(message.vehicleId());
        }
    }
}
