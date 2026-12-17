-- Gruppen, Mitglieder, Gruppenfilme und Filmvorschläge (Modul group)

create table groups (
    id           bigint generated always as identity primary key,
    name         text        not null,
    invite_code  text        not null,
    scoring_mode text        not null default 'ALL_MOVIES',
    created_at   timestamptz not null default now(),
    updated_at   timestamptz not null default now(),
    constraint groups_invite_code_unique unique (invite_code),
    constraint groups_name_length check (char_length(name) between 2 and 40),
    constraint groups_scoring_mode_check check (scoring_mode in ('ALL_MOVIES', 'GROUP_MOVIES'))
);

create table group_members (
    id         bigint generated always as identity primary key,
    group_id   bigint      not null references groups (id) on delete cascade,
    user_id    bigint      not null references users (id) on delete cascade,
    role       text        not null default 'MEMBER',
    joined_at  timestamptz not null default now(),
    created_at timestamptz not null default now(),
    constraint group_members_unique unique (group_id, user_id),
    constraint group_members_role_check check (role in ('ADMIN', 'MEMBER'))
);

create index group_members_group_id_idx on group_members (group_id);
create index group_members_user_id_idx on group_members (user_id);

-- tmdb_id bewusst ohne Fremdschlüssel auf movies (Zwischenspeicher)
create table group_movies (
    id         bigint generated always as identity primary key,
    group_id   bigint      not null references groups (id) on delete cascade,
    tmdb_id    bigint      not null,
    added_by   bigint      references users (id) on delete set null,
    created_at timestamptz not null default now(),
    constraint group_movies_unique unique (group_id, tmdb_id)
);

create index group_movies_group_id_idx on group_movies (group_id);
create index group_movies_added_by_idx on group_movies (added_by);

create table group_movie_proposals (
    id          bigint generated always as identity primary key,
    group_id    bigint      not null references groups (id) on delete cascade,
    tmdb_id     bigint      not null,
    proposed_by bigint      references users (id) on delete set null,
    state       text        not null default 'OPEN',
    created_at  timestamptz not null default now(),
    updated_at  timestamptz not null default now(),
    constraint group_movie_proposals_state_check check (state in ('OPEN', 'ACCEPTED', 'REJECTED'))
);

create index group_movie_proposals_group_id_idx on group_movie_proposals (group_id);
create index group_movie_proposals_proposed_by_idx on group_movie_proposals (proposed_by);
