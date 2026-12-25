-- Gesehen mit Datum und Uhrzeit statt nur mit Datum. Vorhandene Werte gelten als Mitternacht in Berlin.
alter table entries rename column watched_on to watched_at;
alter table entries alter column watched_at type timestamptz
    using watched_at::timestamp at time zone 'Europe/Berlin';

-- Listen je Status (Gesehen, Watchlist) sind die häufigste Abfrage
create index entries_user_status_idx on entries (user_id, status);
