ALTER TABLE complaint ALTER COLUMN complaint_control_fee_hours DROP DEFAULT;

ALTER TABLE complaint ALTER COLUMN complaint_control_fee_hours TYPE NUMERIC(19, 2) USING complaint_control_fee_hours::DECIMAL(19,2);

ALTER TABLE complaint ALTER COLUMN complaint_control_fee_hours SET DEFAULT 0.0;