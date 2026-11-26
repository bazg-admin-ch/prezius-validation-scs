CREATE TABLE prezius_complaint (
    id uuid not null primary key,
    order_id varchar(21) not null,
    position_id uuid not null unique,
    immediate_compliance boolean,
    contested_batch_count integer,
    contested_piece_count integer
)

