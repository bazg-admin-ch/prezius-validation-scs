ALTER TABLE complaint ADD COLUMN IF NOT EXISTS order_business_id VARCHAR(21);
ALTER TABLE formal_exam ADD COLUMN IF NOT EXISTS order_business_id VARCHAR(21);
ALTER TABLE material_exam ADD COLUMN IF NOT EXISTS order_business_id VARCHAR(21);
ALTER TABLE validation ADD COLUMN IF NOT EXISTS order_business_id VARCHAR(21);