-- Jedes Abzeichen schaltet genau ein Teil für den Avatar frei. Welches Abzeichen es ist, steht in
-- unlock_badge (Schlüssel aus BadgeKey); unlock_value bleibt für Level-Belohnungen.
alter table cosmetics add column unlock_badge text;

alter table cosmetics add constraint cosmetics_unlock_badge_check
    check ((unlock_type = 'BADGE') = (unlock_badge is not null));

alter table cosmetics add constraint cosmetics_unlock_badge_unique unique (unlock_badge);

-- Platzhalter: Namen, Kategorien und Zeichnungen werden später noch angepasst
insert into cosmetics (key, category, rarity, unlock_type, unlock_badge) values
    ('accessory_ticket_stub', 'ACCESSORY', 'COMMON', 'BADGE', 'FIRST_MOVIE'),
    ('outfit_usher_vest', 'OUTFIT', 'COMMON', 'BADGE', 'MOVIES_10'),
    ('frame_film_strip', 'FRAME', 'RARE', 'BADGE', 'MOVIES_50'),
    ('accessory_3d_glasses', 'ACCESSORY', 'RARE', 'BADGE', 'MOVIES_100'),
    ('frame_golden_star', 'FRAME', 'LEGENDARY', 'BADGE', 'MOVIES_500'),
    ('background_retro_cinema', 'BACKGROUND', 'RARE', 'BADGE', 'SIX_DECADES'),
    ('outfit_patchwork_jacket', 'OUTFIT', 'RARE', 'BADGE', 'TEN_GENRES'),
    ('accessory_popcorn_bucket', 'ACCESSORY', 'COMMON', 'BADGE', 'MARATHON'),
    ('accessory_clapperboard', 'ACCESSORY', 'EPIC', 'BADGE', 'COLLECTION_COMPLETE'),
    ('background_starry_night', 'BACKGROUND', 'COMMON', 'BADGE', 'ONBOARDING_DONE'),
    ('outfit_cozy_hoodie', 'OUTFIT', 'COMMON', 'BADGE', 'FIRST_MOVIE_NIGHT'),
    ('frame_quiz_laurel', 'FRAME', 'EPIC', 'BADGE', 'FIRST_QUIZ_WIN');
