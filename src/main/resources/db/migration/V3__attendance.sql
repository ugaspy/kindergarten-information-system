create table attendance_records (
    id bigserial primary key,
    child_id bigint not null references children(id) on delete cascade,
    attendance_date date not null,
    status varchar(20) not null check (status in ('PRESENT', 'ABSENT', 'SICK', 'VACATION')),
    note varchar(300),
    constraint uq_attendance_child_date unique (child_id, attendance_date)
);

create index idx_attendance_date on attendance_records (attendance_date);
