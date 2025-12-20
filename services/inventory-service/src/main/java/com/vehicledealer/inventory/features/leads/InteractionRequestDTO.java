package com.vehicledealer.inventory.features.leads;

import com.vehicledealer.inventory.features.leads.LeadInteraction.InteractionType;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InteractionRequestDTO {

    @NotNull(message = "Lead ID is required")
    private UUID leadId;

    @NotNull(message = "Interaction Type is required")
    private InteractionType type;

    private Double value; // Ex: Seconds on site, Simulation amount

    private Map<String, Object> metadata; // Ex: {"vin": "ABC...", "bank": "Santander"}
}
