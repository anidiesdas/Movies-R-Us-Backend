-- Konten und Anmeldung (Module user und auth)

create table users (
    id                 bigint generated always as identity primary key,
    email              text        not null,
    password_hash      text        not null,
    display_name       text        not null,
    country            text        not null default 'DE',
    streaming_services integer[]   not null default '{}',
    failed_logins      integer     not null default 0,
    locked_until       timestamptz,
    created_at         timestamptz not null default now(),
    updated_at         timestamptz not null default now(),
    constraint users_email_unique unique (email),
    constraint users_email_lower check (email = lower(email)),
    constraint users_country_iso check (country ~ '^[A-Z]{2}$'),
    constraint users_display_name_length check (char_length(display_name) between 2 and 30),
    constraint users_failed_logins_positive check (failed_logins >= 0)
);

comment on table users is 'Konten; Passwörter nur als BCrypt-Hash';
comment on column users.streaming_services is 'TMDB-Provider-IDs der eigenen Streamingdienste';

create table refresh_tokens (
    id          bigint generated always as identity primary key,
    user_id     bigint      not null references users (id) on delete cascade,
    token_hash  text        not null,
    expires_at  timestamptz not null,
    revoked_at  timestamptz,
    replaced_by_id bigint   references refresh_tokens (id) on delete set null,
    created_at  timestamptz not null default now(),
    constraint refresh_tokens_hash_unique unique (token_hash)
);

comment on table refresh_tokens is 'Refresh-Tokens, nur als SHA-256-Hash gespeichert';
comment on column refresh_tokens.replaced_by_id is 'Nachfolger nach einer Erneuerung; erkennt die Wiederverwendung gestohlener Tokens';

create index refresh_tokens_user_id_idx on refresh_tokens (user_id);
create index refresh_tokens_replaced_by_id_idx on refresh_tokens (replaced_by_id);
