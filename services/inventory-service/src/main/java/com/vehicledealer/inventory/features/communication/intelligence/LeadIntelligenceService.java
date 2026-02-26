package com.vehicledealer.inventory.features.communication.intelligence;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class LeadIntelligenceService {

    private final Logger logger = LoggerFactory.getLogger(LeadIntelligenceService.class);
    private final ChatClient chatClient;
    private final ObjectMapper objectMapper;

    private static final String SYSTEM_PROMPT = """
            Voce e um assistente de IA para uma concessionaria de veiculos no Brasil.
            Analise a mensagem do cliente (que pode ser uma transcricao de audio ou texto do WhatsApp).
            Extraia as informacoes em formato JSON com as seguintes chaves:
            - vehicle_interest: o veiculo que o cliente quer comprar (ex: 'Honda Civic 2020').
            - trade_in: o veiculo que o cliente quer dar como entrada (ex: 'Gol 2015').
            - down_payment: valor oferecido como entrada.
            - purchase_intent: nivel de intencao de compra baseado no tom e contexto (ALTA, MEDIA, BAIXA).
            - budget: orcamento estimado do cliente.
            - urgency: urgencia (HIGH, MEDIUM, LOW) baseado no tom.
            Se a informacao nao estiver disponivel, use null.
            Retorne APENAS o JSON. Sem markdown.
            """;

    public LeadIntelligenceService(ChatClient.Builder chatClientBuilder, ObjectMapper objectMapper) {
        this.chatClient = chatClientBuilder
                .defaultSystem(SYSTEM_PROMPT)
                .build();
        this.objectMapper = objectMapper;
    }

    public LeadAnalysisDTO analyzeText(String text) {
        logger.info("Analyzing text for lead intelligence...");
        try {
            String jsonResponse = chatClient.prompt()
                    .user(text)
                    .call()
                    .content();

            return objectMapper.readValue(jsonResponse, LeadAnalysisDTO.class);
        } catch (Exception e) {
            logger.error("Lead analysis failed", e);
            return new LeadAnalysisDTO(null, null, null, "BAIXA", null, "UNKNOWN");
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record LeadAnalysisDTO(
            @JsonProperty("vehicle_interest") String vehicleInterest,
            @JsonProperty("trade_in") String tradeIn,
            @JsonProperty("down_payment") String downPayment,
            @JsonProperty("purchase_intent") String purchaseIntent,
            @JsonProperty("budget") String budget,
            String urgency) {
    }
}
