create table app_users (
    id bigserial primary key,
    username varchar(60) not null,
    email varchar(160) not null,
    password_hash varchar(100) not null,
    full_name varchar(160) not null,
    role varchar(20) not null check (role in ('ADMIN', 'STAFF', 'PARENT')),
    enabled boolean not null default true
);

create unique index uq_app_users_username_lower on app_users (lower(username));
create unique index uq_app_users_email_lower on app_users (lower(email));
