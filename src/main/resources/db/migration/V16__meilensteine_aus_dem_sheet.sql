-- Meilensteine kommen aus dem Google Sheet des Teams (gamification/meilensteine.csv): Titel, Voraussetzung,
-- Hidden und Reihenfolge. Die Anwendung überträgt die Datei beim Start, wenn sie sich geändert hat.
alter table milestones
    add column hidden boolean not null default false,
    add column from_sheet boolean not null default false,
    add column description_de text,
    add column description_en text;

alter table milestones drop constraint milestones_type_check;
alter table milestones add constraint milestones_type_check
    check (type in ('MOVIES_WATCHED', 'MOVIES_RATED', 'DECADES_WATCHED', 'GENRES_WATCHED', 'MOVIES_ON_ONE_DAY',
        'COLLECTIONS_COMPLETED', 'LEVEL_REACHED', 'ONBOARDING_FINISHED', 'MOVIE_NIGHTS_JOINED', 'QUIZZES_WON',
        'SPECIAL'));
alter table milestones add constraint milestones_sheet_check
    check (not from_sheet or (badge and description_de is not null and description_en is not null));

-- Welcher Stand der Dateien zuletzt übertragen wurde
create table milestone_sheet_imports (
    id         bigint generated always as identity primary key,
    checksum   text        not null,
    created_at timestamptz not null default now()
);

-- Wer eine Gruppe gegründet hat (Meilenstein "Filmclub gegründet"); bisher das älteste Mitglied
alter table groups add column founded_by bigint references users (id) on delete set null;
update groups g set founded_by = (
    select m.user_id from group_members m where m.group_id = g.id order by m.joined_at, m.id limit 1);
create index groups_founded_by_idx on groups (founded_by);
