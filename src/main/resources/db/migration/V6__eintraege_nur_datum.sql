-- Gesehen wieder nur mit Datum, ohne Uhrzeit. Vorhandene Zeitpunkte zählen mit ihrem Tag in Berlin.
alter table entries rename column watched_at to watched_on;
alter table entries alter column watched_on type date
    using (watched_on at time zone 'Europe/Berlin')::date;
