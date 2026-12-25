-- Cosmetics: Teile für den Avatar. Das Starter-Set hat jede Person, alles andere wird freigeschaltet.
create table cosmetics (
    id           bigint generated always as identity primary key,
    key          text        not null,
    category     text        not null,
    rarity       text        not null,
    unlock_type  text        not null,
    unlock_value integer,
    created_at   timestamptz not null default now(),
    constraint cosmetics_key_unique unique (key),
    constraint cosmetics_category_check
        check (category in ('BASE', 'SKIN_TONE', 'HAIR', 'OUTFIT', 'ACCESSORY', 'BACKGROUND', 'FRAME')),
    constraint cosmetics_rarity_check check (rarity in ('COMMON', 'RARE', 'EPIC', 'LEGENDARY')),
    constraint cosmetics_unlock_type_check check (unlock_type in ('STARTER', 'LEVEL', 'BADGE', 'CHALLENGE'))
);

-- Avatar: nur die Auswahl der Teile je Kategorie als JSON, gezeichnet wird im Frontend
create table avatars (
    id         bigint generated always as identity primary key,
    user_id    bigint      not null references users (id) on delete cascade,
    parts      jsonb       not null,
    updated_at timestamptz not null,
    created_at timestamptz not null default now(),
    constraint avatars_user_unique unique (user_id)
);

-- Starter-Set: 3 Grundformen, 6 Hauttöne, 6 Frisuren, 4 Outfits, 2 Hintergründe, 1 Rahmen
insert into cosmetics (key, category, rarity, unlock_type, unlock_value) values
    ('base_round', 'BASE', 'COMMON', 'STARTER', null),
    ('base_oval', 'BASE', 'COMMON', 'STARTER', null),
    ('base_square', 'BASE', 'COMMON', 'STARTER', null),
    ('skin_1', 'SKIN_TONE', 'COMMON', 'STARTER', null),
    ('skin_2', 'SKIN_TONE', 'COMMON', 'STARTER', null),
    ('skin_3', 'SKIN_TONE', 'COMMON', 'STARTER', null),
    ('skin_4', 'SKIN_TONE', 'COMMON', 'STARTER', null),
    ('skin_5', 'SKIN_TONE', 'COMMON', 'STARTER', null),
    ('skin_6', 'SKIN_TONE', 'COMMON', 'STARTER', null),
    ('hair_short', 'HAIR', 'COMMON', 'STARTER', null),
    ('hair_long', 'HAIR', 'COMMON', 'STARTER', null),
    ('hair_curly', 'HAIR', 'COMMON', 'STARTER', null),
    ('hair_bun', 'HAIR', 'COMMON', 'STARTER', null),
    ('hair_buzz', 'HAIR', 'COMMON', 'STARTER', null),
    ('hair_ponytail', 'HAIR', 'COMMON', 'STARTER', null),
    ('outfit_hoodie', 'OUTFIT', 'COMMON', 'STARTER', null),
    ('outfit_tshirt', 'OUTFIT', 'COMMON', 'STARTER', null),
    ('outfit_cardigan', 'OUTFIT', 'COMMON', 'STARTER', null),
    ('outfit_usher', 'OUTFIT', 'COMMON', 'STARTER', null),
    ('background_cinema', 'BACKGROUND', 'COMMON', 'STARTER', null),
    ('background_night_sky', 'BACKGROUND', 'COMMON', 'STARTER', null),
    ('frame_simple', 'FRAME', 'COMMON', 'STARTER', null);

-- Erste Belohnungen auf dem Spielfeld (Feld 5 COMMON, Feld 10 RARE); weitere folgen mit Meilenstein 8
insert into cosmetics (key, category, rarity, unlock_type, unlock_value) values
    ('hair_popcorn_bun', 'HAIR', 'COMMON', 'LEVEL', 5),
    ('frame_gold_reel', 'FRAME', 'RARE', 'LEVEL', 10),
    ('background_drive_in', 'BACKGROUND', 'RARE', 'LEVEL', 11);
