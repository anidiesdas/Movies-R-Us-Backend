-- Erfahrungspunkte: jede Gutschrift ist eine Zeile mit Quelle. Dieselbe Quelle zählt nur einmal.
create table xp_events (
    id         bigint generated always as identity primary key,
    user_id    bigint      not null references users (id) on delete cascade,
    source     text        not null,
    source_ref text        not null,
    points     integer     not null,
    created_at timestamptz not null default now(),
    constraint xp_events_source_unique unique (user_id, source, source_ref),
    constraint xp_events_points_check check (points >= 0)
);

-- Summe je Person und Tageslimits (Gutschriften eines Tages) lesen beide nach Person und Zeit
create index xp_events_user_created_idx on xp_events (user_id, created_at);
