create table notifications (
    id uuid primary key,
    user_id uuid not null references users (id) on delete cascade,
    brand_id uuid not null references brands (id) on delete cascade,
    message text not null,
    link text not null,
    read_at timestamptz,
    created_at timestamptz not null
);
create index notifications_user_created_idx on notifications (user_id, created_at desc);
