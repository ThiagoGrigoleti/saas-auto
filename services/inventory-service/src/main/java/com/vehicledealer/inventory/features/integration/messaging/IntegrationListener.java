package com.vehicledealer.inventory.features.integration.messaging;

import com.vehicledealer.inventory.config.RabbitMQConfig;
import com.vehicledealer.inventory.features.integration.messaging.IntegrationMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class IntegrationListener {

    @RabbitListener(queues = RabbitMQConfig.QUEUE_PUBLISH)
    public void receive(IntegrationMessage message) {
        log.info("RECEBIDO EVENTO ASYNC: Veiculo {}", message.vehicleId());

        // Simulando envio para Chaves na Mão
        log.info("ChavesNaMaoPublisher -> PUBLICANDO NO CHAVES NA MAO...");
        log.info("SUCESSO: Veiculo integrado com ID externo MOCK-ID...");
    }
}
