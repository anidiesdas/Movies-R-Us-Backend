-- Bis zu drei Abzeichen stehen im Profil angepinnt ganz vorne; ohne Platz gilt die Reihenfolge des Freischaltens.
alter table badges add column pin_position smallint;
alter table badges add constraint badges_pin_position_check check (pin_position between 1 and 3);
alter table badges add constraint badges_user_pin_unique unique (user_id, pin_position);
