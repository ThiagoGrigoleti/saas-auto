package com.vehicledealer.inventory.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class IntegrationConfig {

    @Bean
    public RestClient chavesNaMaoRestClient(
            RestClient.Builder builder,
            @Value("${integration.chaves-na-mao.url}") String baseUrl,
            @Value("${integration.chaves-na-mao.token}") String token) {

        return builder
                .baseUrl(baseUrl)
                .defaultHeader("Authorization", "Bearer " + token)
                .build();
    }
}
