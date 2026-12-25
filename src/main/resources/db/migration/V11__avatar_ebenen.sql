-- Avatar in 16 Ebenen von hinten nach vorne: Hintergrund, Aura, Haare hinten, Körper, Augen, Nase, Mund, Schuhe, Kleidung,
-- Hand-Item, Haare vorne, Gesichts-Accessoire, Kopfbedeckung, Begleiter, Rahmen, Status-Bubble.
-- Der Körper ist eine einheitliche 3D-Figur auf einem Podest in fünf Hautfarben. Farben sind
-- keine eigenen Kategorien: Jede Farbvariante ist ein eigenes Teil. Die Kopfform (BASE) und der Hautton
-- (SKIN_TONE) entfallen, die Frisur (HAIR) teilt sich in vorne und hinten. Die Ebene Gesicht (FACE) sind
-- Augen mit Brauen, dazu kommen Nase (NOSE, freiwillig, im Hautton der Figur) und Mund (MOUTH). Wie bei
-- einer Spielfigur stellt man Größe, Höhe und Abstand der Augen und Größe und Höhe von Nase und Mund
-- unabhängig voneinander in drei Stufen ein: 1 kleiner, tiefer oder enger, 2 wie gezeichnet, 3 größer,
-- höher oder weiter.

-- 1. Bestehende Avatare übertragen, solange die alten Schlüssel noch gelten.
--    Der alte Hautton wählt die nächstliegende Hautfarbe der Figur.
update avatars
set parts = (parts - 'BASE' - 'SKIN_TONE' - 'HAIR' - 'ACCESSORY')
    || jsonb_build_object(
        'BODY', case parts ->> 'SKIN_TONE'
            when 'skin_1' then 'body_1'
            when 'skin_2' then 'body_2'
            when 'skin_4' then 'body_4'
            when 'skin_5' then 'body_5'
            when 'skin_6' then 'body_5'
            else 'body_3'
        end,
        'FACE', 'eyes_dot',
        'MOUTH', 'mouth_smile',
        'HAIR_FRONT', case parts ->> 'HAIR'
            when 'hair_long' then 'hair_side_swept'
            when 'hair_curly' then 'hair_curly'
            when 'hair_buzz' then 'hair_buzz'
            when 'hair_popcorn_bun' then 'hair_popcorn_bun'
            else 'hair_short'
        end)
    || case parts ->> 'HAIR'
        when 'hair_long' then '{"HAIR_BACK": "hair_back_long"}'::jsonb
        when 'hair_bun' then '{"HAIR_BACK": "hair_back_bun"}'::jsonb
        when 'hair_ponytail' then '{"HAIR_BACK": "hair_back_ponytail"}'::jsonb
        else '{}'::jsonb
    end
    || case parts ->> 'ACCESSORY'
        when 'accessory_ticket_stub' then '{"HAND_ITEM": "hand_ticket_stub"}'::jsonb
        when 'accessory_popcorn_bucket' then '{"HAND_ITEM": "hand_popcorn_bucket"}'::jsonb
        when 'accessory_clapperboard' then '{"HAND_ITEM": "hand_clapperboard"}'::jsonb
        when 'accessory_3d_glasses' then '{"FACE_ACCESSORY": "glasses_3d"}'::jsonb
        else '{}'::jsonb
    end;

-- 2. Neue Kategorien
alter table cosmetics drop constraint cosmetics_category_check;

delete from cosmetics where category in ('BASE', 'SKIN_TONE');

update cosmetics set category = 'HAIR_FRONT' where key in ('hair_short', 'hair_curly', 'hair_buzz', 'hair_popcorn_bun');
update cosmetics set category = 'HAIR_FRONT', key = 'hair_side_swept' where key = 'hair_long';
update cosmetics set category = 'HAIR_BACK', key = 'hair_back_bun' where key = 'hair_bun';
update cosmetics set category = 'HAIR_BACK', key = 'hair_back_ponytail' where key = 'hair_ponytail';

-- Abzeichen-Belohnungen auf ihre Ebene
update cosmetics set category = 'HAND_ITEM', key = 'hand_ticket_stub' where key = 'accessory_ticket_stub';
update cosmetics set category = 'HAND_ITEM', key = 'hand_popcorn_bucket' where key = 'accessory_popcorn_bucket';
update cosmetics set category = 'HAND_ITEM', key = 'hand_clapperboard' where key = 'accessory_clapperboard';
update cosmetics set category = 'FACE_ACCESSORY', key = 'glasses_3d' where key = 'accessory_3d_glasses';

alter table cosmetics add constraint cosmetics_category_check
    check (category in ('BACKGROUND', 'AURA', 'HAIR_BACK', 'BODY', 'FACE', 'OUTFIT', 'HAND_ITEM', 'HAIR_FRONT',
                        'FACE_ACCESSORY', 'HEADWEAR', 'PET', 'FRAME', 'STATUS', 'MOUTH', 'NOSE', 'SHOES'));

alter table avatars
    add column eye_height smallint not null default 2 check (eye_height between 1 and 3),
    add column eye_spacing smallint not null default 2 check (eye_spacing between 1 and 3),
    add column eye_size smallint not null default 2 check (eye_size between 1 and 3),
    add column nose_height smallint not null default 2 check (nose_height between 1 and 3),
    add column nose_size smallint not null default 2 check (nose_size between 1 and 3),
    add column mouth_height smallint not null default 2 check (mouth_height between 1 and 3),
    add column mouth_size smallint not null default 2 check (mouth_size between 1 and 3);

-- 3. Neues Starter-Set: eine Figur in fünf Hautfarben, Pulli mit dunkelblauer, hellblauer,
--    schwarzer oder grauer Jeans, hintere Haarform, zehn Augenpaare, zwei Nasen, acht Münder, fünf Paar Schuhe und eine Alltagsbrille
insert into cosmetics (key, category, rarity, unlock_type, unlock_value) values
    ('body_1', 'BODY', 'COMMON', 'STARTER', null),
    ('body_2', 'BODY', 'COMMON', 'STARTER', null),
    ('body_3', 'BODY', 'COMMON', 'STARTER', null),
    ('body_4', 'BODY', 'COMMON', 'STARTER', null),
    ('body_5', 'BODY', 'COMMON', 'STARTER', null),
    ('outfit_sweater_blue_jeans', 'OUTFIT', 'COMMON', 'STARTER', null),
    ('outfit_sweater_light_blue_jeans', 'OUTFIT', 'COMMON', 'STARTER', null),
    ('outfit_sweater_black_jeans', 'OUTFIT', 'COMMON', 'STARTER', null),
    ('outfit_sweater_grey_jeans', 'OUTFIT', 'COMMON', 'STARTER', null),
    ('hair_back_long', 'HAIR_BACK', 'COMMON', 'STARTER', null),
    ('eyes_dot', 'FACE', 'COMMON', 'STARTER', null),
    ('eyes_happy', 'FACE', 'COMMON', 'STARTER', null),
    ('eyes_wink', 'FACE', 'COMMON', 'STARTER', null),
    ('eyes_sparkle', 'FACE', 'COMMON', 'STARTER', null),
    ('eyes_sleepy', 'FACE', 'COMMON', 'STARTER', null),
    ('eyes_hearts', 'FACE', 'COMMON', 'STARTER', null),
    ('eyes_wide', 'FACE', 'COMMON', 'STARTER', null),
    ('eyes_worried', 'FACE', 'COMMON', 'STARTER', null),
    ('eyes_fierce', 'FACE', 'COMMON', 'STARTER', null),
    ('eyes_skeptical', 'FACE', 'COMMON', 'STARTER', null),
    ('mouth_smile', 'MOUTH', 'COMMON', 'STARTER', null),
    ('mouth_laugh', 'MOUTH', 'COMMON', 'STARTER', null),
    ('mouth_neutral', 'MOUTH', 'COMMON', 'STARTER', null),
    ('mouth_surprised', 'MOUTH', 'COMMON', 'STARTER', null),
    ('mouth_smirk', 'MOUTH', 'COMMON', 'STARTER', null),
    ('mouth_sad', 'MOUTH', 'COMMON', 'STARTER', null),
    ('mouth_tongue', 'MOUTH', 'COMMON', 'STARTER', null),
    ('mouth_cat', 'MOUTH', 'COMMON', 'STARTER', null),
    ('nose_round', 'NOSE', 'COMMON', 'STARTER', null),
    ('nose_oval', 'NOSE', 'COMMON', 'STARTER', null),
    ('shoes_sneaker_black', 'SHOES', 'COMMON', 'STARTER', null),
    ('shoes_red_sneaker', 'SHOES', 'COMMON', 'STARTER', null),
    ('shoes_sneaker_green', 'SHOES', 'COMMON', 'STARTER', null),
    ('shoes_loafer_black', 'SHOES', 'COMMON', 'STARTER', null),
    ('shoes_loafer_brown', 'SHOES', 'COMMON', 'STARTER', null),
    ('glasses_round', 'FACE_ACCESSORY', 'COMMON', 'STARTER', null);

-- 4. Weitere Belohnungsfelder (Feld 15 und 25 COMMON, Feld 20 und 30 RARE), je eine neue Ebene
insert into cosmetics (key, category, rarity, unlock_type, unlock_value) values
    ('aura_sparkle', 'AURA', 'COMMON', 'LEVEL', 15),
    ('headwear_beanie', 'HEADWEAR', 'RARE', 'LEVEL', 20),
    ('pet_cat', 'PET', 'COMMON', 'LEVEL', 25),
    ('status_popcorn', 'STATUS', 'RARE', 'LEVEL', 30);
