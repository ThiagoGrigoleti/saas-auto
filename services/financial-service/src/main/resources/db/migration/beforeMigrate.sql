-- beforeMigrate callback: Recreate tables if they were dropped but Flyway history survived.
-- This runs BEFORE any versioned migration, ensuring tables exist for ALTER statements.
-- All statements use IF NOT EXISTS for idempotency (safe to run every time).

CREATE TABLE IF NOT EXISTS banks (
    id UUID NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP,
    version BIGINT,
    name VARCHAR(255) NOT NULL,
    febraban_code VARCHAR(255) NOT NULL,
    active BOOLEAN NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_banks_febraban_code UNIQUE (febraban_code)
);

CREATE TABLE IF NOT EXISTS commission_tables (
    id UUID NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP,
    version BIGINT,
    tenant_id VARCHAR(255) NOT NULL,
    bank_id UUID NOT NULL,
    valid_from DATE NOT NULL,
    valid_to DATE NOT NULL,
    active BOOLEAN NOT NULL,
    description VARCHAR(255),
    default_bank_fee DECIMAL(10,2) DEFAULT 0,
    PRIMARY KEY (id),
    CONSTRAINT fk_commission_tables_bank FOREIGN KEY (bank_id) REFERENCES banks(id)
);

CREATE TABLE IF NOT EXISTS commission_coefficients (
    id UUID NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP,
    version BIGINT,
    commission_table_id UUID NOT NULL,
    term_months INTEGER NOT NULL,
    coefficient NUMERIC(10,6) NOT NULL,
    client_factor DECIMAL(10,8) DEFAULT 0,
    PRIMARY KEY (id),
    CONSTRAINT fk_commission_coefficients_table FOREIGN KEY (commission_table_id) REFERENCES commission_tables(id),
    CONSTRAINT check_client_factor_positive CHECK (client_factor >= 0)
);

CREATE TABLE IF NOT EXISTS financing_audits (
    id UUID NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP,
    version BIGINT,
    tenant_id VARCHAR(255) NOT NULL,
    lead_id UUID,
    sale_date DATE NOT NULL,
    fin_amount NUMERIC(19,2) NOT NULL,
    fin_term INTEGER NOT NULL,
    commission_table_id UUID,
    applied_coefficient NUMERIC(10,6),
    expected_commission NUMERIC(19,2) NOT NULL,
    received_commission NUMERIC(19,2),
    delta_amount NUMERIC(19,2),
    status VARCHAR(255) NOT NULL,
    contract_reference VARCHAR(255),
    PRIMARY KEY (id),
    CONSTRAINT fk_financing_audits_table FOREIGN KEY (commission_table_id) REFERENCES commission_tables(id)
);

CREATE SEQUENCE IF NOT EXISTS revinfo_custom_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE IF NOT EXISTS revinfo_custom (
    id INTEGER NOT NULL,
    "timestamp" BIGINT NOT NULL,
    user_id VARCHAR(255),
    CONSTRAINT revinfo_custom_pkey PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS banks_aud (
    id UUID NOT NULL,
    rev INTEGER NOT NULL,
    revtype SMALLINT,
    active BOOLEAN,
    febraban_code VARCHAR(255),
    name VARCHAR(255),
    CONSTRAINT banks_aud_pkey PRIMARY KEY (rev, id),
    CONSTRAINT banks_aud_rev_fk FOREIGN KEY (rev) REFERENCES revinfo_custom(id)
);

CREATE TABLE IF NOT EXISTS commission_tables_aud (
    id UUID NOT NULL,
    rev INTEGER NOT NULL,
    revtype SMALLINT,
    active BOOLEAN,
    default_bank_fee NUMERIC(10,2),
    description VARCHAR(255),
    valid_from DATE,
    valid_to DATE,
    bank_id UUID,
    CONSTRAINT commission_tables_aud_pkey PRIMARY KEY (rev, id),
    CONSTRAINT commission_tables_aud_rev_fk FOREIGN KEY (rev) REFERENCES revinfo_custom(id)
);

CREATE TABLE IF NOT EXISTS commission_coefficients_aud (
    id UUID NOT NULL,
    rev INTEGER NOT NULL,
    revtype SMALLINT,
    client_factor NUMERIC(10,8),
    coefficient NUMERIC(10,6),
    term_months INTEGER,
    commission_table_id UUID,
    CONSTRAINT commission_coefficients_aud_pkey PRIMARY KEY (rev, id),
    CONSTRAINT commission_coefficients_aud_rev_fk FOREIGN KEY (rev) REFERENCES revinfo_custom(id)
);

CREATE TABLE IF NOT EXISTS financing_audits_aud (
    id UUID NOT NULL,
    rev INTEGER NOT NULL,
    revtype SMALLINT,
    applied_coefficient NUMERIC(10,6),
    contract_reference VARCHAR(255),
    delta_amount NUMERIC(19,2),
    expected_commission NUMERIC(19,2),
    fin_amount NUMERIC(19,2),
    lead_id UUID,
    received_commission NUMERIC(19,2),
    sale_date DATE,
    status VARCHAR(255),
    fin_term INTEGER,
    tenant_id VARCHAR(255),
    commission_table_id UUID,
    CONSTRAINT financing_audits_aud_pkey PRIMARY KEY (rev, id),
    CONSTRAINT financing_audits_aud_rev_fk FOREIGN KEY (rev) REFERENCES revinfo_custom(id),
    CONSTRAINT financing_audits_aud_status_check CHECK (status IN ('PENDING','CONCILIATED_OK','DIVERGENT'))
);
