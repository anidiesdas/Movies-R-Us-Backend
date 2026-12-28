-- Zweite Feedback-Runde des Teams zum Avatar-Editor:
-- Aura, Rahmen, Status-Bubble und die Hintergründe Kinosaal, Nachthimmel und Pastell-Bühne (dazu die gesperrten
-- SVG-Hintergründe Autokino, Retro-Kino und Sternennacht) entfallen ganz. Gegenstände in der Hand sind ausgeschaltet;
-- stattdessen gibt es fünf Haustiere. Kopfbedeckungen gibt es in je fünf Farben, alle im Starter-Set, damit das Team
-- sie ausprobieren kann. Das Studio mit Raster wird in sechs Farben der neue Standard-Hintergrund. Dazu das T-Shirt
-- mit Logo als Farbvariante des T-Shirts, schwarze Sneaker, kein Mund „Grübchen“ mehr und neue Feinjustierungen.

-- Wer Entfallenes trägt, im Avatar oder in einem gespeicherten Outfit, verliert es; ein entfallener Hintergrund wird
-- zum Studio mit Raster, das Grübchen zum Lächeln.
update avatars set updated_at = now(), parts = (parts - 'AURA' - 'FRAME' - 'STATUS' - 'HAND_ITEM')
    || case when parts ->> 'BACKGROUND' in ('background_cinema', 'background_night_sky', 'background_pastel_stage',
            'background_drive_in', 'background_retro_cinema', 'background_starry_night')
        then jsonb_build_object('BACKGROUND', 'background_grid_studio') else '{}'::jsonb end
    || case when parts ->> 'MOUTH' = 'mouth_dimple'
        then jsonb_build_object('MOUTH', 'mouth_smile') else '{}'::jsonb end;
update avatar_looks set parts = parts - 'AURA' - 'FRAME' - 'STATUS' - 'HAND_ITEM';

-- Gelöscht statt ausgeschaltet, wie bei den High-Tops (V29); hochgeladene Bilder fallen per "on delete cascade" weg
delete from cosmetics where category in ('AURA', 'FRAME', 'STATUS')
    or key in ('background_cinema', 'background_night_sky', 'background_pastel_stage', 'background_drive_in',
        'background_retro_cinema', 'background_starry_night', 'mouth_dimple');

-- Gegenstände in der Hand bleiben für später erhalten, die Verwaltung kann sie wieder einschalten
update cosmetics set enabled = false, updated_at = now() where category = 'HAND_ITEM';

-- Kopfbedeckungen: alle im Starter-Set, die bisherigen fünf sind jeweils die erste Farbe
update cosmetics set unlock_type = 'STARTER', milestone_id = null, updated_at = now(),
    name_de = case key
        when 'headwear_cap' then 'Basecap in Blau'
        when 'headwear_beanie' then 'Mütze in Orange'
        when 'headwear_bucket_hat' then 'Fischerhut in Oliv'
        when 'headwear_headphones' then 'Kopfhörer in Schwarz'
        when 'headwear_crown' then 'Krone mit Rubin'
    end,
    name_en = case key
        when 'headwear_cap' then 'Cap, blue'
        when 'headwear_beanie' then 'Beanie, orange'
        when 'headwear_bucket_hat' then 'Bucket hat, olive'
        when 'headwear_headphones' then 'Headphones, black'
        when 'headwear_crown' then 'Crown with ruby'
    end
where key in ('headwear_cap', 'headwear_beanie', 'headwear_bucket_hat', 'headwear_headphones', 'headwear_crown');

-- Bei der Krone wechselt nur der Kristall in der Mitte die Farbe
insert into cosmetics (key, category, rarity, unlock_type, name_de, name_en, sort_order) values
    ('headwear_cap_red', 'HEADWEAR', 'COMMON', 'STARTER', 'Basecap in Rot', 'Cap, red', 11),
    ('headwear_cap_black', 'HEADWEAR', 'COMMON', 'STARTER', 'Basecap in Schwarz', 'Cap, black', 12),
    ('headwear_cap_green', 'HEADWEAR', 'COMMON', 'STARTER', 'Basecap in Grün', 'Cap, green', 13),
    ('headwear_cap_pink', 'HEADWEAR', 'COMMON', 'STARTER', 'Basecap in Rosa', 'Cap, pink', 14),
    ('headwear_beanie_yellow', 'HEADWEAR', 'RARE', 'STARTER', 'Mütze in Senfgelb', 'Beanie, mustard', 21),
    ('headwear_beanie_burgundy', 'HEADWEAR', 'RARE', 'STARTER', 'Mütze in Bordeaux', 'Beanie, burgundy', 22),
    ('headwear_beanie_teal', 'HEADWEAR', 'RARE', 'STARTER', 'Mütze in Petrol', 'Beanie, teal', 23),
    ('headwear_beanie_grey', 'HEADWEAR', 'RARE', 'STARTER', 'Mütze in Grau', 'Beanie, grey', 24),
    ('headwear_bucket_hat_beige', 'HEADWEAR', 'COMMON', 'STARTER', 'Fischerhut in Beige', 'Bucket hat, beige', 31),
    ('headwear_bucket_hat_black', 'HEADWEAR', 'COMMON', 'STARTER', 'Fischerhut in Schwarz', 'Bucket hat, black', 32),
    ('headwear_bucket_hat_lavender', 'HEADWEAR', 'COMMON', 'STARTER', 'Fischerhut in Lavendel',
     'Bucket hat, lavender', 33),
    ('headwear_bucket_hat_denim', 'HEADWEAR', 'COMMON', 'STARTER', 'Fischerhut in Jeansblau', 'Bucket hat, denim', 34),
    ('headwear_headphones_white', 'HEADWEAR', 'RARE', 'STARTER', 'Kopfhörer in Weiß', 'Headphones, white', 41),
    ('headwear_headphones_red', 'HEADWEAR', 'RARE', 'STARTER', 'Kopfhörer in Rot', 'Headphones, red', 42),
    ('headwear_headphones_pink', 'HEADWEAR', 'RARE', 'STARTER', 'Kopfhörer in Rosa', 'Headphones, pink', 43),
    ('headwear_headphones_blue', 'HEADWEAR', 'RARE', 'STARTER', 'Kopfhörer in Blau', 'Headphones, blue', 44),
    ('headwear_crown_sapphire', 'HEADWEAR', 'LEGENDARY', 'STARTER', 'Krone mit Saphir', 'Crown with sapphire', 51),
    ('headwear_crown_emerald', 'HEADWEAR', 'LEGENDARY', 'STARTER', 'Krone mit Smaragd', 'Crown with emerald', 52),
    ('headwear_crown_amethyst', 'HEADWEAR', 'LEGENDARY', 'STARTER', 'Krone mit Amethyst', 'Crown with amethyst', 53),
    ('headwear_crown_diamond', 'HEADWEAR', 'LEGENDARY', 'STARTER', 'Krone mit Diamant', 'Crown with diamond', 54),
    -- Studio mit Raster in sechs Farben, direkt hinter dem blauen
    ('background_grid_studio_mint', 'BACKGROUND', 'COMMON', 'STARTER', 'Studio mit Raster in Mint',
     'Grid studio, mint', 101),
    ('background_grid_studio_lavender', 'BACKGROUND', 'COMMON', 'STARTER', 'Studio mit Raster in Lavendel',
     'Grid studio, lavender', 102),
    ('background_grid_studio_rose', 'BACKGROUND', 'COMMON', 'STARTER', 'Studio mit Raster in Rosé',
     'Grid studio, rose', 103),
    ('background_grid_studio_peach', 'BACKGROUND', 'COMMON', 'STARTER', 'Studio mit Raster in Pfirsich',
     'Grid studio, peach', 104),
    ('background_grid_studio_grey', 'BACKGROUND', 'COMMON', 'STARTER', 'Studio mit Raster in Grau',
     'Grid studio, grey', 105),
    -- Fünf Haustiere des Teams; die gesperrte Katze ohne Bild steht dahinter
    ('pet_bat_goggles', 'PET', 'COMMON', 'STARTER', 'Fledermaus mit Brille', 'Bat with goggles', 10),
    ('pet_yeti_ball', 'PET', 'COMMON', 'STARTER', 'Yeti mit Ball', 'Yeti with ball', 20),
    ('pet_yeti_angel', 'PET', 'COMMON', 'STARTER', 'Yeti-Engel auf Wolke', 'Angel yeti on a cloud', 30),
    ('pet_yeti_head', 'PET', 'COMMON', 'STARTER', 'Yeti auf dem Kopf', 'Yeti on your head', 40),
    ('pet_yeti_sitting', 'PET', 'COMMON', 'STARTER', 'Sitzender Yeti', 'Sitting yeti', 50),
    -- Das T-Shirt mit Logo ist eine weitere Farbe des T-Shirts mit Jeans-Shorts
    ('outfit_tshirt_logo_blue_jeans', 'OUTFIT', 'COMMON', 'STARTER', 'T-Shirt mit Logo & blaue Jeans-Shorts',
     'Logo T-shirt & blue denim shorts', 45),
    ('shoes_trainer_black', 'SHOES', 'COMMON', 'STARTER', 'Schwarze Sneaker', 'Black sneakers', 6);

update cosmetics set sort_order = 100, name_de = 'Studio mit Raster in Blau', name_en = 'Grid studio, blue',
    updated_at = now()
where key = 'background_grid_studio';
update cosmetics set sort_order = 60, updated_at = now() where key = 'pet_cat';

-- Feinjustierung: Basecap wie bisher höher, die neue Krone sitzt etwas tiefer auf dem Kopf, der neue Fischerhut
-- bleibt, wie er gezeichnet ist.
-- Die Nase „Haken“ ist eine Stufe größer (65 % × 1,25), die U-Form eine Stufe tiefer als gezeichnet.
update cosmetics set placement_height = 25, updated_at = now() where key like 'headwear\_cap%';
update cosmetics set placement_height = -15, updated_at = now() where key like 'headwear\_crown%';
update cosmetics set placement_height = 0, updated_at = now() where key like 'headwear\_bucket\_hat%';
update cosmetics set placement_size = 81, updated_at = now() where key = 'nose_hook';
update cosmetics set placement_height = -4, updated_at = now() where key = 'nose_u';
