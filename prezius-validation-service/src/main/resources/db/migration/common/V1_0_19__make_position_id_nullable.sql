alter table material_exam alter column position_id DROP NOT NULL;
alter table formal_exam alter column position_id DROP NOT NULL;
alter table validation alter column position_id DROP NOT NULL;
alter table complaint alter column position_id DROP NOT NULL;

create index if not exists index__position_context__order_business_id on position_context (order_business_id);
create index if not exists index__material_exam__position_context_id on material_exam (position_context_id);
create index if not exists index__formal_exam__position_context_id on formal_exam (position_context_id);
create index if not exists index__validation__position_context_id on validation (position_context_id);
create index if not exists index__complaint__position_context_id on complaint (position_context_id);