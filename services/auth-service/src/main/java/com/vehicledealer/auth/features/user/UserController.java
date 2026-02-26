package com.vehicledealer.auth.features.user;

import com.vehicledealer.auth.features.user.dto.UserInviteRequestDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/invite")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<Map<String, String>> invite(
            @Valid @RequestBody UserInviteRequestDTO request,
            JwtAuthenticationToken authentication) {

        String tenantId = authentication.getToken().getClaimAsString("tenant_id");
        String temporaryPassword = userService.inviteUser(request, tenantId);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of(
                        "email", request.email(),
                        "temporaryPassword", temporaryPassword
                ));
    }
}
