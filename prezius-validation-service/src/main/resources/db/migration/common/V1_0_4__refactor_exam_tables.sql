-- Formal exam
ALTER TABLE prezius_formal_exam RENAME COLUMN batch_id TO position_id;
ALTER TABLE prezius_formal_exam DROP COLUMN position;
ALTER TABLE prezius_formal_exam DROP COLUMN responsibility_mark;

-- Material exam
ALTER TABLE prezius_material_exam RENAME COLUMN batch_id TO position_id;
ALTER TABLE prezius_material_exam DROP COLUMN position;

-- Validation
ALTER TABLE prezius_validation RENAME COLUMN batch_id TO position_id;
ALTER TABLE prezius_validation DROP COLUMN position;

