create table if not exists position_context
(
    position_id uuid not null primary key,
    order_id uuid not null,
    order_business_id varchar not null,
    control_office varchar not null,
    creation_date timestamp
);

alter table material_exam add column if not exists position_context_id uuid;
alter table formal_exam add column if not exists position_context_id uuid;
alter table validation add column if not exists position_context_id uuid;
alter table complaint add column if not exists position_context_id uuid;