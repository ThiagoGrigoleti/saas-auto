package com.vehicledealer.inventory.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.databind.jsontype.BasicPolymorphicTypeValidator;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

@Configuration
public class JacksonConfig {

    @Bean
    @Primary
    public ObjectMapper objectMapper() {
        return JsonMapper.builder()
                // 1. Block Default Typing (Root cause of RCE)
                .disable(MapperFeature.USE_BASE_TYPE_AS_DEFAULT_IMPL)

                // 2. Safe Polymorphism (if needed in future) - Whitelist approach
                .polymorphicTypeValidator(
                        BasicPolymorphicTypeValidator.builder()
                                .allowIfBaseType("com.vehicledealer") // Only trust our packages
                                .allowIfBaseType("java.util.ArrayList")
                                .allowIfBaseType("java.util.HashMap")
                                .build())

                // 3. Fail on unknown properties (Strict contract)
                .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, true)
                .addModule(new JavaTimeModule()) // Ensure Date/Time support works
                .build();
    }
}
