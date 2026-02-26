package com.vehicledealer.inventory.features.integration.messaging;

import com.vehicledealer.inventory.features.integration.domain.VehicleIntegration;
import com.vehicledealer.inventory.features.integration.domain.enums.IntegrationPortal;
import com.vehicledealer.inventory.features.integration.domain.enums.IntegrationStatus;
import com.vehicledealer.inventory.features.integration.repository.VehicleIntegrationRepository;
import com.vehicledealer.inventory.features.vehicle.Vehicle;
import com.vehicledealer.inventory.features.vehicle.VehicleRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;
import java.util.UUID;

@Component
@Slf4j
public class ChavesNaMaoPublisher {

    private final VehicleRepository vehicleRepository;
    private final VehicleIntegrationRepository integrationRepository;
    private final RestClient restClient;

    public ChavesNaMaoPublisher(
            VehicleRepository vehicleRepository,
            VehicleIntegrationRepository integrationRepository,
            @Qualifier("chavesNaMaoRestClient") RestClient restClient) {
        this.vehicleRepository = vehicleRepository;
        this.integrationRepository = integrationRepository;
        this.restClient = restClient;
    }

    @CircuitBreaker(name = "chavesNaMao", fallbackMethod = "publishFallback")
    @Retry(name = "chavesNaMao")
    public void publish(UUID vehicleId) {
        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new IllegalArgumentException("Vehicle not found: " + vehicleId));

        Map<String, Object> body = Map.of(
                "make", vehicle.getMake(),
                "model", vehicle.getModel(),
                "year", vehicle.getModelYear(),
                "price", vehicle.getPrice(),
                "mileage", vehicle.getMileage() != null ? vehicle.getMileage() : 0
        );

        restClient.post()
                .uri("/vehicles")
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .toBodilessEntity();

        VehicleIntegration integration = integrationRepository
                .findByVehicleIdAndPortal(vehicleId, IntegrationPortal.CHAVES_NA_MAO)
                .orElse(VehicleIntegration.builder()
                        .vehicle(vehicle)
                        .portal(IntegrationPortal.CHAVES_NA_MAO)
                        .status(IntegrationStatus.PENDING)
                        .build());

        integration.markAsSynced("CNM-" + vehicleId.toString().substring(0, 8));
        integrationRepository.save(integration);

        log.info("Vehicle published to Chaves Na Mao: {}", vehicleId);
    }

    @SuppressWarnings("unused")
    private void publishFallback(UUID vehicleId, Throwable throwable) {
        log.warn("Circuit breaker activated for Chaves Na Mao, vehicle={}, reason={}",
                vehicleId, throwable.getMessage());

        vehicleRepository.findById(vehicleId).ifPresent(vehicle -> {
            VehicleIntegration integration = integrationRepository
                    .findByVehicleIdAndPortal(vehicleId, IntegrationPortal.CHAVES_NA_MAO)
                    .orElse(VehicleIntegration.builder()
                            .vehicle(vehicle)
                            .portal(IntegrationPortal.CHAVES_NA_MAO)
                            .status(IntegrationStatus.PENDING)
                            .build());

            integration.markAsError(throwable.getMessage());
            integrationRepository.save(integration);
        });
    }
}
