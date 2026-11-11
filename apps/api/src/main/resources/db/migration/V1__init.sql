-- 첫 데이터 모델. docs/03-architecture.md 5장.
-- 배포 전까지는 이 파일을 직접 고쳐도 된다. 배포 후에는 새 버전 파일만 추가한다.

create table users (
    id           uuid primary key,
    display_name text        not null,
    email        text unique,
    guest        boolean     not null default false,
    created_at   timestamptz not null default now()
);

create table workspaces (
    id         uuid primary key,
    name       text        not null,
    demo       boolean     not null default false,
    created_at timestamptz not null default now()
);

create table memberships (
    workspace_id uuid not null references workspaces (id) on delete cascade,
    user_id      uuid not null references users (id) on delete cascade,
    role         text not null check (role in ('ADMIN', 'MEMBER')),
    primary key (workspace_id, user_id)
);

create table meta_connections (
    workspace_id    uuid primary key references workspaces (id) on delete cascade,
    access_token    text        not null, -- 암호화해서 저장한다
    ad_account_id   text        not null,
    sandbox         boolean     not null default false,
    connected_at    timestamptz not null default now()
);

create table brands (
    id              uuid primary key,
    workspace_id    uuid        not null references workspaces (id) on delete cascade,
    name            text        not null,
    tone            text,
    target_audience text,
    created_at      timestamptz not null default now()
);

create table products (
    id         uuid primary key,
    brand_id   uuid        not null references brands (id) on delete cascade,
    name       text        not null,
    price_krw  bigint,
    features   text,
    source_url text,
    image_url  text,
    created_at timestamptz not null default now()
);

create table experiments (
    id                   uuid primary key,
    brand_id             uuid        not null references brands (id) on delete cascade,
    product_id           uuid        not null references products (id),
    question             text        not null,
    lever                text        not null,
    goal                 text        not null check (goal in ('AWARENESS', 'TRAFFIC', 'PURCHASE')),
    daily_budget_krw     bigint      not null check (daily_budget_krw > 0),
    duration_days        int         not null check (duration_days > 0),
    status               text        not null check (status in ('DRAFT', 'LAUNCHING', 'RUNNING', 'NEEDS_ATTENTION', 'VERDICT_READY', 'CONFIRMED')),
    baseline_variant_id  uuid,
    previous_experiment_id uuid references experiments (id),
    launched_at          timestamptz,
    created_at           timestamptz not null default now()
);

create table variants (
    id               uuid primary key,
    experiment_id    uuid not null references experiments (id) on delete cascade,
    label            text not null,
    copy             text not null,
    image_url        text,
    meta_campaign_id text,
    meta_ad_id       text
);

alter table experiments
    add constraint experiments_baseline_fk foreign key (baseline_variant_id) references variants (id);

-- 누적값을 시각별로 쌓는다. 구간 성과는 두 스냅샷의 차이로 구한다.
create table metric_snapshots (
    variant_id   uuid        not null references variants (id) on delete cascade,
    collected_at timestamptz not null,
    impressions  bigint      not null,
    clicks       bigint      not null,
    purchases    bigint      not null,
    spend_krw    bigint      not null,
    primary key (variant_id, collected_at)
);

create table verdicts (
    experiment_id     uuid primary key references experiments (id) on delete cascade,
    winner_variant_id uuid references variants (id), -- null 이면 결론 없음
    probability_best  double precision not null,
    effect_size       double precision,
    decided_at        timestamptz      not null default now(),
    confirmed_at      timestamptz
);

create table learnings (
    id            uuid primary key,
    brand_id      uuid        not null references brands (id) on delete cascade,
    experiment_id uuid        not null unique references experiments (id) on delete cascade,
    statement     text        not null,
    lever         text        not null,
    confidence    text        not null check (confidence in ('HIGH', 'MEDIUM', 'LOW', 'NONE')),
    created_at    timestamptz not null default now()
);

-- 작업 큐. 작업자는 `for update skip locked` 로 한 건씩 가져간다.
create table jobs (
    id          uuid primary key,
    kind        text        not null,
    target_id   uuid        not null,
    status      text        not null check (status in ('PENDING', 'RUNNING', 'DONE', 'FAILED')),
    attempts    int         not null default 0,
    run_after   timestamptz not null default now(),
    last_error  text,
    created_at  timestamptz not null default now()
);

create index jobs_pending_idx on jobs (run_after) where status = 'PENDING';
create index experiments_brand_idx on experiments (brand_id, created_at desc);
