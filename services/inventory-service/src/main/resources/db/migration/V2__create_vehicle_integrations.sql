CREATE TABLE IF NOT EXISTS vehicle_integrations (
    id UUID PRIMARY KEY,
    tenant_id VARCHAR(255) NOT NULL,
    vehicle_id UUID NOT NULL REFERENCES vehicles(id),
    portal VARCHAR(50) NOT NULL, -- CHAVES_NA_MAO, MERCADO_LIVRE
    external_id VARCHAR(255),    -- ID lá no portal
    status VARCHAR(50) NOT NULL, -- SYNCED, PENDING, ERROR
    error_message TEXT,
    last_sync_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT uk_vehicle_portal UNIQUE (vehicle_id, portal)
);

CREATE INDEX IF NOT EXISTS idx_integrations_status ON vehicle_integrations(status);
