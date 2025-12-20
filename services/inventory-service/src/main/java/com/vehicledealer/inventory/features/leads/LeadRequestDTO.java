package com.vehicledealer.inventory.features.leads;

import com.vehicledealer.inventory.features.leads.Lead.LeadStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LeadRequestDTO {

    @NotBlank(message = "Name is required")
    private String name;

    @NotBlank(message = "Phone is required")
    private String phone;

    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "Remote JID (WhatsApp ID) is required")
    private String remoteJid;

    private String leadSource;
    private String leadType;

    // Status pode ser nulo na criação (default NEW)
    private LeadStatus status;
}
