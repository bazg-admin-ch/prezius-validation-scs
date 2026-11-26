ALTER TABLE complaint ADD COLUMN complaint_control_fee_hours varchar default '0.00';
ALTER TABLE complaint DROP COLUMN complaint_hours;
