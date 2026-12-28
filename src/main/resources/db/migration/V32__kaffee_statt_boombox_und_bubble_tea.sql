-- Auf Wunsch des Teams zeichnet es die Gegenstände in der Hand neu. Handy, Skateboard und Spraydose behalten ihre
-- Schlüssel und bekommen nur neue Bilder im Frontend. Boombox und Bubble Tea entfallen, neu ist ein Kaffeebecher.
-- Wer Boombox oder Bubble Tea trägt, im Avatar oder in einem gespeicherten Outfit, hält danach nichts in der Hand;
-- das Hand-Item ist freiwillig. Hochgeladene Bilder fallen per "on delete cascade" mit weg.
update avatars set parts = parts - 'HAND_ITEM'
where parts ->> 'HAND_ITEM' in ('hand_boombox', 'hand_bubble_tea');
update avatar_looks set parts = parts - 'HAND_ITEM'
where parts ->> 'HAND_ITEM' in ('hand_boombox', 'hand_bubble_tea');

delete from cosmetics where key in ('hand_boombox', 'hand_bubble_tea');

insert into cosmetics (key, category, rarity, unlock_type, name_de, name_en, sort_order) values
    ('hand_coffee', 'HAND_ITEM', 'COMMON', 'STARTER', 'Kaffeebecher', 'Coffee cup', 110);
