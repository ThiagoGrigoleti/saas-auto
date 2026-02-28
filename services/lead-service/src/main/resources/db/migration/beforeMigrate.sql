-- beforeMigrate callback: Recreate tables if they were dropped but Flyway history survived.
-- This runs BEFORE any versioned migration, ensuring tables exist for ALTER statements.
-- All statements use IF NOT EXISTS for idempotency (safe to run every time).

CREATE TABLE IF NOT EXISTS leads (
    id VARCHAR(255) NOT NULL,
    tenant_id VARCHAR(255) NOT NULL,
    first_name VARCHAR(255) NOT NULL,
    last_name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL,
    phone VARCHAR(255) NOT NULL,
    alternative_phone VARCHAR(255),
    status VARCHAR(255),
    source VARCHAR(255),
    notes TEXT,
    interested_vehicle_type VARCHAR(255),
    budget_min NUMERIC(38,2),
    budget_max NUMERIC(38,2),
    financing_needed BOOLEAN,
    score INTEGER,
    qualification VARCHAR(255),
    temperature VARCHAR(255),
    assigned_to_id VARCHAR(255),
    vehicle_id VARCHAR(255),
    last_contact_date TIMESTAMP,
    next_followup_date TIMESTAMP,
    conversion_date TIMESTAMP,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    created_by VARCHAR(255),
    updated_by VARCHAR(255),
    version BIGINT,
    PRIMARY KEY (id),
    CONSTRAINT uk_leads_email UNIQUE (email)
);

CREATE TABLE IF NOT EXISTS lead_tags (
    lead_id VARCHAR(255) NOT NULL,
    tag VARCHAR(255),
    CONSTRAINT fk_lead_tags_lead FOREIGN KEY (lead_id) REFERENCES leads(id)
);

CREATE INDEX IF NOT EXISTS idx_lead_status ON leads(status);
CREATE INDEX IF NOT EXISTS idx_lead_created_at ON leads(created_at);
CREATE INDEX IF NOT EXISTS idx_lead_assigned_to ON leads(assigned_to_id);
