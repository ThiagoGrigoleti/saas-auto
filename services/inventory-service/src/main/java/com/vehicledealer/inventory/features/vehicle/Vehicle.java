package com.vehicledealer.inventory.features.vehicle;

import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Type;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "vehicles")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class Vehicle {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    // --- Informações Básicas ---
    @Column(nullable = false)
    private String make;

    @Column(nullable = false)
    private String model;

    private String version;

    @Column(name = "manufacturing_year", nullable = false)
    private Integer manufacturingYear;

    @Column(name = "model_year", nullable = false)
    private Integer modelYear;

    private String color;
    private String fuelType;
    private String transmission;
    private Integer mileage;

    @Column(unique = true)
    private String plate;

    @Column(unique = true)
    private String chassis;

    // --- Inteligência Financeira (Velocidade/ROI) ---

    @Column(nullable = false)
    private BigDecimal price; // Preço de Varejo (Preço de Mercado)

    @Column(name = "acquisition_cost")
    private BigDecimal acquisitionCost; // Custo de Compra

    @Column(name = "estimated_recon_cost")
    private BigDecimal estimatedReconCost; // Orçamento de Preparação

    @Column(name = "real_recon_cost")
    private BigDecimal realReconCost; // Custo Real de Preparação (Feed da Preparação)

    @Column(name = "acquisition_date")
    private LocalDate acquisitionDate; // "Início do Risco" - Cronômetro de Custo de Estoque

    @Column(name = "target_sale_date")
    private LocalDate targetSaleDate; // Meta de Velocidade (ex: Aquisição + 45 dias)

    // --- Inteligência de Mercado (Gestão de Variáveis) ---

    @Enumerated(EnumType.STRING)
    @Column(name = "inventory_classification")
    private InventoryClassification classification; // PLATINUM, GOLD, SILVER, BRONZE

    @Column(name = "market_days_supply")
    private Integer marketDaysSupply; // MDS (ex: 40 dias)

    @Column(name = "market_average_price")
    private BigDecimal marketAveragePrice; // Contexto para precificação

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VehicleStatus status;

    // --- Integração ---
    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, Object> integrationData = new HashMap<>();

    @CreatedDate
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;

    public enum VehicleStatus {
        AVAILABLE,
        RESERVED,
        SOLD,
        MAINTENANCE,
        IN_TRANSIT
    }

    public enum InventoryClassification {
        PLATINUM, // Alta Demanda, Alto Lucro (Manter Preço)
        GOLD, // Equilibrado
        SILVER, // Volume
        BRONZE, // Problemático (Sair rápido)
        SCRAP // Atacado/Leilão
    }
}
