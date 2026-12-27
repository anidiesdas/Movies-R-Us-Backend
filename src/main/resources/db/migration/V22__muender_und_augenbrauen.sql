-- Gesicht des Design-Teams: zehn Münder, Augenbrauen als eigene Ebene, Hellbraun als Haarfarbe und eine
-- Feinjustierung je Teil für die Regler.

-- Hellbraun kommt als neunte Haarfarbe dazu; die App färbt damit auch die Augenbrauen.
alter table avatars drop constraint avatars_hair_color_check;
alter table avatars add constraint avatars_hair_color_check
    check (hair_color in ('BLACK', 'DARK_BROWN', 'CHESTNUT', 'LIGHT_BROWN', 'BLOND', 'GINGER', 'PINK', 'TEAL',
                          'SILVER'));

-- Zehn Münder im 2D-Stil in der Reihenfolge des Design-Teams: schwarze Linien, die Zunge ist rot gezeichnet.
-- Zunge raus und Katzenmund gibt es darin nicht; Avatare damit bekommen Lachen bzw. Lächeln.
insert into cosmetics (key, category, rarity, unlock_type, name_de, name_en, sort_order) values
    ('mouth_wide', 'MOUTH', 'COMMON', 'STARTER', 'Breites Lächeln', 'Wide smile', 20),
    ('mouth_wavy', 'MOUTH', 'COMMON', 'STARTER', 'Wellig', 'Wavy', 60),
    ('mouth_dimple', 'MOUTH', 'COMMON', 'STARTER', 'Grübchen', 'Dimple', 70),
    ('mouth_grimace', 'MOUTH', 'COMMON', 'STARTER', 'Grimasse', 'Grimace', 90);

update cosmetics set updated_at = now(), sort_order = case key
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

update cosmetics set updated_at = now(), placement_height = 8 where key = 'eyes_happy';
update cosmetics set updated_at = now(), placement_size = 80 where category = 'NOSE';
