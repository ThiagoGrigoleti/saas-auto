ALTER TABLE financing_audits ADD COLUMN IF NOT EXISTS contract_reference VARCHAR(255);

ALTER TABLE financing_audits ALTER COLUMN commission_table_id DROP NOT NULL;

ALTER TABLE financing_audits ALTER COLUMN applied_coefficient DROP NOT NULL;
