-- Vorname, Nachname und Geburtsdatum für neue Konten Pflicht, bestehende Konten haben sie noch nicht
-- (Spalten erlauben null, bis die Person sie unter „Profil bearbeiten“ einträgt).
-- Die Nummer ist vorläufig und rückt auf die nächste freie, falls vorher ein anderer Pull Request
-- mit Migrationen nach main kommt.
alter table users
    add column first_name varchar(50),
    add column last_name varchar(50),
    add column birth_date date;

alter table users
    add constraint users_first_name_check check (first_name is null or length(trim(first_name)) between 1 and 50),
    add constraint users_last_name_check check (last_name is null or length(trim(last_name)) between 1 and 50),
    add constraint users_birth_date_check check (birth_date is null or birth_date >= date '1900-01-01');
