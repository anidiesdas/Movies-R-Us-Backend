-- Auf Wunsch des Teams: fünf weitere kurze Frisuren des Design-Teams, alle Frisuren nach Haarlänge sortiert
-- (kurze zuerst) und mit Merkmalen, nach denen der Avatar-Editor filtert: Länge, Struktur, offen oder
-- hochgesteckt. Kurze Frisuren sperren wie Strubbelig und Tolle die Haare hinten. Dazu sechs Hintergründe als
-- Bilder des Design-Teams, mit einem Schatten am Boden, auf dem die Figur steht, acht Brillen und
-- fünf Gegenstände für die Hand. Außerdem neue und ersetzte Schuhe, die Laufschuhe entfallen.

alter table cosmetics
    add column hair_length text,
    add column hair_texture text,
    add column hair_shape text,
    add constraint cosmetics_hair_length_check check (hair_length in ('SHORT', 'MEDIUM', 'LONG')),
    add constraint cosmetics_hair_texture_check check (hair_texture in ('STRAIGHT', 'WAVY', 'CURLY')),
    add constraint cosmetics_hair_shape_check check (hair_shape in ('OPEN', 'UPDO')),
    add constraint cosmetics_hair_traits_check check (
        (hair_length is null and hair_texture is null and hair_shape is null)
        or (category = 'HAIR_FRONT' and hair_length is not null and hair_shape is not null));

insert into cosmetics (key, category, rarity, unlock_type, name_de, name_en, sort_order, blocks_hair_back) values
    ('hair_crew_cut', 'HAIR_FRONT', 'COMMON', 'STARTER', 'Raspelkurz', 'Crew cut', 10, true),
    ('hair_curls_tight', 'HAIR_FRONT', 'COMMON', 'STARTER', 'Krause Locken', 'Tight curls', 20, true),
    ('hair_swept_up', 'HAIR_FRONT', 'COMMON', 'STARTER', 'Hochgestylt', 'Swept up', 30, true),
    ('hair_pompadour', 'HAIR_FRONT', 'COMMON', 'STARTER', 'Pompadour', 'Pompadour', 40, true),
    ('hair_messy', 'HAIR_FRONT', 'COMMON', 'STARTER', 'Zerzaust', 'Messy', 60, true);

-- Reihenfolge nach Länge; ausgeschaltete alte Frisuren behalten ihre Stelle hinter den aktiven (ab 200)
update cosmetics set updated_at = now(), sort_order = case key
        when 'hair_quiff' then 50
        when 'hair_shaggy' then 70
        when 'hair_curls_short' then 80
        when 'hair_bun' then 90
        when 'hair_afro' then 100
        when 'hair_bob' then 110
        when 'hair_shoulder' then 120
        when 'hair_curls_medium' then 130
        when 'hair_medium' then 140
        when 'hair_layered' then 150
        when 'hair_locs' then 160
        when 'hair_curls_long' then 170
        when 'hair_pigtails' then 180
        when 'hair_straight' then 190
        when 'hair_wavy' then 195
    end
where key in ('hair_quiff', 'hair_shaggy', 'hair_curls_short', 'hair_bun', 'hair_afro', 'hair_bob', 'hair_shoulder',
    'hair_curls_medium', 'hair_medium', 'hair_layered', 'hair_locs', 'hair_curls_long', 'hair_pigtails',
    'hair_straight', 'hair_wavy');

-- Merkmale je Frisur, auch für die gesperrte Belohnung Popcorn-Dutt; Dreadlocks passen zu keiner Struktur
update cosmetics set updated_at = now(), hair_length = t.length, hair_texture = t.texture, hair_shape = t.shape
from (values
        ('hair_crew_cut', 'SHORT', 'STRAIGHT', 'OPEN'),
        ('hair_curls_tight', 'SHORT', 'CURLY', 'OPEN'),
        ('hair_swept_up', 'SHORT', 'STRAIGHT', 'OPEN'),
        ('hair_pompadour', 'SHORT', 'STRAIGHT', 'OPEN'),
        ('hair_quiff', 'SHORT', 'STRAIGHT', 'OPEN'),
        ('hair_messy', 'SHORT', 'STRAIGHT', 'OPEN'),
        ('hair_shaggy', 'SHORT', 'STRAIGHT', 'OPEN'),
        ('hair_curls_short', 'MEDIUM', 'CURLY', 'OPEN'),
        ('hair_bun', 'MEDIUM', 'STRAIGHT', 'UPDO'),
        ('hair_afro', 'MEDIUM', 'CURLY', 'OPEN'),
        ('hair_bob', 'MEDIUM', 'STRAIGHT', 'OPEN'),
        ('hair_shoulder', 'MEDIUM', 'STRAIGHT', 'OPEN'),
        ('hair_curls_medium', 'MEDIUM', 'CURLY', 'OPEN'),
        ('hair_medium', 'MEDIUM', 'STRAIGHT', 'OPEN'),
        ('hair_layered', 'MEDIUM', 'STRAIGHT', 'OPEN'),
        ('hair_locs', 'MEDIUM', null, 'OPEN'),
        ('hair_curls_long', 'LONG', 'CURLY', 'OPEN'),
        ('hair_pigtails', 'LONG', 'STRAIGHT', 'UPDO'),
        ('hair_straight', 'LONG', 'STRAIGHT', 'OPEN'),
        ('hair_wavy', 'LONG', 'WAVY', 'OPEN'),
        ('hair_popcorn_bun', 'MEDIUM', 'STRAIGHT', 'UPDO')
    ) as t (key, length, texture, shape)
where cosmetics.key = t.key;

-- Sechs Hintergründe im Starter-Set, hinter Kinosaal und Nachthimmel
insert into cosmetics (key, category, rarity, unlock_type, name_de, name_en, sort_order) values
    ('background_grid_studio', 'BACKGROUND', 'COMMON', 'STARTER', 'Studio mit Raster', 'Grid studio', 100),
    ('background_pastel_stage', 'BACKGROUND', 'COMMON', 'STARTER', 'Pastell-Bühne', 'Pastel stage', 110),
    ('background_graffiti', 'BACKGROUND', 'COMMON', 'STARTER', 'Graffiti-Wand', 'Graffiti wall', 120),
    ('background_desert_suns', 'BACKGROUND', 'COMMON', 'STARTER', 'Wüste mit zwei Sonnen', 'Twin-sun desert', 130),
    ('background_server_room', 'BACKGROUND', 'COMMON', 'STARTER', 'Serverraum', 'Server room', 140),
    ('background_town_square_storm', 'BACKGROUND', 'COMMON', 'STARTER', 'Rathausplatz im Gewitter',
        'Town square in a storm', 150);

-- Brillen wie Nase und Mund in Höhe und Größe einstellbar, je Stufe 1 bis 3
alter table avatars
    add column glasses_height smallint not null default 2 check (glasses_height between 1 and 3),
    add column glasses_size smallint not null default 2 check (glasses_size between 1 and 3);

-- Acht Brillen im Starter-Set hinter der runden Brille: erst klare Gläser, dann Sonnenbrillen, zuletzt das Visier
insert into cosmetics (key, category, rarity, unlock_type, name_de, name_en, sort_order) values
    ('glasses_wayfarer', 'FACE_ACCESSORY', 'COMMON', 'STARTER', 'Wayfarer', 'Wayfarer', 100),
    ('glasses_clear_square', 'FACE_ACCESSORY', 'COMMON', 'STARTER', 'Transparente Brille', 'Clear frames', 110),
    ('glasses_octagon', 'FACE_ACCESSORY', 'COMMON', 'STARTER', 'Achteckige Brille', 'Octagon glasses', 120),
    ('glasses_half_rim', 'FACE_ACCESSORY', 'COMMON', 'STARTER', 'Halbrandbrille', 'Half-rim glasses', 130),
    ('glasses_round_shades', 'FACE_ACCESSORY', 'COMMON', 'STARTER', 'Runde Sonnenbrille', 'Round shades', 140),
    ('glasses_aviator', 'FACE_ACCESSORY', 'COMMON', 'STARTER', 'Pilotenbrille', 'Aviators', 150),
    ('glasses_cat_eye', 'FACE_ACCESSORY', 'COMMON', 'STARTER', 'Cat-Eye-Sonnenbrille', 'Cat-eye sunglasses', 160),
    ('glasses_visor', 'FACE_ACCESSORY', 'COMMON', 'STARTER', 'Visier', 'Visor', 170);

-- Fünf Gegenstände in der Hand im Starter-Set; die Hände färbt die App mit der Hautfarbe
insert into cosmetics (key, category, rarity, unlock_type, name_de, name_en, sort_order) values
    ('hand_phone', 'HAND_ITEM', 'COMMON', 'STARTER', 'Handy', 'Phone', 100),
    ('hand_boombox', 'HAND_ITEM', 'COMMON', 'STARTER', 'Boombox', 'Boombox', 110),
    ('hand_bubble_tea', 'HAND_ITEM', 'COMMON', 'STARTER', 'Bubble Tea', 'Bubble tea', 120),
    ('hand_skateboard', 'HAND_ITEM', 'COMMON', 'STARTER', 'Skateboard', 'Skateboard', 130),
    ('hand_spray_can', 'HAND_ITEM', 'COMMON', 'STARTER', 'Spraydose', 'Spray can', 140);

-- Schuhe: Basketballschuhe und Boots bekommen neue Bilder unter ihren Schlüsseln. Neu sind schwarze Canvas-Sneaker
-- und weiße Sneaker. Die Lederschuhe waren Platzhalter ohne Bild und bekommen jetzt eins.
insert into cosmetics (key, category, rarity, unlock_type, name_de, name_en, sort_order) values
    ('shoes_trainer_white', 'SHOES', 'COMMON', 'STARTER', 'Weiße Sneaker', 'White sneakers', 5),
    ('shoes_canvas_black', 'SHOES', 'COMMON', 'STARTER', 'Schwarze Canvas-Sneaker', 'Black canvas sneakers',
     65);

update cosmetics set updated_at = now(), enabled = true, sort_order = 82, name_en = 'Brown leather shoes'
where key = 'shoes_loafer_brown';
update cosmetics set updated_at = now(), enabled = true, sort_order = 84, name_en = 'Black leather shoes'
where key = 'shoes_loafer_black';

-- Die Laufschuhe entfallen auf Wunsch des Teams. Wer sie trägt, bekommt die weißen Sneaker; die Verwaltung
-- kann sie wieder einschalten.
update avatars set parts = parts || jsonb_build_object('SHOES', 'shoes_trainer_white')
where parts ->> 'SHOES' in ('shoes_runner_blue', 'shoes_runner_green', 'shoes_runner_black');
update avatar_looks set parts = parts || jsonb_build_object('SHOES', 'shoes_trainer_white')
where parts ->> 'SHOES' in ('shoes_runner_blue', 'shoes_runner_green', 'shoes_runner_black');
update cosmetics set updated_at = now(), enabled = false, sort_order = sort_order + 200
where key in ('shoes_runner_blue', 'shoes_runner_green', 'shoes_runner_black');
