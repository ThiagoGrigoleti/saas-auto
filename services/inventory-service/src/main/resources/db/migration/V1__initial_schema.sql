-- Enable UUID extension
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- 1. Leads Table
CREATE TABLE IF NOT EXISTS leads (
    id UUID PRIMARY KEY,
    name VARCHAR(255),
    phone VARCHAR(255),
    email VARCHAR(255),
    status VARCHAR(50),
    lead_temperature VARCHAR(50),
    lead_score INTEGER,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    remote_jid VARCHAR(255) UNIQUE NOT NULL,
    lead_source VARCHAR(255),
    lead_type VARCHAR(255),
    behavioral_score INTEGER,
    profile_score INTEGER,
    matrix_quadrant VARCHAR(50),
    last_interaction_at TIMESTAMP,
    scoring_version INTEGER,
    tenant_id VARCHAR(255) NOT NULL
);

-- 2. Lead Interactions Table
CREATE TABLE IF NOT EXISTS lead_interactions (
    id UUID PRIMARY KEY,
    remote_jid VARCHAR(255) NOT NULL,
    type VARCHAR(50),
    content TEXT,
    metadata JSONB,
    value DOUBLE PRECISION,
    score_impact INTEGER,
    created_at TIMESTAMP,
    lead_id UUID REFERENCES leads(id)
);

-- 3. Vehicles Table
CREATE TABLE IF NOT EXISTS vehicles (
    id UUID PRIMARY KEY,
    make VARCHAR(255) NOT NULL,
    model VARCHAR(255) NOT NULL,
    version VARCHAR(255),
    manufacturing_year INTEGER NOT NULL,
    model_year INTEGER NOT NULL,
    color VARCHAR(255),
    fuel_type VARCHAR(255),
    transmission VARCHAR(255),
    mileage INTEGER,
    plate VARCHAR(255) UNIQUE,
    chassis VARCHAR(255) UNIQUE,
    price DECIMAL(19,2) NOT NULL,
    acquisition_cost DECIMAL(19,2),
    estimated_recon_cost DECIMAL(19,2),
    real_recon_cost DECIMAL(19,2),
    acquisition_date DATE,
    target_sale_date DATE,
    inventory_classification VARCHAR(50),
    market_days_supply INTEGER,
    market_average_price DECIMAL(19,2),
    status VARCHAR(50) NOT NULL,
    integration_data JSONB,
    created_at TIMESTAMP,
    updated_at TIMESTAMP
);

-- Indexes for performance and security (Tenant)
CREATE INDEX IF NOT EXISTS idx_leads_tenant ON leads(tenant_id);
