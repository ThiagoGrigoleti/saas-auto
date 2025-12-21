package com.vehicledealer.inventory.security.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.vehicledealer.commonsecurity.JwtAuthenticationFilter;
import com.vehicledealer.commonsecurity.JwtSecurityConfig;
import com.vehicledealer.inventory.security.ratelimit.RateLimitingFilter;
import com.vehicledealer.inventory.security.tenant.TenantFilter;

import lombok.RequiredArgsConstructor;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
@RequiredArgsConstructor
@Import(JwtSecurityConfig.class) // Import the Lib Configuration (Beans) from common-security
// Note: Ensure 'libs/common-security' is built and indexed if imports appear
// red in IDE.
public class SecurityConfig {

        private final JwtAuthenticationFilter jwtAuthenticationFilter;
        private final TenantFilter tenantFilter;
        private final RateLimitingFilter rateLimitingFilter;

        @Bean
        public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
                return http
                                .csrf(csrf -> csrf.disable())
                                .sessionManagement(session -> session
                                                .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                                .exceptionHandling(exceptions -> exceptions
                                                .authenticationEntryPoint(new CustomAuthenticationEntryPoint())
                                                .accessDeniedHandler(new CustomAccessDeniedHandler()))
                                .authorizeHttpRequests(auth -> auth
                                                .requestMatchers("/actuator/health", "/actuator/info").permitAll() // Public
                                                                                                                   // health
                                                                                                                   // check
                                                .requestMatchers("/actuator/**").hasRole("ADMIN") // Secure other
                                                                                                  // actuator endpoints
                                                .requestMatchers("/v3/api-docs/**", "/swagger-ui/**").permitAll()
                                                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                                                .anyRequest().authenticated())
                                // Filter Order: RateLimit -> Tenant -> JWT -> Spring Security
                                .addFilterBefore(rateLimitingFilter, UsernamePasswordAuthenticationFilter.class)
                                .addFilterAfter(tenantFilter, RateLimitingFilter.class)
                                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                                .build();
        }
}
