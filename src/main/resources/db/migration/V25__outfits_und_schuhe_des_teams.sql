-- Outfits und Schuhe des Design-Teams. Die Schuhe liegen jetzt über der Kleidung.

-- Outfits des Design-Teams im Urban-Stil: Ober- und Unterteil sind ein Teil, Schuhe wählt man getrennt. Jede Farbe
-- ist ein eigenes Teil (das Frontend zeigt sie als eine Kachel mit Farbkreisen), damit sich später auch einzelne
-- Farben freischalten lassen. Vorerst sind alle Farben von Anfang an frei.
insert into cosmetics (key, category, rarity, unlock_type, name_de, name_en, sort_order) values
    ('outfit_tshirt_blue_jeans', 'OUTFIT', 'COMMON', 'STARTER', 'T-Shirt & blaue Jeans-Shorts',
     'T-shirt & blue denim shorts', 10),
    ('outfit_tshirt_light_blue_jeans', 'OUTFIT', 'COMMON', 'STARTER', 'T-Shirt & hellblaue Jeans-Shorts',
     'T-shirt & light blue denim shorts', 20),
    ('outfit_tshirt_grey_jeans', 'OUTFIT', 'COMMON', 'STARTER', 'T-Shirt & graue Jeans-Shorts',
     'T-shirt & grey denim shorts', 30),
    ('outfit_tshirt_black_jeans', 'OUTFIT', 'COMMON', 'STARTER', 'T-Shirt & schwarze Jeans-Shorts',
     'T-shirt & black denim shorts', 40),
    ('outfit_dress_red', 'OUTFIT', 'COMMON', 'STARTER', 'Rotes Kleid', 'Red dress', 50),
    ('outfit_dress_black', 'OUTFIT', 'COMMON', 'STARTER', 'Schwarzes Kleid', 'Black dress', 60),
    ('outfit_dress_blue', 'OUTFIT', 'COMMON', 'STARTER', 'Blaues Kleid', 'Blue dress', 70),
    ('outfit_dress_pink', 'OUTFIT', 'COMMON', 'STARTER', 'Rosa Kleid', 'Pink dress', 80),
    ('outfit_suit_navy', 'OUTFIT', 'COMMON', 'STARTER', 'Marineblauer Anzug', 'Navy suit', 130),
    ('outfit_suit_white', 'OUTFIT', 'COMMON', 'STARTER', 'Weißer Anzug', 'White suit', 140),
    ('outfit_suit_black', 'OUTFIT', 'COMMON', 'STARTER', 'Schwarzer Anzug', 'Black suit', 150),
    ('outfit_bee', 'OUTFIT', 'COMMON', 'STARTER', 'Bienenkostüm', 'Bee costume', 160);

-- Der schwarze Pulli mit Jeans in vier Farben bleibt, in der Reihenfolge Blau, Hellblau, Grau, Schwarz.
update cosmetics c set updated_at = now(), sort_order = s.sort_order, name_de = s.name_de, name_en = s.name_en
from (values
    ('outfit_sweater_blue_jeans', 90, 'Pulli & blaue Jeans', 'Jumper & blue jeans'),
    ('outfit_sweater_light_blue_jeans', 100, 'Pulli & hellblaue Jeans', 'Jumper & light blue jeans'),
    ('outfit_sweater_grey_jeans', 110, 'Pulli & graue Jeans', 'Jumper & grey jeans'),
    ('outfit_sweater_black_jeans', 120, 'Pulli & schwarze Jeans', 'Jumper & black jeans')
) as s (key, sort_order, name_de, name_en)
where c.key = s.key;

-- Platzhalter ohne Bild: Wer sie trägt, bekommt das nächstliegende Outfit des Teams; die Verwaltung kann sie wieder
-- einschalten. Die gesperrten Belohnungen bleiben, bis das Team ihre Bilder liefert, und stehen hinten.
update avatars set parts = parts || jsonb_build_object('OUTFIT', case parts ->> 'OUTFIT'
        when 'outfit_tshirt' then 'outfit_tshirt_blue_jeans'
        else 'outfit_sweater_blue_jeans'
    end)
where parts ->> 'OUTFIT' in ('outfit_tshirt', 'outfit_hoodie', 'outfit_cardigan', 'outfit_usher');

update cosmetics set updated_at = now(), enabled = false
where key in ('outfit_tshirt', 'outfit_hoodie', 'outfit_cardigan', 'outfit_usher');
update cosmetics set updated_at = now(), sort_order = sort_order + 200
where category = 'OUTFIT' and unlock_type = 'MILESTONE';

-- Schuhe des Design-Teams im Urban-Stil, wie die Outfits ein Teil je Farbe und vorerst alle von Anfang an frei. Die
-- Plüschschuhe gehören zum Bienenkostüm und haben nur eine Farbe.
insert into cosmetics (key, category, rarity, unlock_type, name_de, name_en, sort_order) values
    ('shoes_runner_blue', 'SHOES', 'COMMON', 'STARTER', 'Laufschuhe mit blauen Akzenten',
     'Running shoes with blue accents', 10),
    ('shoes_runner_green', 'SHOES', 'COMMON', 'STARTER', 'Laufschuhe mit grünen Akzenten',
     'Running shoes with green accents', 20),
    ('shoes_runner_black', 'SHOES', 'COMMON', 'STARTER', 'Schwarze Laufschuhe', 'Black running shoes', 30),
    ('shoes_high_top_red', 'SHOES', 'COMMON', 'STARTER', 'Rote High-Tops', 'Red high-tops', 40),
    ('shoes_high_top_navy', 'SHOES', 'COMMON', 'STARTER', 'Dunkelblaue High-Tops', 'Navy high-tops', 50),
    ('shoes_high_top_green', 'SHOES', 'COMMON', 'STARTER', 'Dunkelgrüne High-Tops', 'Dark green high-tops', 60),
    ('shoes_boot_wheat', 'SHOES', 'COMMON', 'STARTER', 'Gelbe Boots', 'Wheat boots', 70),
    ('shoes_boot_black', 'SHOES', 'COMMON', 'STARTER', 'Schwarze Boots', 'Black boots', 80),
    ('shoes_slip_on_checker_black', 'SHOES', 'COMMON', 'STARTER', 'Slip-ons mit Karo', 'Checkered slip-ons', 90),
    ('shoes_slip_on_checker_pink', 'SHOES', 'COMMON', 'STARTER', 'Slip-ons mit rosa Karo', 'Pink checkered slip-ons',
     100),
    ('shoes_slip_on_black', 'SHOES', 'COMMON', 'STARTER', 'Schwarze Slip-ons', 'Black slip-ons', 110),
    ('shoes_slip_on_white', 'SHOES', 'COMMON', 'STARTER', 'Weiße Slip-ons', 'White slip-ons', 120),
    ('shoes_fluffy', 'SHOES', 'COMMON', 'STARTER', 'Plüschschuhe', 'Fluffy shoes', 130);

-- Platzhalter ohne Bild: Wer sie trägt, bekommt die nächstliegenden Schuhe des Teams; die Verwaltung kann sie wieder
-- einschalten.
update avatars set parts = parts || jsonb_build_object('SHOES', case parts ->> 'SHOES'
        when 'shoes_sneaker_black' then 'shoes_runner_black'
        when 'shoes_sneaker_green' then 'shoes_runner_green'
        when 'shoes_red_sneaker' then 'shoes_high_top_red'
        when 'shoes_loafer_black' then 'shoes_slip_on_black'
        else 'shoes_boot_wheat'
    end)
where parts ->> 'SHOES' in ('shoes_sneaker_black', 'shoes_sneaker_green', 'shoes_red_sneaker', 'shoes_loafer_black',
    'shoes_loafer_brown');

update cosmetics set updated_at = now(), enabled = false, sort_order = sort_order + 200
where key in ('shoes_sneaker_black', 'shoes_sneaker_green', 'shoes_red_sneaker', 'shoes_loafer_black',
    'shoes_loafer_brown');
