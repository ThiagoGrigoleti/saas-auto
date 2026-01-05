package com.vehicledealer.lead.features.lead.dto;

import com.vehicledealer.lead.features.lead.Lead;
import com.vehicledealer.lead.features.lead.Lead.LeadQualification;
import com.vehicledealer.lead.features.lead.Lead.LeadSource;
import com.vehicledealer.lead.features.lead.Lead.LeadStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;

@Builder
public record LeadRequestDTO(
    @NotBlank(message = "First name is required")
    String firstName,
    
    @NotBlank(message = "Last name is required")
    String lastName,
    
    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
    String email,
    
    @NotBlank(message = "Phone number is required")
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
    LocalDateTime nextFollowupDate,
    Set<String> tags
) {
    public Lead toEntity(String tenantId) {
        return Lead.builder()
            .tenantId(tenantId)
            .firstName(firstName)
            .lastName(lastName)
            .email(email)
            .phone(phone)
            .alternativePhone(alternativePhone)
            .status(status != null ? status : LeadStatus.NEW)
            .source(source != null ? source : LeadSource.WEBSITE)
            .notes(notes)
            .interestedVehicleType(interestedVehicleType)
            .budgetMin(budgetMin)
            .budgetMax(budgetMax)
            .financingNeeded(financingNeeded != null ? financingNeeded : false)
            .score(score != null ? score : 0)
            .qualification(qualification != null ? qualification : LeadQualification.UNQUALIFIED)
            .assignedToId(assignedToId)
            .vehicleId(vehicleId)
            .nextFollowupDate(nextFollowupDate)
            .tags(tags)
            .build();
    }
}
