UPDATE complaint SET order_id = NULL;
UPDATE formal_exam SET order_id = NULL;
UPDATE material_exam SET order_id = NULL;
UPDATE validation SET order_id = NULL;
ALTER TABLE complaint ALTER COLUMN order_id TYPE UUID USING NULL;
ALTER TABLE formal_exam ALTER COLUMN order_id TYPE UUID USING NULL;
ALTER TABLE material_exam ALTER COLUMN order_id TYPE UUID USING NULL;
ALTER TABLE validation ALTER COLUMN order_id TYPE UUID USING NULL;