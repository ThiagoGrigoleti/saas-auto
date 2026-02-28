package com.vehicledealer.auth.features.user;

import com.vehicledealer.auth.domain.User;
import com.vehicledealer.auth.features.email.EmailService;
import com.vehicledealer.auth.features.user.dto.UserInviteRequestDTO;
import com.vehicledealer.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    @Transactional
    public String inviteUser(UserInviteRequestDTO dto, String tenantId) {
        if (userRepository.existsByEmail(dto.email())) {
            throw new IllegalArgumentException("Email already registered: " + dto.email());
        }

        String temporaryPassword = UUID.randomUUID().toString().substring(0, 8);

        User user = User.builder()
                .email(dto.email())
                .password(passwordEncoder.encode(temporaryPassword))
                .role(dto.role())
                .tenantId(tenantId)
                .enabled(true)
                .build();

        userRepository.save(user);

        emailService.sendInviteEmail(dto.email(), temporaryPassword, tenantId);

        return temporaryPassword;
    }
}
