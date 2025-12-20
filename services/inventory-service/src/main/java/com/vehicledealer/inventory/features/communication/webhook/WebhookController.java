package com.vehicledealer.inventory.features.communication.webhook;

import com.vehicledealer.inventory.features.communication.webhook.dto.EvolutionWebhookDTO;
import com.vehicledealer.inventory.features.communication.intelligence.AudioIntelligenceService;
import com.vehicledealer.inventory.features.communication.intelligence.LeadIntelligenceService;
import com.vehicledealer.inventory.features.leads.Lead;
import com.vehicledealer.inventory.features.leads.LeadInteraction;
import com.vehicledealer.inventory.features.leads.LeadInteractionRepository;
import com.vehicledealer.inventory.features.leads.LeadRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/webhooks/evolution")
@RequiredArgsConstructor
public class WebhookController {

    private final Logger logger = LoggerFactory.getLogger(WebhookController.class);
    private final AudioIntelligenceService audioService;
    private final LeadIntelligenceService leadService;
    private final LeadInteractionRepository interactionRepository;
    private final LeadRepository leadRepository;

    @PostMapping("/messages")
    public ResponseEntity<Void> receiveMessage(@RequestBody EvolutionWebhookDTO webhook) {
        logger.debug("Received webhook: {}", webhook);

        if (webhook.getData() == null || webhook.getData().getMessage() == null) {
            return ResponseEntity.ok().build();
        }

        var message = webhook.getData().getMessage();
        var key = webhook.getData().getKey();

        // Pular mensagens enviadas por mim
        if (key.isFromMe()) {
            return ResponseEntity.ok().build();
        }

        String content = null;
        String messageFormat = "TEXT";

        // 1. Tratar Áudio
        if (message.getAudioMessage() != null) {
            logger.info("Audio received from {}", key.getRemoteJid());
            messageFormat = "AUDIO";
            // Garantir que a URL existe (Evolution v2 às vezes fornece base64, geralmente
            // URL)
            String audioUrl = message.getAudioMessage().getUrl();
            if (audioUrl != null) {
                content = audioService.transcribeAudioUrl(audioUrl);
                logger.info("Transcribed audio: {}", content);
            }
        }
        // 2. Tratar Texto
        else if (message.getConversation() != null || message.getExtendedTextMessage() != null) {
            content = message.getConversation() != null ? message.getConversation()
                    : message.getExtendedTextMessage().getText();
            logger.info("Text received from {}: {}", key.getRemoteJid(), content);
        }

        // 3. Processar Inteligência e Persistir
        if (content != null && !content.isEmpty()) {
            var analysis = leadService.analyzeText(content);

            // Find or update Lead
            Lead lead = leadRepository.findByRemoteJid(key.getRemoteJid())
                    .orElseGet(() -> {
                        var newLead = Lead.builder()
                                .remoteJid(key.getRemoteJid())
                                .status(Lead.LeadStatus.NEW)
                                .leadTemperature(Lead.LeadTemperature.COLD)
                                .leadScore(0)
                                .name(key.getRemoteJid()) // Fallback name
                                .build();
                        return leadRepository.save(newLead);
                    });

            Map<String, Object> metadata = new HashMap<>();
            metadata.put("messageFormat", messageFormat);
            metadata.put("interestVehicle", analysis.vehicleInterest());
            metadata.put("tradeInVehicle", analysis.tradeIn());
            metadata.put("downPayment", analysis.downPayment());
            metadata.put("urgency", analysis.urgency());

            var interaction = LeadInteraction.builder()
                    .remoteJid(key.getRemoteJid())
                    .content(content)
                    .type(LeadInteraction.InteractionType.WHATSAPP_MESSAGE)
                    .metadata(metadata)
                    .lead(lead)
                    .build();

            interactionRepository.save(interaction);
            logger.info("Interaction saved for {}", key.getRemoteJid());
        }

        return ResponseEntity.ok().build();
    }
}
