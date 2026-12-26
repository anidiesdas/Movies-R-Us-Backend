-- Avatar im 2D-Stil: Haut, Haare und Augen färbt die App selbst.
--
-- Statt eines Teils je Farbe gibt es jedes Teil nur einmal; Haut-, Haar- und Augenfarbe stehen am Avatar.
-- Die Hautfarbe färbt Körper und Nase, die Haarfarbe Frisur und Haare hinten, die Augenfarbe die Iris.
-- Die Farbwerte stehen im Frontend, hier nur ihre Schlüssel: sechs Hautfarben von hell nach dunkel, acht
-- Haarfarben und neun Augenfarben.
alter table avatars
    add column skin_tone  varchar(20) not null default 'SKIN_3',
    add column hair_color varchar(20) not null default 'DARK_BROWN',
    add column eye_color  varchar(20) not null default 'DARK_BROWN',
    add constraint avatars_skin_tone_check
        check (skin_tone in ('SKIN_1', 'SKIN_2', 'SKIN_3', 'SKIN_4', 'SKIN_5', 'SKIN_6')),
    add constraint avatars_hair_color_check
        check (hair_color in ('BLACK', 'DARK_BROWN', 'CHESTNUT', 'LIGHT_BROWN', 'BLOND', 'GINGER', 'PINK', 'TEAL',
                              'SILVER')),
    add constraint avatars_eye_color_check
        check (eye_color in ('BLACK', 'GREY', 'LIGHT_BLUE', 'DARK_BLUE', 'LIGHT_GREEN', 'DARK_GREEN',
                             'LIGHT_BROWN', 'DARK_BROWN', 'RED'));

-- Farben aus den bisherigen Teilen übernehmen: Figur in fünf Hautfarben, Haare in fünf Farben
update avatars set skin_tone = case parts ->> 'BODY'
        when 'body_1' then 'SKIN_1'
        when 'body_2' then 'SKIN_2'
        when 'body_4' then 'SKIN_5'
        when 'body_5' then 'SKIN_6'
        else 'SKIN_3'
    end;

update avatars set hair_color = case substring(coalesce(parts ->> 'HAIR_FRONT', '') from '_([a-z]+)$')
        when 'blond' then 'BLOND'
        when 'brown' then 'CHESTNUT'
        when 'black' then 'BLACK'
        when 'red' then 'GINGER'
        when 'grey' then 'SILVER'
        else hair_color
    end
where parts ->> 'HAIR_FRONT' ~ '^hair_(shaggy|quiff|swept|wavy|parted)_(blond|brown|black|red|grey)$';

-- Eine Figur statt einer je Hautfarbe
insert into cosmetics (key, category, rarity, unlock_type, name_de, name_en, sort_order) values
    ('body_base', 'BODY', 'COMMON', 'STARTER', 'Figur', 'Figure', 10);

-- Fünfzehn Frisuren des Design-Teams in seiner Reihenfolge und lange Haare hinten, alle ohne Farbe. Seitenscheitel und
-- Mittelscheitel gibt es darin nicht mehr; ihre Avatare bekommen weiter unten Strubbelig bzw. Mittellang. Kurze
-- Schnitte, kurze Locken und der Dutt sperren die Haare hinten.
insert into cosmetics (key, category, rarity, unlock_type, name_de, name_en, sort_order, blocks_hair_back) values
    ('hair_shaggy', 'HAIR_FRONT', 'COMMON', 'STARTER', 'Strubbelig', 'Shaggy', 10, true),
    ('hair_bob', 'HAIR_FRONT', 'COMMON', 'STARTER', 'Bob mit Pony', 'Bob with bangs', 20, false),
    ('hair_afro', 'HAIR_FRONT', 'COMMON', 'STARTER', 'Afro', 'Afro', 30, false),
    ('hair_medium', 'HAIR_FRONT', 'COMMON', 'STARTER', 'Mittellang', 'Medium length', 40, false),
    ('hair_locs', 'HAIR_FRONT', 'COMMON', 'STARTER', 'Dreadlocks', 'Locs', 50, false),
    ('hair_pigtails', 'HAIR_FRONT', 'COMMON', 'STARTER', 'Zwei Zöpfe', 'Pigtails', 60, false),
    ('hair_wavy', 'HAIR_FRONT', 'COMMON', 'STARTER', 'Lange Wellen', 'Long waves', 70, false),
    ('hair_quiff', 'HAIR_FRONT', 'COMMON', 'STARTER', 'Tolle', 'Quiff', 80, true),
    ('hair_bun', 'HAIR_FRONT', 'COMMON', 'STARTER', 'Dutt', 'Bun', 90, true),
    ('hair_layered', 'HAIR_FRONT', 'COMMON', 'STARTER', 'Stufenschnitt', 'Layered', 100, false),
    ('hair_shoulder', 'HAIR_FRONT', 'COMMON', 'STARTER', 'Schulterlang', 'Shoulder length', 110, false),
    ('hair_straight', 'HAIR_FRONT', 'COMMON', 'STARTER', 'Lang und glatt', 'Long and straight', 120, false),
    ('hair_curls_short', 'HAIR_FRONT', 'COMMON', 'STARTER', 'Kurze Locken', 'Short curls', 130, true),
    ('hair_curls_medium', 'HAIR_FRONT', 'COMMON', 'STARTER', 'Locken mittellang', 'Medium curls', 140, false),
    ('hair_curls_long', 'HAIR_FRONT', 'COMMON', 'STARTER', 'Lange Locken', 'Long curls', 150, false);

update cosmetics set enabled = true, sort_order = 10 where key = 'hair_back_long';

update avatars set parts = parts
        || jsonb_build_object('BODY', 'body_base')
        || case
            when parts ->> 'HAIR_FRONT' ~ '^hair_(shaggy|quiff|swept|wavy|parted)_[a-z]+$'
                then jsonb_build_object('HAIR_FRONT', substring(parts ->> 'HAIR_FRONT' from '^(hair_[a-z]+)_'))
            else '{}'::jsonb
        end
        || case
            when parts ->> 'HAIR_BACK' ~ '^hair_back_long_[a-z]+$'
                then jsonb_build_object('HAIR_BACK', 'hair_back_long')
            else '{}'::jsonb
        end;

-- Teile je Farbe gibt es nicht mehr; ihre hochgeladenen Bilder gehen mit (on delete cascade)
delete from cosmetics
where key ~ '^body_[1-5]$'
   or key ~ '^hair_(shaggy|quiff|swept|wavy|parted)_(blond|brown|black|red|grey)$'
   or key ~ '^hair_back_long_(blond|brown|black|red|grey)$';

-- Die Studio-Hintergründe waren Bilder im 3D-Stil; Avatare damit bekommen den Kinosaal
update cosmetics set enabled = false where key like 'background_studio_%';
update avatars set parts = parts || jsonb_build_object('BACKGROUND', 'background_cinema')
where parts ->> 'BACKGROUND' like 'background_studio_%';

-- Zehn Augenpaare im 2D-Stil in der Reihenfolge des Bogens vom Design-Team. Punktaugen, Verliebt und Besorgt
-- gibt es darin nicht; Avatare damit bekommen Kulleraugen bzw. Funkelnd.
insert into cosmetics (key, category, rarity, unlock_type, name_de, name_en, sort_order) values
    ('eyes_annoyed', 'FACE', 'COMMON', 'STARTER', 'Genervt', 'Annoyed', 10),
    ('eyes_lashes', 'FACE', 'COMMON', 'STARTER', 'Wimpern', 'Lashes', 20),
    ('eyes_bored', 'FACE', 'COMMON', 'STARTER', 'Gelangweilt', 'Bored', 70);

update cosmetics set sort_order = case key
        when 'eyes_happy' then 30
        when 'eyes_wink' then 40
        when 'eyes_sparkle' then 50
        when 'eyes_sleepy' then 60
        when 'eyes_wide' then 80
        when 'eyes_skeptical' then 90
        when 'eyes_fierce' then 100
        else sort_order
    end
where category = 'FACE';

update avatars set parts = parts || jsonb_build_object('FACE', case parts ->> 'FACE'
        when 'eyes_hearts' then 'eyes_sparkle'
        else 'eyes_wide'
    end)
where parts ->> 'FACE' in ('eyes_dot', 'eyes_hearts', 'eyes_worried');

delete from cosmetics where key in ('eyes_dot', 'eyes_hearts', 'eyes_worried');

-- Fünf Nasen im 2D-Stil: nur schwarze Linien, die Hautfarbe kommt vom Gesicht darunter. Rund und Oval
-- gibt es darin nicht; Avatare damit bekommen Punkt bzw. U-Form.
insert into cosmetics (key, category, rarity, unlock_type, name_de, name_en, sort_order) values
    ('nose_hook', 'NOSE', 'COMMON', 'STARTER', 'Haken', 'Hook', 10),
    ('nose_dot', 'NOSE', 'COMMON', 'STARTER', 'Punkt', 'Dot', 20),
    ('nose_arch', 'NOSE', 'COMMON', 'STARTER', 'Bogen', 'Arch', 30),
    ('nose_u', 'NOSE', 'COMMON', 'STARTER', 'U-Form', 'U shape', 40),
    ('nose_curve', 'NOSE', 'COMMON', 'STARTER', 'Schwung', 'Curve', 50);

update avatars set parts = parts || jsonb_build_object('NOSE', case parts ->> 'NOSE'
        when 'nose_oval' then 'nose_u'
        else 'nose_dot'
    end)
where parts ->> 'NOSE' in ('nose_round', 'nose_oval');

delete from cosmetics where key in ('nose_round', 'nose_oval');

-- Zehn Münder im 2D-Stil in der Reihenfolge des Design-Teams: schwarze Linien, die Zunge ist rot gezeichnet.
-- Zunge raus und Katzenmund gibt es darin nicht; Avatare damit bekommen Lachen bzw. Lächeln.
insert into cosmetics (key, category, rarity, unlock_type, name_de, name_en, sort_order) values
    ('mouth_wide', 'MOUTH', 'COMMON', 'STARTER', 'Breites Lächeln', 'Wide smile', 20),
    ('mouth_wavy', 'MOUTH', 'COMMON', 'STARTER', 'Wellig', 'Wavy', 60),
    ('mouth_dimple', 'MOUTH', 'COMMON', 'STARTER', 'Grübchen', 'Dimple', 70),
    ('mouth_grimace', 'MOUTH', 'COMMON', 'STARTER', 'Grimasse', 'Grimace', 90);

update cosmetics set sort_order = case key
        when 'mouth_smile' then 10
        when 'mouth_smirk' then 30
        when 'mouth_neutral' then 40
        when 'mouth_surprised' then 50
        when 'mouth_laugh' then 80
        when 'mouth_sad' then 100
        else sort_order
    end
where category = 'MOUTH';

update avatars set parts = parts || jsonb_build_object('MOUTH', case parts ->> 'MOUTH'
        when 'mouth_tongue' then 'mouth_laugh'
        else 'mouth_smile'
    end)
where parts ->> 'MOUTH' in ('mouth_tongue', 'mouth_cat');

delete from cosmetics where key in ('mouth_tongue', 'mouth_cat');

-- Augenbrauen als eigene, freiwillige Ebene über den Augen; die App färbt sie mit der Haarfarbe. Zehn Formen in der
-- Reihenfolge des Design-Teams.
alter table cosmetics drop constraint cosmetics_category_check;
alter table cosmetics add constraint cosmetics_category_check
    check (category in ('BACKGROUND', 'AURA', 'HAIR_BACK', 'BODY', 'FACE', 'EYEBROWS', 'NOSE', 'MOUTH', 'SHOES',
                        'OUTFIT', 'HAND_ITEM', 'HAIR_FRONT', 'FACE_ACCESSORY', 'HEADWEAR', 'PET', 'FRAME', 'STATUS'));

insert into cosmetics (key, category, rarity, unlock_type, name_de, name_en, sort_order) values
    ('brows_block', 'EYEBROWS', 'COMMON', 'STARTER', 'Kantig', 'Block', 10),
    ('brows_soft', 'EYEBROWS', 'COMMON', 'STARTER', 'Sanft', 'Soft', 20),
    ('brows_thin', 'EYEBROWS', 'COMMON', 'STARTER', 'Schmal', 'Thin', 30),
    ('brows_angry', 'EYEBROWS', 'COMMON', 'STARTER', 'Wütend', 'Angry', 40),
    ('brows_raised', 'EYEBROWS', 'COMMON', 'STARTER', 'Hochgezogen', 'Raised', 50),
    ('brows_worried', 'EYEBROWS', 'COMMON', 'STARTER', 'Besorgt', 'Worried', 60),
    ('brows_stern', 'EYEBROWS', 'COMMON', 'STARTER', 'Streng', 'Stern', 70),
    ('brows_flat', 'EYEBROWS', 'COMMON', 'STARTER', 'Gerade', 'Flat', 80),
    ('brows_skeptical', 'EYEBROWS', 'COMMON', 'STARTER', 'Skeptisch', 'Skeptical', 90),
    ('brows_bushy', 'EYEBROWS', 'COMMON', 'STARTER', 'Buschig', 'Bushy', 100);

-- Augenbrauen wie die Augen in drei Stufen einstellbar (1 tiefer, enger oder kleiner, 2 wie gezeichnet, 3 höher,
-- weiter oder größer); Höhe und Abstand kommen zu denen der Augen dazu.
alter table avatars
    add column brow_height smallint not null default 2 check (brow_height between 1 and 3),
    add column brow_spacing smallint not null default 2 check (brow_spacing between 1 and 3),
    add column brow_size smallint not null default 2 check (brow_size between 1 and 3);

-- Feinjustierung je Teil für Stufe 2 der Regler, in Bildpunkten der Zeichenfläche (432 × 576); die Stufen 1 und 3
-- liegen einen festen Schritt darunter und darüber. Fröhliche Augen sitzen eine Stufe höher, Nasen sind kleiner.
alter table cosmetics
    add column placement_height smallint not null default 0 check (placement_height between -60 and 60),
    add column placement_size smallint not null default 100 check (placement_size between 40 and 200),
    add column placement_spacing smallint not null default 0 check (placement_spacing between -60 and 60);

update cosmetics set placement_height = 8 where key = 'eyes_happy';
update cosmetics set placement_size = 80 where category = 'NOSE';

-- Seitenscheitel und Mittelscheitel aus den Farbteilen oben gibt es nicht als Teil; ihre Avatare bekommen die
-- nächstliegenden Frisuren des Design-Teams.
update avatars set parts = parts || jsonb_build_object('HAIR_FRONT', case parts ->> 'HAIR_FRONT'
        when 'hair_swept' then 'hair_shaggy'
        else 'hair_medium'
    end)
where parts ->> 'HAIR_FRONT' in ('hair_swept', 'hair_parted');

-- Kopfbedeckungen des Design-Teams im Urban-Stil, fertig gefärbt (die App färbt sie nicht). Die Mütze gibt es
-- schon als Belohnung für Level 20; die anderen sind weitere Belohnungsfelder: Feld 35 und 45 COMMON, Feld 40 RARE,
-- Level 100 LEGENDARY. Die Basecap sitzt etwas höher, damit der Schirm über den Augenbrauen endet.
insert into milestones (key, type, target, sort_order)
select 'LEVEL_' || level, 'LEVEL_REACHED', level, 1000 + level
from (values (35), (40), (45), (100)) as levels (level)
where not exists (select 1 from milestones m where m.key = 'LEVEL_' || level);

insert into cosmetics (key, category, rarity, unlock_type, milestone_id, name_de, name_en, sort_order)
select c.key, 'HEADWEAR', c.rarity, 'MILESTONE', m.id, c.name_de, c.name_en, c.sort_order
from (values
    ('headwear_cap', 'COMMON', 'LEVEL_35', 'Basecap', 'Baseball cap', 10),
    ('headwear_bucket_hat', 'COMMON', 'LEVEL_45', 'Fischerhut', 'Bucket hat', 30),
    ('headwear_headphones', 'RARE', 'LEVEL_40', 'Kopfhörer', 'Headphones', 40),
    ('headwear_crown', 'LEGENDARY', 'LEVEL_100', 'Krone', 'Crown', 50)
) as c (key, rarity, milestone, name_de, name_en, sort_order)
join milestones m on m.key = c.milestone;

update cosmetics set sort_order = 20 where key = 'headwear_beanie';
update cosmetics set placement_height = 25 where key = 'headwear_cap';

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

-- Der schwarze Pulli mit Jeans in vier Farben bleibt, in der Reihenfolge Blau, Hellblau, Grau, Schwarz
update cosmetics c set sort_order = s.sort_order, name_de = s.name_de, name_en = s.name_en
from (values
    ('outfit_sweater_blue_jeans', 90, 'Pulli & blaue Jeans', 'Jumper & blue jeans'),
    ('outfit_sweater_light_blue_jeans', 100, 'Pulli & hellblaue Jeans', 'Jumper & light blue jeans'),
    ('outfit_sweater_grey_jeans', 110, 'Pulli & graue Jeans', 'Jumper & grey jeans'),
    ('outfit_sweater_black_jeans', 120, 'Pulli & schwarze Jeans', 'Jumper & black jeans')
) as s (key, sort_order, name_de, name_en)
where c.key = s.key;

-- Platzhalter ohne Bild: Wer sie trägt, bekommt das nächstliegende Outfit des Teams; die Verwaltung kann sie wieder
-- einschalten. Die Belohnungen für Abzeichen bleiben, bis das Team ihre Bilder liefert, und stehen hinten.
update avatars set parts = parts || jsonb_build_object('OUTFIT', case parts ->> 'OUTFIT'
        when 'outfit_tshirt' then 'outfit_tshirt_blue_jeans'
        else 'outfit_sweater_blue_jeans'
    end)
where parts ->> 'OUTFIT' in ('outfit_tshirt', 'outfit_hoodie', 'outfit_cardigan', 'outfit_usher');

update cosmetics set enabled = false where key in ('outfit_tshirt', 'outfit_hoodie', 'outfit_cardigan', 'outfit_usher');
update cosmetics set sort_order = sort_order + 200 where category = 'OUTFIT' and unlock_type = 'MILESTONE';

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

update cosmetics set enabled = false, sort_order = sort_order + 200
where key in ('shoes_sneaker_black', 'shoes_sneaker_green', 'shoes_red_sneaker', 'shoes_loafer_black',
    'shoes_loafer_brown');
