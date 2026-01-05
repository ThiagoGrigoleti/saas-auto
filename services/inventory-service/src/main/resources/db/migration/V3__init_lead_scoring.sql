CREATE TABLE IF NOT EXISTS leads (
    id UUID PRIMARY KEY,
    name VARCHAR(255),
    phone VARCHAR(50),
    email VARCHAR(255),
    remote_jid VARCHAR(255) UNIQUE NOT NULL,
    status VARCHAR(50),
    lead_temperature VARCHAR(50),
    lead_score INTEGER,
    lead_source VARCHAR(100),
    lead_type VARCHAR(50),
    behavioral_score INTEGER,
    profile_score INTEGER,
    matrix_quadrant VARCHAR(50),
    scoring_version INTEGER,
    last_interaction_at TIMESTAMP,
    created_at TIMESTAMP,
    updated_at TIMESTAMP
);

CREATE TABLE IF NOT EXISTS lead_interactions (
    id UUID PRIMARY KEY,
    lead_id UUID NOT NULL,
    remote_jid VARCHAR(255),
    type VARCHAR(50) NOT NULL,
    content TEXT,
    value DOUBLE PRECISION,
    score_impact INTEGER,
    metadata JSONB,
    created_at TIMESTAMP,
    CONSTRAINT fk_lead_interaction FOREIGN KEY (lead_id) REFERENCES leads(id) ON DELETE CASCADE
);

-- Performance Indices for Lead Scoring Engine
CREATE INDEX IF NOT EXISTS idx_interaction_lead_id ON lead_interactions(lead_id);
CREATE INDEX IF NOT EXISTS idx_interaction_created_at ON lead_interactions(created_at);
CREATE INDEX IF NOT EXISTS idx_lead_remote_jid ON leads(remote_jid);
CREATE INDEX IF NOT EXISTS idx_lead_created_at ON leads(created_at);
