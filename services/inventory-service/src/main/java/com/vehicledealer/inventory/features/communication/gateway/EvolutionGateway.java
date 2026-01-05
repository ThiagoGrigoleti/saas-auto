package com.vehicledealer.inventory.features.communication.gateway;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class EvolutionGateway {

    private final Logger logger = LoggerFactory.getLogger(EvolutionGateway.class);
    private final RestClient restClient;
    private final String instanceName;
    private final String apiKey;

    public EvolutionGateway(
            RestClient.Builder restClientBuilder,
            @Value("${evolution.api.url:http://localhost:8080}") String baseUrl,
            @Value("${evolution.api.instance:novamotors_main}") String instanceName,
            @Value("${evolution.api.apikey:CHANGE_ME}") String apiKey) {

        this.restClient = restClientBuilder
                .baseUrl(baseUrl)
                .build();
        this.instanceName = instanceName;
        this.apiKey = apiKey;
    }

    public void sendTextMessage(String remoteJid, String text) {
        logger.info("Sending message to {}: {}", remoteJid, text);

        try {
            // Estrutura simplificada para Evolution v2 /message/sendText/{instance}
            // { "number": "5511999999999", "text": "Olá", "delay": 1200 }
            var payload = new EvolutionSendMessageDTO(
                    remoteJid,
                    text,
                    1200 // delay simulado de digitação
            );

            restClient.post()
                    .uri("/message/sendText/{instance}", instanceName)
                    .header("apikey", apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(payload)
                    .retrieve()
                    .toBodilessEntity();

        } catch (Exception e) {
            logger.error("Failed to send message to Evolution API", e);
        }
    }

    // DTO interno simplificado para o Gateway se comportar como Cliente
    // Caso a API mude, alteramos apenas aqui ou no DTO externo.
    // Usando record simples local para o payload flat da v2
    record EvolutionSendMessageDTO(String number, String text, int delay) {
    }
}
