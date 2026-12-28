-- Fünfzehn Frisuren des Design-Teams in seiner Reihenfolge, alle ohne Farbe. Strubbelig bleibt vorne, Tolle und
-- Wellen bleiben mit neuem Platz; Wellen heißen jetzt Lange Wellen und lassen Haare hinten zu. Kurze Schnitte, kurze
-- Locken und der Dutt sperren die Haare hinten.
insert into cosmetics (key, category, rarity, unlock_type, name_de, name_en, sort_order, blocks_hair_back) values
    ('hair_bob', 'HAIR_FRONT', 'COMMON', 'STARTER', 'Bob mit Pony', 'Bob with bangs', 20, false),
    ('hair_afro', 'HAIR_FRONT', 'COMMON', 'STARTER', 'Afro', 'Afro', 30, false),
    ('hair_medium', 'HAIR_FRONT', 'COMMON', 'STARTER', 'Mittellang', 'Medium length', 40, false),
    ('hair_locs', 'HAIR_FRONT', 'COMMON', 'STARTER', 'Dreadlocks', 'Locs', 50, false),
    ('hair_pigtails', 'HAIR_FRONT', 'COMMON', 'STARTER', 'Zwei Zöpfe', 'Pigtails', 60, false),
    ('hair_bun', 'HAIR_FRONT', 'COMMON', 'STARTER', 'Dutt', 'Bun', 90, true),
    ('hair_layered', 'HAIR_FRONT', 'COMMON', 'STARTER', 'Stufenschnitt', 'Layered', 100, false),
    ('hair_shoulder', 'HAIR_FRONT', 'COMMON', 'STARTER', 'Schulterlang', 'Shoulder length', 110, false),
    ('hair_straight', 'HAIR_FRONT', 'COMMON', 'STARTER', 'Lang und glatt', 'Long and straight', 120, false),
    ('hair_curls_short', 'HAIR_FRONT', 'COMMON', 'STARTER', 'Kurze Locken', 'Short curls', 130, true),
    ('hair_curls_medium', 'HAIR_FRONT', 'COMMON', 'STARTER', 'Locken mittellang', 'Medium curls', 140, false),
    ('hair_curls_long', 'HAIR_FRONT', 'COMMON', 'STARTER', 'Lange Locken', 'Long curls', 150, false);

update cosmetics set name_de = 'Lange Wellen', name_en = 'Long waves', sort_order = 70, blocks_hair_back = false,
    updated_at = now()
where key = 'hair_wavy';

update cosmetics set sort_order = 80, updated_at = now() where key = 'hair_quiff';

-- Seitenscheitel und Mittelscheitel gibt es in den Frisuren des Teams nicht mehr; ihre Avatare bekommen die
-- nächstliegenden Frisuren.
update avatars set parts = parts || jsonb_build_object('HAIR_FRONT', case parts ->> 'HAIR_FRONT'
        when 'hair_swept' then 'hair_shaggy'
        else 'hair_medium'
    end)
where parts ->> 'HAIR_FRONT' in ('hair_swept', 'hair_parted');

delete from cosmetics where key in ('hair_swept', 'hair_parted');
