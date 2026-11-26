UPDATE complaint
SET order_business_id = order_id;
UPDATE formal_exam
SET order_business_id = order_id;
UPDATE material_exam
SET order_business_id = order_id;
UPDATE validation
SET order_business_id = order_id;
ALTER TABLE complaint ALTER COLUMN order_id DROP NOT NULL;
ALTER TABLE formal_exam ALTER COLUMN order_id DROP NOT NULL;
ALTER TABLE material_exam ALTER COLUMN order_id DROP NOT NULL;
ALTER TABLE validation ALTER COLUMN order_id DROP NOT NULL;