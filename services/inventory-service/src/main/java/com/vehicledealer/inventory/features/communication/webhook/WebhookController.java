package com.vehicledealer.inventory.features.communication.webhook;

import com.vehicledealer.inventory.config.RabbitMQConfig;
import com.vehicledealer.inventory.features.communication.webhook.dto.EvolutionWebhookDTO;
import com.vehicledealer.inventory.features.communication.intelligence.AudioIntelligenceService;
import com.vehicledealer.inventory.features.communication.intelligence.LeadIntelligenceService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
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
    private final RabbitTemplate rabbitTemplate;

    @PostMapping("/messages")
    public ResponseEntity<Void> receiveMessage(@RequestBody EvolutionWebhookDTO webhook) {
        logger.debug("Received webhook: {}", webhook);

        if (webhook.getData() == null || webhook.getData().getMessage() == null) {
            return ResponseEntity.ok().build();
        }

        var message = webhook.getData().getMessage();
        var key = webhook.getData().getKey();

        if (key.isFromMe()) {
            return ResponseEntity.ok().build();
        }

        String content = null;
        String messageFormat = "TEXT";

        if (message.getAudioMessage() != null) {
            logger.info("Audio received from {}", key.getRemoteJid());
            messageFormat = "AUDIO";

            String audioUrl = message.getAudioMessage().getUrl();
            if (audioUrl != null) {
                content = audioService.transcribeAudioUrl(audioUrl);
                logger.info("Transcribed audio: {}", content);
            }
        } else if (message.getConversation() != null || message.getExtendedTextMessage() != null) {
            content = message.getConversation() != null ? message.getConversation()
                    : message.getExtendedTextMessage().getText();
            logger.info("Text received from {}: {}", key.getRemoteJid(), content);
        }

        if (content != null && !content.isEmpty()) {
            var analysis = leadService.analyzeText(content);

            Map<String, Object> metadata = new HashMap<>();
            metadata.put("messageFormat", messageFormat);
            metadata.put("interestVehicle", analysis.vehicleInterest());
            metadata.put("tradeInVehicle", analysis.tradeIn());
            metadata.put("downPayment", analysis.downPayment());
            metadata.put("purchaseIntent", analysis.purchaseIntent());
            metadata.put("budget", analysis.budget());
            metadata.put("urgency", analysis.urgency());

            var event = new LeadMessageReceivedEvent(
                    key.getRemoteJid(),
                    webhook.getData().getPushName(),
                    content,
                    messageFormat,
                    metadata
            );

            rabbitTemplate.convertAndSend(RabbitMQConfig.QUEUE_LEAD, event);
            logger.info("LeadMessageReceivedEvent published for {}", key.getRemoteJid());
        }

        return ResponseEntity.ok().build();
    }
}
