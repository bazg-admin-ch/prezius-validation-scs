ALTER TABLE complaint ADD IF NOT EXISTS modified_by_full_name varchar;
ALTER TABLE complaint ADD IF NOT EXISTS modified_by_preferred_username varchar;
ALTER TABLE complaint ADD IF NOT EXISTS modified_by_system boolean not null default false;
ALTER TABLE complaint ADD IF NOT EXISTS modified_at timestamp;

ALTER TABLE formal_exam ADD IF NOT EXISTS modified_by_full_name varchar;
ALTER TABLE formal_exam ADD IF NOT EXISTS modified_by_preferred_username varchar;
ALTER TABLE formal_exam ADD IF NOT EXISTS modified_by_system boolean not null default false;
ALTER TABLE formal_exam ADD IF NOT EXISTS modified_at timestamp;

ALTER TABLE material_exam ADD IF NOT EXISTS modified_by_full_name varchar;
ALTER TABLE material_exam ADD IF NOT EXISTS modified_by_preferred_username varchar;
ALTER TABLE material_exam ADD IF NOT EXISTS modified_by_system boolean not null default false;
ALTER TABLE material_exam ADD IF NOT EXISTS modified_at timestamp;

ALTER TABLE validation ADD IF NOT EXISTS modified_by_full_name varchar;
ALTER TABLE validation ADD IF NOT EXISTS modified_by_preferred_username varchar;
ALTER TABLE validation ADD IF NOT EXISTS modified_by_system boolean not null default false;
ALTER TABLE validation ADD IF NOT EXISTS modified_at timestamp;