-- Bilder des Teams für Hintergründe und Frisuren, alle im Starter-Set.
--
-- Hintergründe: derselbe Studio-Hintergrund in Creme, Salbei, Hellblau, Rosé und Sand. Sie stehen in der
-- Auswahl vor den gezeichneten Hintergründen; Creme ist der Vorschlag für neue Avatare.
update cosmetics set sort_order = sort_order + 50 where category = 'BACKGROUND';

insert into cosmetics (key, category, rarity, unlock_type, name_de, name_en, sort_order) values
    ('background_studio_cream', 'BACKGROUND', 'COMMON', 'STARTER', 'Studio Creme', 'Studio cream', 10),
    ('background_studio_sage', 'BACKGROUND', 'COMMON', 'STARTER', 'Studio Salbei', 'Studio sage', 20),
    ('background_studio_blue', 'BACKGROUND', 'COMMON', 'STARTER', 'Studio Hellblau', 'Studio light blue', 30),
    ('background_studio_rose', 'BACKGROUND', 'COMMON', 'STARTER', 'Studio Rosé', 'Studio rosé', 40),
    ('background_studio_sand', 'BACKGROUND', 'COMMON', 'STARTER', 'Studio Sand', 'Studio sand', 50);

-- Frisuren: vier Schnitte (strubbelig, Tolle, Seitenscheitel, Wellen) in Blond, Braun, Schwarz, Rot und
-- Grau; jede Farbe ist ein eigenes Teil. Die vier Platzhalter-Frisuren ohne Bild werden ausgeschaltet:
-- Die App bietet sie nicht mehr an, wer sie trägt, behält sie.
update cosmetics set sort_order = sort_order + 210 where category = 'HAIR_FRONT';
update cosmetics set enabled = false where key in ('hair_short', 'hair_side_swept', 'hair_curly', 'hair_buzz');

insert into cosmetics (key, category, rarity, unlock_type, name_de, name_en, sort_order) values
    ('hair_shaggy_blond', 'HAIR_FRONT', 'COMMON', 'STARTER', 'Strubbelig blond', 'Shaggy blond', 10),
    ('hair_shaggy_brown', 'HAIR_FRONT', 'COMMON', 'STARTER', 'Strubbelig braun', 'Shaggy brown', 20),
    ('hair_shaggy_black', 'HAIR_FRONT', 'COMMON', 'STARTER', 'Strubbelig schwarz', 'Shaggy black', 30),
    ('hair_shaggy_red', 'HAIR_FRONT', 'COMMON', 'STARTER', 'Strubbelig rot', 'Shaggy red', 40),
    ('hair_shaggy_grey', 'HAIR_FRONT', 'COMMON', 'STARTER', 'Strubbelig grau', 'Shaggy grey', 50),
    ('hair_quiff_blond', 'HAIR_FRONT', 'COMMON', 'STARTER', 'Tolle blond', 'Quiff blond', 60),
    ('hair_quiff_brown', 'HAIR_FRONT', 'COMMON', 'STARTER', 'Tolle braun', 'Quiff brown', 70),
    ('hair_quiff_black', 'HAIR_FRONT', 'COMMON', 'STARTER', 'Tolle schwarz', 'Quiff black', 80),
    ('hair_quiff_red', 'HAIR_FRONT', 'COMMON', 'STARTER', 'Tolle rot', 'Quiff red', 90),
    ('hair_quiff_grey', 'HAIR_FRONT', 'COMMON', 'STARTER', 'Tolle grau', 'Quiff grey', 100),
    ('hair_swept_blond', 'HAIR_FRONT', 'COMMON', 'STARTER', 'Seitenscheitel blond', 'Side-swept blond', 110),
    ('hair_swept_brown', 'HAIR_FRONT', 'COMMON', 'STARTER', 'Seitenscheitel braun', 'Side-swept brown', 120),
    ('hair_swept_black', 'HAIR_FRONT', 'COMMON', 'STARTER', 'Seitenscheitel schwarz', 'Side-swept black', 130),
    ('hair_swept_red', 'HAIR_FRONT', 'COMMON', 'STARTER', 'Seitenscheitel rot', 'Side-swept red', 140),
    ('hair_swept_grey', 'HAIR_FRONT', 'COMMON', 'STARTER', 'Seitenscheitel grau', 'Side-swept grey', 150),
    ('hair_wavy_blond', 'HAIR_FRONT', 'COMMON', 'STARTER', 'Wellen blond', 'Wavy blond', 160),
    ('hair_wavy_brown', 'HAIR_FRONT', 'COMMON', 'STARTER', 'Wellen braun', 'Wavy brown', 170),
    ('hair_wavy_black', 'HAIR_FRONT', 'COMMON', 'STARTER', 'Wellen schwarz', 'Wavy black', 180),
    ('hair_wavy_red', 'HAIR_FRONT', 'COMMON', 'STARTER', 'Wellen rot', 'Wavy red', 190),
    ('hair_wavy_grey', 'HAIR_FRONT', 'COMMON', 'STARTER', 'Wellen grau', 'Wavy grey', 200);
