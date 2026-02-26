package com.vehicledealer.auth.features.onboarding;

import com.vehicledealer.auth.domain.User;
import com.vehicledealer.auth.features.onboarding.dto.TenantRegistrationRequestDTO;
import com.vehicledealer.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TenantRegistrationService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public String register(TenantRegistrationRequestDTO request) {
        if (userRepository.existsByEmail(request.adminEmail())) {
            throw new IllegalArgumentException("Email already registered: " + request.adminEmail());
        }

        String tenantId = UUID.randomUUID().toString();

        User admin = User.builder()
                .email(request.adminEmail())
                .password(passwordEncoder.encode(request.adminPassword()))
                .role("ROLE_ADMIN")
                .tenantId(tenantId)
                .enabled(true)
                .build();

        userRepository.save(admin);

        return tenantId;
    }
}
