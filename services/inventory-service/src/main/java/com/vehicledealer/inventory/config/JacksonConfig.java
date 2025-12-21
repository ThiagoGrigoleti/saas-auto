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

                .disable(MapperFeature.USE_BASE_TYPE_AS_DEFAULT_IMPL)

                .polymorphicTypeValidator(
                        BasicPolymorphicTypeValidator.builder()
                                .allowIfBaseType("com.vehicledealer")
                                .allowIfBaseType("java.util.ArrayList")
                                .allowIfBaseType("java.util.HashMap")
                                .build())

                .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, true)
                .addModule(new JavaTimeModule())
                .build();
    }
}
