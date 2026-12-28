-- Auf Wunsch des Teams werden abgebrochene Filme nicht mehr getrackt; den Status DROPPED gibt es nicht mehr.
-- Vorhandene abgebrochene Einträge kommen auf die Watchlist, damit kein Film aus der Liste verschwindet.
-- Eine Bewertung haben sie nie (entries_rating_only_watched), ein Gesehen-Datum gibt es nur bei gesehenen
-- Filmen. Die Version zählt hoch, damit ein Gerät mit altem Stand nicht unbemerkt überschreibt.
update entries
set status     = 'WATCHLIST',
    watched_on = null,
    version    = version + 1,
    updated_at = now()
where status = 'DROPPED';

alter table entries drop constraint entries_status_check;
alter table entries add constraint entries_status_check check (status in ('WATCHED', 'WATCHLIST'));
