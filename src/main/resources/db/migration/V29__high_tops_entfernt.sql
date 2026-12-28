-- Auf Wunsch des Teams entfallen die High-Tops ganz. Wer sie trägt, im Avatar oder in einem gespeicherten Outfit,
-- bekommt die weißen Sneaker. Anders als bei früheren Platzhaltern werden die Teile gelöscht statt ausgeschaltet;
-- hochgeladene Bilder fallen per "on delete cascade" mit weg.
update avatars set parts = parts || jsonb_build_object('SHOES', 'shoes_trainer_white')
where parts ->> 'SHOES' in ('shoes_high_top_red', 'shoes_high_top_navy', 'shoes_high_top_green');
update avatar_looks set parts = parts || jsonb_build_object('SHOES', 'shoes_trainer_white')
where parts ->> 'SHOES' in ('shoes_high_top_red', 'shoes_high_top_navy', 'shoes_high_top_green');

delete from cosmetics where key in ('shoes_high_top_red', 'shoes_high_top_navy', 'shoes_high_top_green');
