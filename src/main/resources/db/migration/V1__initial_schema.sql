create table kindergarten_groups (
    id bigserial primary key,
    name varchar(80) not null unique,
    minimum_age integer not null check (minimum_age between 1 and 7),
    maximum_age integer not null check (maximum_age between minimum_age and 8),
    capacity integer not null check (capacity between 1 and 50)
);

create table children (
    id bigserial primary key,
    first_name varchar(80) not null,
    last_name varchar(80) not null,
    birth_date date not null,
    parent_full_name varchar(120) not null,
    parent_phone varchar(30) not null,
    group_id bigint references kindergarten_groups(id) on delete set null
);

create index idx_children_name on children (last_name, first_name);
create index idx_children_group on children (group_id);

