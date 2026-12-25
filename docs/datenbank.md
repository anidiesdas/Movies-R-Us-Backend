# Datenbank

PostgreSQL 17, Schema nur über Flyway (`src/main/resources/db/migration`). Hibernate prüft und erzeugt nichts (`quarkus.hibernate-orm.schema-management.strategy=none`).

## Datenbank starten

| Umgebung | Wie |
|---|---|
| Dev-Modus (`./mvnw quarkus:dev`) | Quarkus Dev Services startet `postgres:17-alpine` in Docker; Flyway spielt alle Skripte ein |
| Tests (`./mvnw verify`) | wie im Dev-Modus, eine frische Datenbank je Testlauf |
| Container (`docker compose up`) | Dienst `db` aus `docker-compose.yml`, Zugangsdaten aus `.env` |

Die Datenbank im Dev-Modus lässt sich in der Dev UI unter `http://localhost:8080/q/dev-ui` ansehen (Kachel „Datasources“). Die Verbindungsdaten zeigt Quarkus beim Start in der Konsole.

## Regeln

- Tabellen im Plural und in `snake_case`, Schlüssel `id bigint generated always as identity`, jede Tabelle hat `created_at`, änderbare Tabellen zusätzlich `updated_at`.
- Aufzählungen als `text` mit `check`-Bedingung, damit sie in SQL lesbar bleiben.
- JSON als `jsonb`.
- Fremdschlüssel auf `users` mit `on delete cascade`, damit „Konto löschen“ alle personenbezogenen Daten entfernt. Ausnahme: Wer einen Gruppenfilm hinzugefügt oder vorgeschlagen hat (`added_by`, `proposed_by`), wird beim Löschen auf `null` gesetzt; der Film bleibt der Gruppe erhalten.
- Filme werden über die `tmdb_id` referenziert, nicht über einen Fremdschlüssel auf `movies`. `movies` ist nur ein Zwischenspeicher und darf jederzeit geleert werden.
- Ein eingespieltes Skript wird nie geändert; jede Änderung ist ein neues Skript.

## Tabellen

### V1 – Konten

| Tabelle | Inhalt | Wichtige Regeln |
|---|---|---|
| `users` | Konto, eindeutiger Nutzername (`username`, klein, nur `a–z`, `0–9`, `.`, `_`), Land, eigene Streamingdienste (`integer[]` mit TMDB-Provider-IDs), Fehlversuche, Sperre | `email` eindeutig und klein geschrieben; `password_hash` nur BCrypt (Kosten 12); `username` eindeutig, 3–30 Zeichen, kein Punkt am Rand und keine zwei Punkte hintereinander (`check`); `country` zwei Großbuchstaben |
| `refresh_tokens` | Refresh-Tokens je Gerät | nur SHA-256-Hash gespeichert; `replaced_by_id` zeigt auf den Nachfolger nach einer Erneuerung |

### V2 – Katalog und Einträge

| Tabelle | Inhalt | Wichtige Regeln |
|---|---|---|
| `movies` | Zwischenspeicher der Filmdetails von TMDB, 7 Tage gültig | `tmdb_id` eindeutig; `payload` ist die Roh-Antwort, damit bei einem Ausfall von TMDB der letzte Stand gezeigt werden kann |
| `genres`, `keywords` | Genres und Stichwörter von TMDB | `tmdb_id` eindeutig; Grundlage für Geschmacksprofil und Statistiken |
| `movie_genres`, `movie_keywords` | Zuordnung Film ↔ Genre bzw. Stichwort | Paar eindeutig |
| `entries` | Filmliste einer Person (gesehen, Watchlist, abgebrochen) | eindeutig je `user_id` + `tmdb_id`; Bewertung 0,5–5 in 0,5er-Schritten und nur bei `WATCHED`; höchstens 10 Tags; `version` für Optimistic Locking; `watched_on` (`date`, seit `V6` wieder ohne Uhrzeit), `created_at` ist der Zeitpunkt des Speicherns. Endpunkte unter `/api/me/entries` |

### V3 – Gruppen

| Tabelle | Inhalt | Wichtige Regeln |
|---|---|---|
| `groups` | Gruppe mit Einladungscode und Wertungsmodus | `invite_code` eindeutig (8 Zeichen ohne `I`, `O`, `0`, `1`); Name 2–40 Zeichen |
| `group_members` | Mitgliedschaft mit Rolle `ADMIN` oder `MEMBER` | Paar eindeutig; verlässt der letzte Admin die Gruppe, wird das älteste Mitglied Admin; verlässt das letzte Mitglied die Gruppe, wird sie gelöscht |
| `group_movies` | Filme, die die Gruppe zusammen gesehen hat | eindeutig je Gruppe und Film |
| `group_movie_proposals` | Vorschläge der Mitglieder | Zustand `OPEN`, `ACCEPTED`, `REJECTED`; Endpunkte folgen in Meilenstein 5 |

### V5 – Erfahrungspunkte

| Tabelle | Inhalt | Wichtige Regeln |
|---|---|---|
| `xp_events` | Jede Gutschrift von Erfahrungspunkten mit Quelle (`ENTRY_WATCHED`, `ENTRY_RATED`, `ENTRY_REWATCHED`) und Referenz (ID des Eintrags, beim erneuten Sehen `ID:Nummer`) | eindeutig je `user_id` + `source` + `source_ref`, so zählt jede Quelle nur einmal; `points` ≥ 0; wird ein Eintrag gelöscht, verschwinden seine Gutschriften. Summe und Level unter `/api/me/progress`. `AVATAR_CREATED` (Referenz `avatar`) gibt es einmal für den ersten Avatar |
| `cosmetics` | Teile für den Avatar mit Kategorie, Seltenheit und Art der Freischaltung (`STARTER`, `LEVEL`, `BADGE`, `CHALLENGE`) | Seed in `V7`: Starter-Set mit 22 Teilen und erste Level-Belohnungen; `key` eindeutig; wird nur gelesen |
| `avatars` | Auswahl der Teile je Kategorie als JSON (`parts`) | eindeutig je `user_id`; nur freigeschaltete Teile; wird mit dem Konto gelöscht |

### V9 – Abzeichen

| Tabelle | Inhalt | Wichtige Regeln |
|---|---|---|
| `badges` | Verdiente Abzeichen mit Schlüssel (`badge_key`, z. B. `MOVIES_10`) und Zeitpunkt (`earned_at`) | eindeutig je `user_id` + `badge_key`; die Regeln stehen im Code (`BadgeKey`, `BadgeRules`); bleibt, wenn Einträge gelöscht werden; jedes Abzeichen bringt einmal 25 XP (`BADGE_EARNED`, Referenz ist der Schlüssel); wird mit dem Konto gelöscht |

### V10 – Cosmetics für Abzeichen

| Tabelle | Inhalt | Wichtige Regeln |
|---|---|---|
| `cosmetics` | neue Spalte `unlock_badge` (Schlüssel aus `BadgeKey`) und je Abzeichen ein Teil (Platzhalter, z. B. `accessory_ticket_stub` für „Erster Film“) | gesetzt genau dann, wenn `unlock_type = 'BADGE'`; eindeutig, also ein Teil je Abzeichen; frei, sobald die Person das Abzeichen in `badges` hat |

### V11 – Avatar in Ebenen

| Tabelle | Inhalt | Wichtige Regeln |
|---|---|---|
| `cosmetics` | Kategorien sind jetzt die 16 Ebenen von hinten nach vorne (`BACKGROUND`, `AURA`, `HAIR_BACK`, `BODY`, `FACE`, `NOSE`, `MOUTH`, `SHOES`, `OUTFIT`, `HAND_ITEM`, `HAIR_FRONT`, `FACE_ACCESSORY`, `HEADWEAR`, `PET`, `FRAME`, `STATUS`); neue Starter-Teile (eine Figur in fünf Hautfarben `body_1` bis `body_5`, zwei Nasen `nose_round` und `nose_oval`, die das Frontend im Hautton der Figur zeichnet, Pulli mit dunkelblauer, hellblauer, schwarzer oder grauer Jeans (`outfit_sweater_blue_jeans` usw.), zehn Augenpaare `eyes_*`, acht Münder `mouth_*`, hintere Haarformen, runde Brille) und Level-Belohnungen auf Feld 15, 20, 25 und 30 | Farben sind keine Kategorie, jede Farbvariante ist ein eigenes Teil; Kopfformen (`base_*`) und Hauttöne (`skin_*`) entfallen; Abzeichen-Teile wechseln auf ihre Ebene und heißen danach z. B. `hand_ticket_stub` oder `glasses_3d` |
| `avatars` | bestehende Avatare werden übertragen; neue Spalten `eye_height`, `eye_spacing`, `eye_size`, `nose_height`, `nose_size`, `mouth_height` und `mouth_size` (je 1–3, Standard 2) für Größe, Höhe und Abstand der Augen und Größe und Höhe von Nase und Mund | bekommen die Figur in der Hautfarbe, die dem alten Hautton am nächsten liegt, die Punktaugen `eyes_dot` und das Lächeln `mouth_smile`; die alte Frisur wird zu Frisur und hinterer Haarform |

### V12 – Verwaltung

| Tabelle | Inhalt | Wichtige Regeln |
|---|---|---|
| `milestones` | Meilensteine als Regel mit Zielwert (`type`, z. B. `MOVIES_WATCHED`, und `target`); mit `badge`, Gruppe (`badge_category`) und Namen (`name_de`, `name_en`) ein Abzeichen; `enabled` und `sort_order` aus der Verwaltung | `key` eindeutig, Großbuchstaben, Ziffern und Unterstrich (z. B. `MOVIES_250`); `target` 1–100000; ein Abzeichen braucht Gruppe und beide Namen. Seed: die zwölf bisherigen Abzeichen und `LEVEL_5`, `LEVEL_10`, … für die Level-Belohnungen |
| `cosmetics` | neue Spalten `milestone_id`, `name_de`, `name_en`, `enabled`, `sort_order`, `updated_at`; Art der Freischaltung ist jetzt `STARTER`, `MILESTONE` oder `CHALLENGE` | `milestone_id` gesetzt genau dann, wenn `unlock_type = 'MILESTONE'`; `unlock_value` und `unlock_badge` entfallen; `sort_order` gilt je Kategorie; Schlüssel klein mit Unterstrich nach der Ebene |
| `cosmetic_images` | Hochgeladenes Bild eines Cosmetics (`content_type`, `data`) | eines je Teil, wird mit dem Teil gelöscht; nur `image/webp` oder `image/png`, höchstens 2 MB |
| `badges` | enthält jetzt alle erreichten Meilensteine, auch die, die kein Abzeichen sind; `badge_key` ist der Schlüssel des Meilensteins | XP (`BADGE_EARNED`) gibt es nur für Abzeichen |

## ER-Diagramm

```mermaid
erDiagram
    users ||--o{ refresh_tokens : "hat"
    users ||--o{ entries : "führt"
    users ||--o{ xp_events : "sammelt"
    users ||--o| avatars : "hat"
    users ||--o{ badges : "verdient"
    milestones ||--o{ cosmetics : "schaltet frei"
    cosmetics ||--o| cosmetic_images : "hat"
    users ||--o{ group_members : "ist"
    groups ||--o{ group_members : "hat"
    groups ||--o{ group_movies : "hat"
    groups ||--o{ group_movie_proposals : "hat"
    users |o--o{ group_movies : "added_by"
    users |o--o{ group_movie_proposals : "proposed_by"
    refresh_tokens |o--o| refresh_tokens : "replaced_by_id"
    movies ||--o{ movie_genres : ""
    genres ||--o{ movie_genres : ""
    movies ||--o{ movie_keywords : ""
    keywords ||--o{ movie_keywords : ""

    users {
        bigint id PK
        text email UK
        text password_hash
        text username
        text country
        integer_array streaming_services
        integer failed_logins
        timestamptz locked_until
    }
    refresh_tokens {
        bigint id PK
        bigint user_id FK
        text token_hash UK
        timestamptz expires_at
        timestamptz revoked_at
        bigint replaced_by_id FK
    }
    movies {
        bigint id PK
        bigint tmdb_id UK
        text title
        date release_date
        jsonb payload
        timestamptz fetched_at
    }
    entries {
        bigint id PK
        bigint user_id FK
        bigint tmdb_id
        text status
        numeric rating
        date watched_on
        integer rewatch_count
        timestamptz created_at
        bigint version
    }
    xp_events {
        bigint id PK
        bigint user_id FK
        text source
        text source_ref
        integer points
        timestamptz created_at
    }
    badges {
        bigint id PK
        bigint user_id FK
        text badge_key
        timestamptz earned_at
        timestamptz created_at
    }
    avatars {
        bigint id PK
        bigint user_id FK
        jsonb parts
        timestamptz updated_at
        timestamptz created_at
    }
    cosmetics {
        bigint id PK
        text key UK
        text category
        text rarity
        text unlock_type
        bigint milestone_id FK
        text name_de
        text name_en
        boolean enabled
        integer sort_order
        timestamptz updated_at
        timestamptz created_at
    }
    milestones {
        bigint id PK
        text key UK
        text type
        integer target
        boolean badge
        text badge_category
        text name_de
        text name_en
        boolean enabled
        integer sort_order
        timestamptz updated_at
        timestamptz created_at
    }
    cosmetic_images {
        bigint id PK
        bigint cosmetic_id FK
        text content_type
        bytea data
        timestamptz updated_at
        timestamptz created_at
    }
    groups {
        bigint id PK
        text name
        text invite_code UK
        text scoring_mode
    }
    group_members {
        bigint id PK
        bigint group_id FK
        bigint user_id FK
        text role
        timestamptz joined_at
    }
    group_movies {
        bigint id PK
        bigint group_id FK
        bigint tmdb_id
        bigint added_by FK
    }
```

## Klassen im Code

| Tabelle | Entity | Repository |
|---|---|---|
| `users` | `de.htw.kbe.user.entity.User` | `UserRepository` |
| `refresh_tokens` | `de.htw.kbe.auth.entity.RefreshToken` | `RefreshTokenRepository` |
| `movies` | `de.htw.kbe.catalog.entity.Movie` | `MovieRepository` |
| `genres` | `de.htw.kbe.catalog.entity.Genre` | `GenreRepository` |
| `keywords` | `de.htw.kbe.catalog.entity.Keyword` | `KeywordRepository` |
| `groups` | `de.htw.kbe.group.entity.Group` | `GroupRepository` |
| `group_members` | `de.htw.kbe.group.entity.GroupMember` | `GroupMemberRepository` |
| `group_movies` | `de.htw.kbe.group.entity.GroupMovie` | `GroupMovieRepository` |
| `entries` | `de.htw.kbe.entry.entity.Entry` | `EntryRepository` |
| `xp_events` | `de.htw.kbe.gamification.entity.XpEvent` | `XpEventRepository` |
| `badges` | `de.htw.kbe.gamification.entity.Badge` | `BadgeRepository` |
| `milestones` | `de.htw.kbe.gamification.entity.Milestone` | `MilestoneRepository` |
| `cosmetics` | `de.htw.kbe.gamification.entity.Cosmetic` | `CosmeticRepository` |
| `cosmetic_images` | `de.htw.kbe.gamification.entity.CosmeticImage` | `CosmeticImageRepository` |

`group_movie_proposals` bekommt seine Entity mit dem Meilenstein, der sie benutzt. Entities verlassen nie ihr Modul: Services geben nur DTOs zurück, das prüft `ArchitectureTest`.

## Konto löschen

`DELETE /api/me` prüft das Passwort und feuert dann `UserDeletionRequestedEvent`. Das Gruppenmodul tritt daraufhin aus allen Gruppen aus (mit Übergabe der Admin-Rolle). Anschließend wird die Zeile in `users` gelöscht; `refresh_tokens`, `entries`, `xp_events`, `badges` und `group_members` verschwinden per `on delete cascade`. Ein Test (`UserResourceTest.delete_withPassword_removesAllPersonalData`) prüft das direkt in der Datenbank.
