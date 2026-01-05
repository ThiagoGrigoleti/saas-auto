package com.vehicledealer.inventory.features.communication.intelligence;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Service
public class LeadIntelligenceService {

    private final Logger logger = LoggerFactory.getLogger(LeadIntelligenceService.class);
    private final RestClient restClient;
    private final String groqApiKey;
    private final ObjectMapper objectMapper;

    private static final String SYSTEM_PROMPT = """
            You are an AI assistant for a Car Dealership in Brazil.
            Analyze the following cliente message (which may be a transcription).
            Extract key information into a JSON format.
            Keys to extract:
            - vehicle_interest: The car the client wants to buy (e.g., 'Honda Civic 2020').
            - trade_in: The car the client wants to trade (e.g., 'Gol 2015').
            - down_payment: Amount offered as down payment.
            - urgency: HIGH, MEDIUM, or LOW based on tone.

            If information is missing, use null.
            Return ONLY the JSON. No markdown formatting.
            """;

    public LeadIntelligenceService(
            RestClient.Builder restClientBuilder,
            @Value("${groq.api.key:GROQ_API_KEY}") String groqApiKey,
            ObjectMapper objectMapper) {
        this.restClient = restClientBuilder.build();
        this.groqApiKey = groqApiKey;
        this.objectMapper = objectMapper;
    }

    public LeadAnalysisDTO analyzeText(String text) {
        logger.info("Analyzing text for lead intelligence...");

        try {
            var payload = Map.of(
                    "model", "llama3-8b-8192", // Rápido e capaz para extração
                    "messages", List.of(
                            Map.of("role", "system", "content", SYSTEM_PROMPT),
                            Map.of("role", "user", "content", text)),
                    "response_format", Map.of("type", "json_object"));

            var response = restClient.post()
                    .uri("https://api.groq.com/openai/v1/chat/completions")
                    .header("Authorization", "Bearer " + groqApiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(payload)
                    .retrieve()
                    .body(GroqChatResponse.class);

            if (response != null && !response.choices().isEmpty()) {
                String jsonContent = response.choices().get(0).message().content();
                return objectMapper.readValue(jsonContent, LeadAnalysisDTO.class);
            }

        } catch (Exception e) {
            logger.error("Lead analysis failed", e);
        }
        return new LeadAnalysisDTO(null, null, null, "UNKNOWN");
    }

    // DTOs
    @JsonIgnoreProperties(ignoreUnknown = true)
    record GroqChatResponse(List<Choice> choices) {
        @JsonIgnoreProperties(ignoreUnknown = true)
        record Choice(Message message) {
            @JsonIgnoreProperties(ignoreUnknown = true)
            record Message(String content) {
            }
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record LeadAnalysisDTO(
            @JsonProperty("vehicle_interest") String vehicleInterest,
            @JsonProperty("trade_in") String tradeIn,
            @JsonProperty("down_payment") String downPayment,
            String urgency) {
    }
}
