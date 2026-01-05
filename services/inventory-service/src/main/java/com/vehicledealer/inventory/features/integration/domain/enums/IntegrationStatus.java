package com.vehicledealer.inventory.features.integration.domain.enums;

public enum IntegrationStatus {
    PENDING, // Na fila para processar
    SYNCED, // Publicado com sucesso
    ERROR, // Falhou (pode tentar de novo ou não)
    DELETED // Removido do portal
}
