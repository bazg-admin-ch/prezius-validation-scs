create table prezius_formal_exam
(
    id uuid not null primary key,
    order_id varchar(21) not null,
    batch_id uuid not null,
    position integer not null,
    status varchar not null,
    exam_count integer default 0,
    responsibility_mark varchar,
    creation_date timestamp,
    deletion_date timestamp
);

create table prezius_material_exam
(
    id uuid not null primary key,
    order_id varchar(21) not null,
    batch_id uuid not null,
    position integer not null,
    status varchar not null,
    screening_test_count integer default 0,
    analysis_count integer default 0,
    certificate_required boolean,
    creation_date timestamp,
    deletion_date timestamp
);

create table prezius_validation
(
    id uuid not null primary key,
    order_id varchar(21) not null,
    batch_id uuid not null,
    position integer not null,
    status varchar not null,
    control_sample_count integer default 0,
    creation_date timestamp,
    deletion_date timestamp
);