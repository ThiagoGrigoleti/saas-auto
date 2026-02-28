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
    PRIMARY KEY (id),
    CONSTRAINT fk_commission_coefficients_table FOREIGN KEY (commission_table_id) REFERENCES commission_tables(id)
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
    commission_table_id UUID NOT NULL,
    applied_coefficient NUMERIC(10,6) NOT NULL,
    expected_commission NUMERIC(19,2) NOT NULL,
    received_commission NUMERIC(19,2),
    delta_amount NUMERIC(19,2),
    status VARCHAR(255) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_financing_audits_table FOREIGN KEY (commission_table_id) REFERENCES commission_tables(id)
);
