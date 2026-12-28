-- Mehrere Avatare je Person: Jede Person kann mehrere Avatare speichern und wählt einen davon als Profilbild.
-- Der aktive Avatar ist das Profilbild überall in der App. Bestehende Avatare werden der aktive ihrer Person.
-- Später können andere Funktionen (etwa „Dies oder das“) einen der Avatare wählen; dafür hat jeder eine ID.
alter table avatars drop constraint avatars_user_unique;
alter table avatars add column active boolean not null default true;
alter table avatars alter column active set default false;

-- Höchstens ein aktiver Avatar je Person
create unique index avatars_one_active_per_user on avatars (user_id) where active;
create index avatars_user_idx on avatars (user_id);

-- Gespeicherte Outfits entfallen: Wer eine andere Zusammenstellung behalten will, speichert einen weiteren Avatar.
drop table avatar_looks;
