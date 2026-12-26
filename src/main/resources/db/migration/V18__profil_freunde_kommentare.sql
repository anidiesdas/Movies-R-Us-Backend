-- Profilseite wie bei Steam: Bio, Freundschaften und Kommentare auf dem Profil.

alter table users add column bio text not null default '' check (char_length(bio) <= 300);

-- Eine Freundschaft beginnt als Anfrage (PENDING) und gilt nach dem Annehmen für beide (ACCEPTED).
create table friendships (
    id           bigint      generated always as identity primary key,
    requester_id bigint      not null references users (id) on delete cascade,
    addressee_id bigint      not null references users (id) on delete cascade,
    state        text        not null check (state in ('PENDING', 'ACCEPTED')),
    accepted_at  timestamptz,
    created_at   timestamptz not null default now(),
    constraint friendships_not_self check (requester_id <> addressee_id)
);

-- Je Paar nur eine Freundschaft, egal wer gefragt hat
create unique index friendships_pair_unique
    on friendships (least(requester_id, addressee_id), greatest(requester_id, addressee_id));
create index friendships_addressee_idx on friendships (addressee_id);

create table profile_comments (
    id              bigint      generated always as identity primary key,
    profile_user_id bigint      not null references users (id) on delete cascade,
    author_id       bigint      not null references users (id) on delete cascade,
    body            text        not null check (char_length(body) between 1 and 500),
    created_at      timestamptz not null default now()
);

create index profile_comments_profile_idx on profile_comments (profile_user_id, created_at desc);
