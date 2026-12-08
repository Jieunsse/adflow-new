create table clients (
    id uuid primary key,
    team_id uuid not null references teams (id) on delete cascade,
    name text not null,
    created_at timestamptz not null default now()
);
create index clients_team_idx on clients (team_id);

insert into clients (id, team_id, name)
select gen_random_uuid(), team_id, '기존 고객사'
from brands group by team_id;

alter table brands add column client_id uuid;
alter table brands add column budget_cap_krw bigint;
update brands b set client_id = c.id from clients c where c.team_id = b.team_id;
alter table brands alter column client_id set not null;
alter table brands add constraint brands_client_id_fkey foreign key (client_id) references clients (id) on delete cascade;
create index brands_client_idx on brands (client_id);
alter table brands drop column team_id cascade;

create table brand_assignees (
    brand_id uuid not null references brands (id) on delete cascade,
    user_id uuid not null references users (id) on delete cascade,
    assigned_at timestamptz not null default now(),
    primary key (brand_id, user_id)
);
create index brand_assignees_user_idx on brand_assignees (user_id);

do $$ begin
    if exists (select 1 from meta_connections) then
        raise exception 'meta_connections contains team-level rows; migrate them to a brand before V4';
    end if;
end $$;
alter table meta_connections drop column team_id;
alter table meta_connections add column brand_id uuid not null references brands (id) on delete cascade;
alter table meta_connections add primary key (brand_id);
