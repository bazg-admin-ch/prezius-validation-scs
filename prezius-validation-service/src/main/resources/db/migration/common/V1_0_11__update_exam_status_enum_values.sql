UPDATE formal_exam SET status = 'ONGOING' WHERE status = 'OUTGOING';
UPDATE formal_exam SET status = 'CONFORM' WHERE status = 'COMPLIANT';
UPDATE formal_exam SET status = 'NOT_CONFORM' WHERE status = 'NONCOMPLIANT';

UPDATE material_exam SET status = 'ONGOING' WHERE status = 'OUTGOING';
UPDATE material_exam SET status = 'CONFORM' WHERE status = 'COMPLIANT';
UPDATE material_exam SET status = 'NOT_CONFORM' WHERE status = 'NONCOMPLIANT';

UPDATE validation SET status = 'ONGOING' WHERE status = 'OUTGOING';
UPDATE validation SET status = 'CONFORM' WHERE status = 'COMPLIANT';
UPDATE validation SET status = 'NOT_CONFORM' WHERE status = 'NONCOMPLIANT';