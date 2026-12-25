-- Haare in zwei Ebenen: Frisur (vorne) und Haare hinten lassen sich getrennt wählen.
--
-- Kurze Frisuren haben keine Haare hinten. Bei ihnen sperrt die App die Ebene Haare hinten; die Verwaltung
-- setzt das je Frisur, damit auch neue Frisuren es bekommen können.
alter table cosmetics add column blocks_hair_back boolean not null default false;

update cosmetics set blocks_hair_back = true
where category = 'HAIR_FRONT' and key ~ '^hair_(shaggy|quiff|swept|wavy)_';

update avatars set parts = parts - 'HAIR_BACK'
where parts ->> 'HAIR_FRONT' ~ '^hair_(shaggy|quiff|swept|wavy)_';

-- Pony mit langen Strähnen vorne, als Frisur in fünf Farben. Er lässt Haare hinten zu und steht hinter den
-- kurzen Frisuren.
update cosmetics set sort_order = sort_order + 50 where category = 'HAIR_FRONT' and sort_order > 200;

insert into cosmetics (key, category, rarity, unlock_type, name_de, name_en, sort_order) values
    ('hair_fringe_blond', 'HAIR_FRONT', 'COMMON', 'STARTER', 'Pony blond', 'Fringe blond', 210),
    ('hair_fringe_brown', 'HAIR_FRONT', 'COMMON', 'STARTER', 'Pony braun', 'Fringe brown', 220),
    ('hair_fringe_black', 'HAIR_FRONT', 'COMMON', 'STARTER', 'Pony schwarz', 'Fringe black', 230),
    ('hair_fringe_red', 'HAIR_FRONT', 'COMMON', 'STARTER', 'Pony rot', 'Fringe red', 240),
    ('hair_fringe_grey', 'HAIR_FRONT', 'COMMON', 'STARTER', 'Pony grau', 'Fringe grey', 250);

-- Lange Haare hinten als Bilder des Teams in Blond, Braun, Schwarz, Rot und Grau, alle im Starter-Set.
-- Die drei Platzhalter ohne Bild werden ausgeschaltet: Die App bietet sie nicht mehr an, wer sie trägt,
-- behält sie.
update cosmetics set sort_order = sort_order + 50 where category = 'HAIR_BACK';
update cosmetics set enabled = false where key in ('hair_back_long', 'hair_back_ponytail', 'hair_back_bun');

insert into cosmetics (key, category, rarity, unlock_type, name_de, name_en, sort_order) values
    ('hair_back_long_blond', 'HAIR_BACK', 'COMMON', 'STARTER', 'Lang blond', 'Long blond', 10),
    ('hair_back_long_brown', 'HAIR_BACK', 'COMMON', 'STARTER', 'Lang braun', 'Long brown', 20),
    ('hair_back_long_black', 'HAIR_BACK', 'COMMON', 'STARTER', 'Lang schwarz', 'Long black', 30),
    ('hair_back_long_red', 'HAIR_BACK', 'COMMON', 'STARTER', 'Lang rot', 'Long red', 40),
    ('hair_back_long_grey', 'HAIR_BACK', 'COMMON', 'STARTER', 'Lang grau', 'Long grey', 50);
