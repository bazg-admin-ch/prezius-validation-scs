ALTER TABLE material_exam ADD IF NOT EXISTS certificate_required_by_system boolean not null default false;
ALTER TABLE validation ADD IF NOT EXISTS certificate_required boolean not null default false;
ALTER TABLE validation ADD IF NOT EXISTS certificate_uploaded boolean not null default false;

