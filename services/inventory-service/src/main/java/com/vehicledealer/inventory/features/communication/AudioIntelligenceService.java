package com.vehicledealer.inventory.features.communication;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;

@Service
public class AudioIntelligenceService {

    private final Logger logger = LoggerFactory.getLogger(AudioIntelligenceService.class);
    private final RestClient restClient;
    private final String groqApiKey;

    public AudioIntelligenceService(
            RestClient.Builder restClientBuilder,
            @Value("${groq.api.key:GROQ_API_KEY}") String groqApiKey) {
        this.restClient = restClientBuilder.build();
        this.groqApiKey = groqApiKey;
    }

    public String transcribeAudioUrl(String audioUrl) {
        logger.info("Starting transcription for URL: {}", audioUrl);
        try {
            // 1. Download Audio
            byte[] audioBytes = restClient.get()
                    .uri(audioUrl)
                    .retrieve()
                    .body(byte[].class);

            if (audioBytes == null || audioBytes.length == 0) {
                throw new IllegalArgumentException("Empty audio content");
            }

            // 2. Send to Groq Whisper
            // Note: In production, consider streaming or temp files to avoid memory issues
            // with large files
            // For WhatsApp audios (usually small OGGs), distinct bytes in memory is
            // acceptable.

            MultiValueMap<String, Object> parts = new LinkedMultiValueMap<>();
            parts.add("file", new ByteArrayResource(audioBytes) {
                @Override
                public String getFilename() {
                    return "audio.ogg"; // Groq handles OGG
                }
            });
            parts.add("model", "whisper-large-v3");

            var response = restClient.post()
                    .uri("https://api.groq.com/openai/v1/audio/transcriptions")
                    .header("Authorization", "Bearer " + groqApiKey)
                    .contentType(MediaType.MULTIPART_FORM_DATA)
                    .body(parts)
                    .retrieve()
                    .body(TranscriptionResponse.class);

            return response != null ? response.text() : "";

        } catch (Exception e) {
            logger.error("Transcription failed", e);
            return "[Error: Transcription failed]";
        }
    }

    public record TranscriptionResponse(String text) {
    }
}
