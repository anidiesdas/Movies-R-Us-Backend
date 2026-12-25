-- Verwaltung: Meilensteine, Cosmetics und ihre Bilder pflegt das Team über die Admin-Ansicht.
--
-- Ein Meilenstein ist eine Regel mit Zielwert, z. B. "100 Filme gesehen" (Typ MOVIES_WATCHED, Ziel 100).
-- Ist er ein Abzeichen, bekommt man es mit Namen und 25 XP; jeder Meilenstein kann Avatar-Teile
-- freischalten. Die bisherigen Abzeichen (BadgeKey) und Level-Belohnungen werden zu Meilensteinen.
-- Erreichte Meilensteine stehen wie bisher in badges (badge_key = Schlüssel des Meilensteins), auch die,
-- die kein Abzeichen sind. Teile für "Level N erreicht" sind zusätzlich sofort ab dem Level frei.
create table milestones (
    id             bigint generated always as identity primary key,
    key            text        not null,
    type           text        not null,
    target         integer     not null,
    badge          boolean     not null default false,
    badge_category text,
    name_de        text,
    name_en        text,
    enabled        boolean     not null default true,
    sort_order     integer     not null,
    updated_at     timestamptz not null default now(),
    created_at     timestamptz not null default now(),
    constraint milestones_key_unique unique (key),
    constraint milestones_key_check check (key ~ '^[A-Z][A-Z0-9_]{1,39}$'),
    constraint milestones_type_check check (type in ('MOVIES_WATCHED', 'MOVIES_RATED', 'DECADES_WATCHED',
        'GENRES_WATCHED', 'MOVIES_ON_ONE_DAY', 'COLLECTIONS_COMPLETED', 'LEVEL_REACHED', 'ONBOARDING_FINISHED',
        'MOVIE_NIGHTS_JOINED', 'QUIZZES_WON')),
    constraint milestones_target_check check (target between 1 and 100000),
    constraint milestones_badge_category_check
        check (badge_category is null or badge_category in ('MOVIES', 'VARIETY', 'MOMENTS', 'SOCIAL')),
    constraint milestones_badge_check
        check (not badge or (badge_category is not null and name_de is not null and name_en is not null))
);

insert into milestones (key, type, target, badge, badge_category, name_de, name_en, sort_order) values
    ('FIRST_MOVIE', 'MOVIES_WATCHED', 1, true, 'MOVIES', 'Erster Film', 'First movie', 10),
    ('MOVIES_10', 'MOVIES_WATCHED', 10, true, 'MOVIES', '10 Filme', '10 movies', 20),
    ('MOVIES_50', 'MOVIES_WATCHED', 50, true, 'MOVIES', '50 Filme', '50 movies', 30),
    ('MOVIES_100', 'MOVIES_WATCHED', 100, true, 'MOVIES', '100 Filme', '100 movies', 40),
    ('MOVIES_500', 'MOVIES_WATCHED', 500, true, 'MOVIES', '500 Filme', '500 movies', 50),
    ('SIX_DECADES', 'DECADES_WATCHED', 6, true, 'VARIETY', 'Zeitreise', 'Time traveller', 60),
    ('TEN_GENRES', 'GENRES_WATCHED', 10, true, 'VARIETY', 'Allesgucker', 'Omnivore', 70),
    ('MARATHON', 'MOVIES_ON_ONE_DAY', 3, true, 'MOMENTS', 'Marathon', 'Marathon', 80),
    ('COLLECTION_COMPLETE', 'COLLECTIONS_COMPLETED', 1, true, 'MOMENTS', 'Reihe komplett', 'Series complete', 90),
    ('ONBOARDING_DONE', 'ONBOARDING_FINISHED', 1, true, 'MOMENTS', 'Gut gestartet', 'Off to a good start', 100),
    ('FIRST_MOVIE_NIGHT', 'MOVIE_NIGHTS_JOINED', 1, true, 'SOCIAL', 'Erster Filmabend', 'First movie night', 110),
    ('FIRST_QUIZ_WIN', 'QUIZZES_WON', 1, true, 'SOCIAL', 'Posterprofi', 'Poster pro', 120);

-- Level-Belohnungen: ein Meilenstein "Level N erreicht" je Level, das ein Teil freischaltet
insert into milestones (key, type, target, sort_order)
select 'LEVEL_' || unlock_value, 'LEVEL_REACHED', unlock_value, 1000 + unlock_value
from (select distinct unlock_value from cosmetics where unlock_type = 'LEVEL') as levels;

-- Cosmetics: Namen, an/aus, Reihenfolge je Kategorie und der Meilenstein, der sie freischaltet
alter table cosmetics
    add column milestone_id bigint references milestones (id),
    add column name_de text,
    add column name_en text,
    add column enabled boolean not null default true,
    add column sort_order integer,
    add column updated_at timestamptz not null default now();

update cosmetics c set milestone_id = m.id
from milestones m
where (c.unlock_type = 'BADGE' and m.key = c.unlock_badge)
   or (c.unlock_type = 'LEVEL' and m.key = 'LEVEL_' || c.unlock_value);

alter table cosmetics drop constraint cosmetics_unlock_type_check, drop constraint cosmetics_unlock_badge_check;
update cosmetics set unlock_type = 'MILESTONE' where unlock_type in ('BADGE', 'LEVEL');
alter table cosmetics drop column unlock_value, drop column unlock_badge;
alter table cosmetics add constraint cosmetics_unlock_type_check
    check (unlock_type in ('STARTER', 'MILESTONE', 'CHALLENGE'));
alter table cosmetics add constraint cosmetics_milestone_check
    check ((unlock_type = 'MILESTONE') = (milestone_id is not null));
-- Schlüssel wie hair_popcorn_bun: klein, mit Unterstrich nach der Ebene, höchstens 60 Zeichen
alter table cosmetics add constraint cosmetics_key_check check (key ~ '^[a-z][a-z0-9]*_[a-z0-9_]+$' and length(key) <= 60);

update cosmetics c set name_de = names.name_de, name_en = names.name_en
from (values
    ('body_1', 'Hautfarbe 1', 'Skin tone 1'),
    ('body_2', 'Hautfarbe 2', 'Skin tone 2'),
    ('body_3', 'Hautfarbe 3', 'Skin tone 3'),
    ('body_4', 'Hautfarbe 4', 'Skin tone 4'),
    ('body_5', 'Hautfarbe 5', 'Skin tone 5'),
    ('eyes_dot', 'Punktaugen', 'Dot eyes'),
    ('eyes_happy', 'Fröhlich', 'Happy'),
    ('eyes_wink', 'Zwinkern', 'Wink'),
    ('eyes_sparkle', 'Funkelnd', 'Sparkly'),
    ('eyes_sleepy', 'Verschlafen', 'Sleepy'),
    ('eyes_hearts', 'Verliebt', 'In love'),
    ('eyes_wide', 'Kulleraugen', 'Wide-eyed'),
    ('eyes_worried', 'Besorgt', 'Worried'),
    ('eyes_fierce', 'Entschlossen', 'Fierce'),
    ('eyes_skeptical', 'Skeptisch', 'Sceptical'),
    ('mouth_smile', 'Lächeln', 'Smile'),
    ('mouth_laugh', 'Lachen', 'Laugh'),
    ('mouth_neutral', 'Neutral', 'Neutral'),
    ('mouth_surprised', 'Staunen', 'Surprised'),
    ('mouth_smirk', 'Schmunzeln', 'Smirk'),
    ('mouth_sad', 'Traurig', 'Sad'),
    ('mouth_tongue', 'Zunge raus', 'Tongue out'),
    ('mouth_cat', 'Katzenmund', 'Cat mouth'),
    ('nose_round', 'Rund', 'Round'),
    ('nose_oval', 'Oval', 'Oval'),
    ('shoes_sneaker_black', 'Schwarze Sneaker', 'Black sneakers'),
    ('shoes_sneaker_green', 'Grüne Sneaker', 'Green sneakers'),
    ('shoes_red_sneaker', 'Rote Sneaker', 'Red sneakers'),
    ('shoes_loafer_black', 'Schwarze Lederschuhe', 'Black loafers'),
    ('shoes_loafer_brown', 'Braune Lederschuhe', 'Brown loafers'),
    ('hair_short', 'Kurz', 'Short'),
    ('hair_side_swept', 'Seitenscheitel', 'Side part'),
    ('hair_curly', 'Locken', 'Curls'),
    ('hair_buzz', 'Raspelkurz', 'Buzz cut'),
    ('hair_popcorn_bun', 'Popcorn-Dutt', 'Popcorn bun'),
    ('hair_back_long', 'Lang', 'Long'),
    ('hair_back_ponytail', 'Pferdeschwanz', 'Ponytail'),
    ('hair_back_bun', 'Dutt', 'Bun'),
    ('outfit_sweater_blue_jeans', 'Pulli & dunkelblaue Jeans', 'Jumper & dark blue jeans'),
    ('outfit_sweater_light_blue_jeans', 'Pulli & hellblaue Jeans', 'Jumper & light blue jeans'),
    ('outfit_sweater_black_jeans', 'Pulli & schwarze Jeans', 'Jumper & black jeans'),
    ('outfit_sweater_grey_jeans', 'Pulli & graue Jeans', 'Jumper & grey jeans'),
    ('outfit_hoodie', 'Hoodie', 'Hoodie'),
    ('outfit_tshirt', 'T-Shirt', 'T-shirt'),
    ('outfit_cardigan', 'Strickjacke', 'Cardigan'),
    ('outfit_usher', 'Platzanweiser', 'Usher'),
    ('outfit_usher_vest', 'Platzanweiser-Weste', 'Usher vest'),
    ('outfit_patchwork_jacket', 'Patchwork-Jacke', 'Patchwork jacket'),
    ('outfit_cozy_hoodie', 'Kuschel-Hoodie', 'Cosy hoodie'),
    ('hand_ticket_stub', 'Kinokarte', 'Ticket stub'),
    ('hand_popcorn_bucket', 'Popcorn-Eimer', 'Popcorn bucket'),
    ('hand_clapperboard', 'Filmklappe', 'Clapperboard'),
    ('glasses_round', 'Runde Brille', 'Round glasses'),
    ('glasses_3d', '3D-Brille', '3D glasses'),
    ('headwear_beanie', 'Mütze', 'Beanie'),
    ('aura_sparkle', 'Funkeln', 'Sparkle'),
    ('pet_cat', 'Katze', 'Cat'),
    ('status_popcorn', 'Popcorn-Bubble', 'Popcorn bubble'),
    ('background_cinema', 'Kinosaal', 'Cinema'),
    ('background_night_sky', 'Nachthimmel', 'Night sky'),
    ('background_drive_in', 'Autokino', 'Drive-in'),
    ('background_retro_cinema', 'Retro-Kino', 'Retro cinema'),
    ('background_starry_night', 'Sternennacht', 'Starry night'),
    ('frame_simple', 'Schlicht', 'Simple'),
    ('frame_gold_reel', 'Goldene Filmrolle', 'Golden film reel'),
    ('frame_film_strip', 'Filmstreifen-Rahmen', 'Film strip frame'),
    ('frame_golden_star', 'Goldener Stern', 'Golden star'),
    ('frame_quiz_laurel', 'Quiz-Lorbeer', 'Quiz laurel')
) as names (key, name_de, name_en)
where c.key = names.key;

update cosmetics c set sort_order = ordered.position
from (select id, row_number() over (partition by category order by id) * 10 as position from cosmetics) as ordered
where c.id = ordered.id;

alter table cosmetics
    alter column name_de set not null,
    alter column name_en set not null,
    alter column sort_order set not null;

create index cosmetics_milestone_idx on cosmetics (milestone_id);

-- Bilder der Cosmetics: eines je Teil, hochgeladen in der Verwaltung (WebP oder PNG, höchstens 2 MB).
-- Teile ohne hochgeladenes Bild zeichnet das Frontend mit seinen eigenen Bildern.
create table cosmetic_images (
    id           bigint generated always as identity primary key,
    cosmetic_id  bigint      not null references cosmetics (id) on delete cascade,
    content_type text        not null,
    data         bytea       not null,
    updated_at   timestamptz not null,
    created_at   timestamptz not null default now(),
    constraint cosmetic_images_cosmetic_unique unique (cosmetic_id),
    constraint cosmetic_images_type_check check (content_type in ('image/webp', 'image/png')),
    constraint cosmetic_images_size_check check (octet_length(data) <= 2097152)
);
