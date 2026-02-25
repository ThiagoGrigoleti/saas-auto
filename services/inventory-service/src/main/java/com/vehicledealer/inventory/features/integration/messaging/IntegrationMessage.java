package com.vehicledealer.inventory.features.integration.messaging;

import com.vehicledealer.inventory.features.integration.domain.enums.IntegrationPortal;
import java.util.UUID;

public record IntegrationMessage(UUID vehicleId, IntegrationPortal portal, String tenantId) {
}
