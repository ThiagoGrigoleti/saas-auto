package com.vehicledealer.auth.features.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record UserInviteRequestDTO(
        @NotBlank @Email String email,
        @NotBlank String role
) {}
