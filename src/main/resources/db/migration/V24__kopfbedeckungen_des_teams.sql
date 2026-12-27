-- Kopfbedeckungen des Design-Teams im Urban-Stil, fertig gefärbt (die App färbt sie nicht). Gedacht sind sie wie die
-- Mütze als Belohnungen: Basecap und Fischerhut COMMON, Kopfhörer RARE, Krone LEGENDARY. Meilensteine und Cosmetics
-- sind vorerst nicht verbunden (V18); bis das Team sie in der Verwaltung verbindet, sind sie gesperrt.
insert into cosmetics (key, category, rarity, unlock_type, name_de, name_en, sort_order) values
    ('headwear_cap', 'HEADWEAR', 'COMMON', 'MILESTONE', 'Basecap', 'Baseball cap', 10),
    ('headwear_bucket_hat', 'HEADWEAR', 'COMMON', 'MILESTONE', 'Fischerhut', 'Bucket hat', 30),
    ('headwear_headphones', 'HEADWEAR', 'RARE', 'MILESTONE', 'Kopfhörer', 'Headphones', 40),
    ('headwear_crown', 'HEADWEAR', 'LEGENDARY', 'MILESTONE', 'Krone', 'Crown', 50);

update cosmetics set sort_order = 20, updated_at = now() where key = 'headwear_beanie';

-- Die Basecap sitzt etwas höher, damit der Schirm über den Augenbrauen endet.
update cosmetics set placement_height = 25, updated_at = now() where key = 'headwear_cap';
