ALTER TABLE commission_coefficients 
ADD COLUMN client_factor DECIMAL(10,8) DEFAULT 0;

ALTER TABLE commission_tables 
ADD COLUMN default_bank_fee DECIMAL(10,2) DEFAULT 0;

-- Enterprise Safety: Prevent Future Zero Factors
ALTER TABLE commission_coefficients 
ADD CONSTRAINT check_client_factor_positive CHECK (client_factor >= 0);
