-- Geschmacksprofil: gewichtete Merkmale (Genres, Jahrzehnte, Stichwörter, Regie, Besetzung) je Person.
-- Es wird aus der Filmliste neu berechnet; die Tabelle hält den letzten Stand für Vorschläge und Gruppen.
create table taste_profiles (
    id         bigint      generated always as identity primary key,
    user_id    bigint      not null unique references users (id) on delete cascade,
    weights    jsonb       not null,
    updated_at timestamptz not null,
    created_at timestamptz not null default now()
);
