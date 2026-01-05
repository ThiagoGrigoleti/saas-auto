package com.vehicledealer.lead.features.lead.dto;


import com.vehicledealer.lead.features.lead.Lead.LeadQualification;
import com.vehicledealer.lead.features.lead.Lead.LeadSource;
import com.vehicledealer.lead.features.lead.Lead.LeadStatus;
import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record LeadFilterRequest(
    LeadStatus status,
    LeadSource source,
    LeadQualification qualification,
    String assignedToId,
    LocalDateTime createdFrom,
    LocalDateTime createdTo,
    String search
) {}
