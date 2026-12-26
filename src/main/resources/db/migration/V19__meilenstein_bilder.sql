-- Icons der Meilensteine, die das Team in der Verwaltung hochlädt. Ohne Zeile zeigt das Frontend sein eigenes Icon.
create table milestone_images (
    id           bigint generated always as identity primary key,
    milestone_id bigint      not null references milestones (id) on delete cascade,
    content_type text        not null,
    data         bytea       not null,
    updated_at   timestamptz not null,
    created_at   timestamptz not null default now(),
    constraint milestone_images_milestone_unique unique (milestone_id),
    constraint milestone_images_type_check check (content_type in ('image/webp', 'image/png')),
    constraint milestone_images_size_check check (octet_length(data) <= 2097152)
);
