package com.vehicledealer.lead.features.lead;

import java.util.Map;

public record LeadMessageReceivedEvent(
        String remoteJid,
        String pushName,
        String content,
        String messageFormat,
        Map<String, Object> metadata
) {
}
