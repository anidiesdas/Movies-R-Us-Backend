-- Nutzernamen statt Anzeigenamen: eindeutig wie bei Instagram, in der App mit @ davor.
-- Erlaubt sind a–z, 0–9, Punkt und Unterstrich (3 bis 30 Zeichen), klein geschrieben gespeichert;
-- kein Punkt am Anfang oder Ende und keine zwei Punkte hintereinander.
alter table users add column username text;

-- Bestehende Konten: Anzeigename ohne unerlaubte Zeichen plus ID, z. B. „ani_1“; so ist jeder Name eindeutig
update users
set username = coalesce(
        nullif(left(trim(both '.' from regexp_replace(
            regexp_replace(lower(display_name), '[^a-z0-9._]', '', 'g'), '\.{2,}', '.', 'g')), 20), ''),
        'user') || '_' || id;

alter table users
    alter column username set not null,
    add constraint users_username_unique unique (username),
    add constraint users_username_format check (
        username ~ '^[a-z0-9._]{3,30}$'
        and left(username, 1) <> '.'
        and right(username, 1) <> '.'
        and position('..' in username) = 0),
    drop column display_name;
