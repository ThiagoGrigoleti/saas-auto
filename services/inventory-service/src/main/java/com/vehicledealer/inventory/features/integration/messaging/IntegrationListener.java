package com.vehicledealer.inventory.features.integration.messaging;

import com.vehicledealer.inventory.config.RabbitMQConfig;
import com.vehicledealer.inventory.features.integration.domain.enums.IntegrationPortal;
import com.vehicledealer.inventory.security.tenant.TenantContext;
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
        log.info("Integration event received: vehicleId={}, portal={}, tenantId={}",
                message.vehicleId(), message.portal(), message.tenantId());

        try {
            TenantContext.setTenantId(message.tenantId());

            if (message.portal() == IntegrationPortal.CHAVES_NA_MAO) {
                chavesNaMaoPublisher.publish(message.vehicleId());
            }
        } finally {
            TenantContext.clear();
        }
    }
}
