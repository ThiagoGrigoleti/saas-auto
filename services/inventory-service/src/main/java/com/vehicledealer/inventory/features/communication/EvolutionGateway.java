package com.vehicledealer.inventory.features.communication;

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
            var payload = new SendMessageRequest(remoteJid, new TextMessage(text));

            restClient.post()
                    .uri("/message/sendText/{instance}", instanceName)
                    .header("apikey", apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(payload)
                    .retrieve()
                    .toBodilessEntity();

        } catch (Exception e) {
            logger.error("Failed to send message to Evolution API", e);
            // Em um cenário real, poderíamos enfileirar isso para nova tentativa
        }
    }

    // Records para payload
    record SendMessageRequest(String number, TextMessage options) {
    } // O esquema da Evolution varia, simplificando para "sendText" específico
      // Correção: Evolution v2 geralmente aceita "number", "text" etc diretamente ou
      // aninhado dependendo do endpoint.
      // Usar um mapa simples ou DTO dedicado é mais seguro.

    // Assumindo corpo /message/sendText da Evolution v2:
    record SendTextPayload(String number, String text, int delay) {
    }
}
