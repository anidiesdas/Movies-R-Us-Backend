-- Gespeicherte Outfits: Jede Person kann Zusammenstellungen aus Haaren, Kleidung, Schuhen und Zubehör mit
-- Haarfarbe unter einem Namen speichern und später mit einem Klick wieder anziehen. Figur, Gesicht und alles
-- um die Figur herum gehören nicht dazu. Wird das Konto gelöscht, verschwinden sie mit.
create table avatar_looks (
    id         bigint generated always as identity primary key,
    user_id    bigint      not null references users (id) on delete cascade,
    name       text        not null check (char_length(name) between 1 and 30),
    parts      jsonb       not null,
    hair_color text        not null
        check (hair_color in ('BLACK', 'DARK_BROWN', 'CHESTNUT', 'LIGHT_BROWN', 'BLOND', 'GINGER', 'PINK', 'TEAL',
                              'SILVER')),
    created_at timestamptz not null default now()
);

create index avatar_looks_user_idx on avatar_looks (user_id);
