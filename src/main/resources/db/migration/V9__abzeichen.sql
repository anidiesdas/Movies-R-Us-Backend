-- Abzeichen: welche Person welches Abzeichen wann bekommen hat. Die Regeln stehen im Code
-- (BadgeKey); ein Abzeichen bleibt, auch wenn später Einträge gelöscht werden.
create table badges (
    id         bigint generated always as identity primary key,
    user_id    bigint      not null references users (id) on delete cascade,
    badge_key  text        not null,
    earned_at  timestamptz not null,
    created_at timestamptz not null default now(),
    constraint badges_user_key_unique unique (user_id, badge_key)
);
