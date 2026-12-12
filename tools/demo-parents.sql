-- Optional local demo only. All people and contacts are fictional.
begin;

insert into kindergarten_groups (name, minimum_age, maximum_age, capacity)
values ('Ромашки (демо)', 3, 5, 20), ('Солнышко (демо)', 5, 7, 24)
on conflict (name) do nothing;

with demo(first_name, last_name, parent_name, phone, age, group_name) as (
    values ('Алиса', 'Ветрова', 'Марина Ветрова', '+70000001001', 4, 'Ромашки (демо)'),
           ('Михаил', 'Соколов', 'Андрей Соколов', '+70000001002', 6, 'Солнышко (демо)'),
           ('София', 'Лебедева', 'Ольга Лебедева', '+70000001003', 5, 'Солнышко (демо)')
)
insert into children (first_name, last_name, parent_full_name, parent_phone, birth_date, group_id)
select d.first_name, d.last_name, d.parent_name, d.phone,
       (current_date - make_interval(years => d.age, months => 2))::date, g.id
from demo d join kindergarten_groups g on g.name = d.group_name
where not exists (select 1 from children c where c.parent_phone = d.phone);

with demo(username, full_name, phone) as (
    values ('parent.demo.alisa', 'Марина Ветрова', '+70000001001'),
           ('parent.demo.mikhail', 'Андрей Соколов', '+70000001002'),
           ('parent.demo.sofia', 'Ольга Лебедева', '+70000001003')
)
insert into app_users (username, email, password_hash, full_name, role, child_id)
select d.username, d.username || '@example.test', '$2y$05$Odued7XJjG73W3S.L3oHTevuWOXAsfo5w4IdehsQem5Qj8N8WwSrW', d.full_name, 'PARENT', c.id
from demo d join children c on c.parent_phone = d.phone and c.parent_full_name = d.full_name
on conflict do nothing;

insert into attendance_records (child_id, attendance_date, status)
select distinct u.child_id, current_date - offsets.days,
       case when offsets.days = 2 and u.username = 'parent.demo.mikhail' then 'SICK'
            when offsets.days = 1 and u.username = 'parent.demo.sofia' then 'ABSENT'
            else 'PRESENT' end
from app_users u cross join (values (1), (2), (3)) offsets(days)
where u.role = 'PARENT' and u.username in ('parent.demo.alisa', 'parent.demo.mikhail', 'parent.demo.sofia')
  and u.child_id is not null
on conflict (child_id, attendance_date) do nothing;

commit;
