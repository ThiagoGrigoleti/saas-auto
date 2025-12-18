package com.vehicledealer.inventory.features.communication.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class EvolutionWebhookDTO {
    private String type;
    private DataDTO data;
    private String instance;
    private String apikey;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class DataDTO {
        @JsonProperty("key")
        private KeyDTO key;

        @JsonProperty("pushName")
        private String pushName;

        @JsonProperty("message")
        private MessageContentDTO message;

        @JsonProperty("messageType")
        private String messageType;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class KeyDTO {
        private String remoteJid;
        private boolean fromMe;
        private String id;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class MessageContentDTO {
        private String conversation;

        @JsonProperty("extendedTextMessage")
        private ExtendedTextMessageDTO extendedTextMessage;

        @JsonProperty("audioMessage")
        private AudioMessageDTO audioMessage;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ExtendedTextMessageDTO {
        private String text;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class AudioMessageDTO {
        private String url;
        private String mimetype;
        private Integer seconds;
        private Boolean ptt; // Push to talk (nota de voz)
    }
}
