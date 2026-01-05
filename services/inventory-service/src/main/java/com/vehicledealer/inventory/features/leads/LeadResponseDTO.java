package com.vehicledealer.inventory.features.leads;

import com.vehicledealer.inventory.features.leads.Lead.LeadStatus;
import com.vehicledealer.inventory.features.leads.Lead.LeadTemperature;
import com.vehicledealer.inventory.features.leads.Lead.MatrixQuadrant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LeadResponseDTO {
    private UUID id;
    private String name;
    private String phone;
    private String email;
    private String remoteJid;
    private LeadStatus status;
    private LeadTemperature leadTemperature;

    // Scoring / Intelligence
    private Integer behavioralScore;
    private Integer profileScore;
    private MatrixQuadrant matrixQuadrant;
    private LocalDateTime lastInteractionAt;

    // Explainable AI
    private List<String> scoreReasons;

    private Integer leadScore; // Legacy or Combined score
    private String leadSource;
    private String leadType;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
