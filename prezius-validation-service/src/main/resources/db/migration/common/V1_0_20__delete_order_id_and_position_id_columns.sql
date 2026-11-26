alter table material_exam drop column if exists order_id;
alter table material_exam drop column if exists order_business_id;
alter table material_exam drop column if exists position_id;

alter table formal_exam drop column if exists order_id;
alter table formal_exam drop column if exists order_business_id;
alter table formal_exam drop column if exists position_id;

alter table validation drop column if exists order_id;
alter table validation drop column if exists order_business_id;
alter table validation drop column if exists position_id;

alter table complaint drop column if exists order_id;
alter table complaint drop column if exists order_business_id;
alter table complaint drop column if exists position_id;