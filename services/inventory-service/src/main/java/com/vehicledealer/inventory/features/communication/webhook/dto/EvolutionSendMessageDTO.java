package com.vehicledealer.inventory.features.communication.webhook.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EvolutionSendMessageDTO {

    @JsonProperty("number")
    private String number;

    @JsonProperty("options")
    private OptionsDTO options;

    @JsonProperty("textMessage")
    private TextMessageDTO textMessage;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OptionsDTO {
        private int delay;
        private String presence; // "composing"
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TextMessageDTO {
        private String text;
    }
}
