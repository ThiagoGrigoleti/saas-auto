package com.vehicledealer.commonsecurity;

import com.vehicledealer.core.context.TenantContext;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;

import java.util.Collection;
import java.util.Collections;
import org.springframework.lang.NonNull;

import java.util.Optional;

/**
 * Extracts Tenant ID from JWT Claims and populates TenantContext.
 * Also delegates authority extraction to default converter.
 */
public class JwtTenantConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    private final JwtGrantedAuthoritiesConverter defaultAuthoritiesConverter = new JwtGrantedAuthoritiesConverter();

    @Override
    public AbstractAuthenticationToken convert(@NonNull Jwt jwt) {
        // 1. Extract and Inject Tenant ID
        String tenantId = jwt.getClaimAsString("tenant_id");
        if (tenantId != null) {
            TenantContext.setTenantId(tenantId);
        }

        // 2. Extract Authorities (Roles/Scopes)
        return new JwtAuthenticationToken(jwt, defaultAuthoritiesConverter.convert(jwt));
    }
}
