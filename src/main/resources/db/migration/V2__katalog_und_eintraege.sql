-- Zwischenspeicher für Filme von TMDB (Modul catalog) und die eigene Filmliste (Modul entry)

create table movies (
    id                bigint generated always as identity primary key,
    tmdb_id           bigint      not null,
    title             text        not null,
    original_title    text,
    overview          text,
    release_date      date,
    runtime           integer,
    poster_path       text,
    backdrop_path     text,
    vote_average      double precision,
    age_rating        text,
    collection_id     bigint,
    payload           jsonb       not null,
    fetched_at        timestamptz not null,
    created_at        timestamptz not null default now(),
    updated_at        timestamptz not null default now(),
    constraint movies_tmdb_id_unique unique (tmdb_id)
);

comment on table movies is 'Zwischenspeicher der Filmdetails von TMDB; darf jederzeit geleert werden';
comment on column movies.payload is 'Roh-Antwort von TMDB, damit bei einem Ausfall der letzte Stand angezeigt werden kann';

create index movies_collection_id_idx on movies (collection_id);

create table genres (
    id         bigint generated always as identity primary key,
    tmdb_id    integer     not null,
    name       text        not null,
    created_at timestamptz not null default now(),
    constraint genres_tmdb_id_unique unique (tmdb_id)
);

create table movie_genres (
    id         bigint generated always as identity primary key,
    movie_id   bigint      not null references movies (id) on delete cascade,
    genre_id   bigint      not null references genres (id) on delete cascade,
    created_at timestamptz not null default now(),
    constraint movie_genres_unique unique (movie_id, genre_id)
);

create index movie_genres_movie_id_idx on movie_genres (movie_id);
create index movie_genres_genre_id_idx on movie_genres (genre_id);

create table keywords (
    id         bigint generated always as identity primary key,
    tmdb_id    integer     not null,
    name       text        not null,
    created_at timestamptz not null default now(),
    constraint keywords_tmdb_id_unique unique (tmdb_id)
);

create table movie_keywords (
    id         bigint generated always as identity primary key,
    movie_id   bigint      not null references movies (id) on delete cascade,
    keyword_id bigint      not null references keywords (id) on delete cascade,
    created_at timestamptz not null default now(),
    constraint movie_keywords_unique unique (movie_id, keyword_id)
);

create index movie_keywords_movie_id_idx on movie_keywords (movie_id);
create index movie_keywords_keyword_id_idx on movie_keywords (keyword_id);

-- Eigene Filmliste; tmdb_id bewusst ohne Fremdschlüssel auf movies (Zwischenspeicher)
create table entries (
    id            bigint generated always as identity primary key,
    user_id       bigint       not null references users (id) on delete cascade,
    tmdb_id       bigint       not null,
    status        text         not null,
    rating        numeric(2, 1),
    watched_on    date,
    rewatch_count integer      not null default 0,
    tags          text[]       not null default '{}',
    version       bigint       not null default 0,
    created_at    timestamptz  not null default now(),
    updated_at    timestamptz  not null default now(),
    constraint entries_user_movie_unique unique (user_id, tmdb_id),
    constraint entries_status_check check (status in ('WATCHED', 'WATCHLIST', 'DROPPED')),
    constraint entries_rating_check check (rating is null or (rating between 0.5 and 5 and rating * 2 = floor(rating * 2))),
    constraint entries_rating_only_watched check (rating is null or status = 'WATCHED'),
    constraint entries_rewatch_count_check check (rewatch_count >= 0),
    constraint entries_tags_max check (cardinality(tags) <= 10)
);

create index entries_user_id_idx on entries (user_id);
