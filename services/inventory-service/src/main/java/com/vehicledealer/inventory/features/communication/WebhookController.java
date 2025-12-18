package com.vehicledealer.inventory.features.communication;

import com.vehicledealer.inventory.features.communication.dto.EvolutionWebhookDTO;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/webhooks/evolution")
@RequiredArgsConstructor
public class WebhookController {

    private final Logger logger = LoggerFactory.getLogger(WebhookController.class);
    private final AudioIntelligenceService audioService;
    private final LeadIntelligenceService leadService;
    private final LeadInteractionRepository interactionRepository;

    @PostMapping("/messages")
    public ResponseEntity<Void> receiveMessage(@RequestBody EvolutionWebhookDTO webhook) {
        logger.debug("Received webhook: {}", webhook);

        if (webhook.getData() == null || webhook.getData().getMessage() == null) {
            return ResponseEntity.ok().build();
        }

        var message = webhook.getData().getMessage();
        var key = webhook.getData().getKey();

        // Skip messages sent by me
        if (key.isFromMe()) {
            return ResponseEntity.ok().build();
        }

        String content = null;
        LeadInteraction.MessageType type = LeadInteraction.MessageType.TEXT;

        // 1. Handle Audio
        if (message.getAudioMessage() != null) {
            logger.info("Audio received from {}", key.getRemoteJid());
            type = LeadInteraction.MessageType.AUDIO;
            // Ensure URL exists (Evolution v2 sometimes gives base64, usually URL)
            String audioUrl = message.getAudioMessage().getUrl();
            if (audioUrl != null) {
                content = audioService.transcribeAudioUrl(audioUrl);
                logger.info("Transcribed audio: {}", content);
            }
        }
        // 2. Handle Text
        else if (message.getConversation() != null || message.getExtendedTextMessage() != null) {
            content = message.getConversation() != null ? message.getConversation()
                    : message.getExtendedTextMessage().getText();
            logger.info("Text received from {}: {}", key.getRemoteJid(), content);
        }

        // 3. Process Intelligence & Persist
        if (content != null && !content.isEmpty()) {
            var analysis = leadService.analyzeText(content);

            var interaction = LeadInteraction.builder()
                    .remoteJid(key.getRemoteJid())
                    .rawMessage(content)
                    .type(type)
                    .interestVehicle(analysis.vehicleInterest())
                    .tradeInVehicle(analysis.tradeIn())
                    .downPayment(analysis.downPayment())
                    .urgency(analysis.urgency())
                    .build();

            interactionRepository.save(interaction);
            logger.info("Interaction saved for {}", key.getRemoteJid());
        }

        return ResponseEntity.ok().build();
    }
}
