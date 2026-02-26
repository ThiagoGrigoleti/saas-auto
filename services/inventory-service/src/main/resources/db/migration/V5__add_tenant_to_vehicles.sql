ALTER TABLE vehicles ADD COLUMN IF NOT EXISTS tenant_id VARCHAR(255);
UPDATE vehicles SET tenant_id = 'default' WHERE tenant_id IS NULL;
ALTER TABLE vehicles ALTER COLUMN tenant_id SET NOT NULL;
CREATE INDEX IF NOT EXISTS idx_vehicles_tenant ON vehicles(tenant_id);
