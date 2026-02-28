package com.vehicledealer.auth.features.onboarding;

import com.vehicledealer.auth.features.onboarding.dto.TenantRegistrationRequestDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/public/tenants")
@RequiredArgsConstructor
public class TenantRegistrationController {

    private final TenantRegistrationService registrationService;

    @PostMapping
    public ResponseEntity<Map<String, String>> register(@Valid @RequestBody TenantRegistrationRequestDTO request) {
        String tenantId = registrationService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("tenantId", tenantId));
    }
}
