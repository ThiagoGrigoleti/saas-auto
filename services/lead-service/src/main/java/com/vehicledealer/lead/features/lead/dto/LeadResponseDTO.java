package com.vehicledealer.lead.features.lead.dto;

import com.vehicledealer.lead.features.lead.Lead;

import com.vehicledealer.lead.features.lead.Lead.LeadQualification;
import com.vehicledealer.lead.features.lead.Lead.LeadSource;
import com.vehicledealer.lead.features.lead.Lead.LeadStatus;
import com.vehicledealer.lead.features.integration.dto.VehicleSimpleDTO;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Set;

@Builder
public record LeadResponseDTO(
    String id,
    String tenantId,
    String firstName,
    String lastName,
    String email,
    String phone,
    String alternativePhone,
    LeadStatus status,
    LeadSource source,
    String notes,
    String interestedVehicleType,
    BigDecimal budgetMin,
    BigDecimal budgetMax,
    Boolean financingNeeded,
    Integer score,
    LeadQualification qualification,
    String assignedToId,
    String vehicleId,
    String vehicleMake,
    String vehicleModel,
    BigDecimal vehiclePrice,
    LocalDateTime lastContactDate,
    LocalDateTime nextFollowupDate,
    LocalDateTime conversionDate,
    Set<String> tags,
    LocalDateTime createdAt,
    LocalDateTime updatedAt,
    String createdBy,
    String updatedBy
) {
    public static LeadResponseDTO fromEntity(Lead lead) {
        return fromEntity(lead, null);
    }

    public static LeadResponseDTO fromEntity(Lead lead, VehicleSimpleDTO vehicle) {
        var builder = LeadResponseDTO.builder()
            .id(lead.getId())
            .tenantId(lead.getTenantId())
            .firstName(lead.getFirstName())
            .lastName(lead.getLastName())
            .email(lead.getEmail())
            .phone(lead.getPhone())
            .alternativePhone(lead.getAlternativePhone())
            .status(lead.getStatus())
            .source(lead.getSource())
            .notes(lead.getNotes())
            .interestedVehicleType(lead.getInterestedVehicleType())
            .budgetMin(lead.getBudgetMin())
            .budgetMax(lead.getBudgetMax())
            .financingNeeded(lead.getFinancingNeeded())
            .score(lead.getScore())
            .qualification(lead.getQualification())
            .assignedToId(lead.getAssignedToId())
            .vehicleId(lead.getVehicleId())
            .lastContactDate(lead.getLastContactDate())
            .nextFollowupDate(lead.getNextFollowupDate())
            .conversionDate(lead.getConversionDate())
            .tags(lead.getTags() != null ? new LinkedHashSet<>(lead.getTags()) : Set.of())
            .createdAt(lead.getCreatedAt())
            .updatedAt(lead.getUpdatedAt())
            .createdBy(lead.getCreatedBy())
            .updatedBy(lead.getUpdatedBy());

        if (vehicle != null) {
            builder.vehicleMake(vehicle.make())
                   .vehicleModel(vehicle.model())
                   .vehiclePrice(vehicle.price());
        }

        return builder.build();
    }
}
