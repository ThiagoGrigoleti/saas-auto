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
    commission_table_id UUID,
    CONSTRAINT financing_audits_aud_pkey PRIMARY KEY (rev, id),
    CONSTRAINT financing_audits_aud_rev_fk FOREIGN KEY (rev) REFERENCES revinfo_custom(id),
    CONSTRAINT financing_audits_aud_status_check CHECK (status IN ('PENDING','CONCILIATED_OK','DIVERGENT'))
);
