-- Haare in zwei Ebenen: Frisur (vorne) und Haare hinten lassen sich getrennt wählen.
--
-- Kurze Frisuren haben keine Haare hinten. Bei ihnen sperrt die App die Ebene Haare hinten; die Verwaltung
-- setzt das je Frisur, damit auch neue Frisuren es bekommen können.
alter table cosmetics add column blocks_hair_back boolean not null default false;

update cosmetics set blocks_hair_back = true
where category = 'HAIR_FRONT' and key ~ '^hair_(shaggy|quiff|swept|wavy)_';

update avatars set parts = parts - 'HAIR_BACK'
where parts ->> 'HAIR_FRONT' ~ '^hair_(shaggy|quiff|swept|wavy)_';

-- Mittelscheitel mit langen Strähnen vorne, als Frisur in fünf Farben. Er lässt Haare hinten zu und steht hinter den
-- kurzen Frisuren.
update cosmetics set sort_order = sort_order + 50 where category = 'HAIR_FRONT' and sort_order > 200;

insert into cosmetics (key, category, rarity, unlock_type, name_de, name_en, sort_order) values
    ('hair_parted_blond', 'HAIR_FRONT', 'COMMON', 'STARTER', 'Mittelscheitel blond', 'Centre part blond', 210),
    ('hair_parted_brown', 'HAIR_FRONT', 'COMMON', 'STARTER', 'Mittelscheitel braun', 'Centre part brown', 220),
    ('hair_parted_black', 'HAIR_FRONT', 'COMMON', 'STARTER', 'Mittelscheitel schwarz', 'Centre part black', 230),
    ('hair_parted_red', 'HAIR_FRONT', 'COMMON', 'STARTER', 'Mittelscheitel rot', 'Centre part red', 240),
    ('hair_parted_grey', 'HAIR_FRONT', 'COMMON', 'STARTER', 'Mittelscheitel grau', 'Centre part grey', 250);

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
