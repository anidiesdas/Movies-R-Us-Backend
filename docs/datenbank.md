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
| `avatars` | Auswahl der Teile je Kategorie als JSON (`parts`), Hautfarbe (`skin_tone`), Haarfarbe (`hair_color`) und Augenfarbe (`eye_color`) | eindeutig je `user_id`; nur freigeschaltete Teile; wird mit dem Konto gelöscht |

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

### V13 – Hintergründe und Frisuren

| Tabelle | Inhalt | Wichtige Regeln |
|---|---|---|
| `cosmetics` | fünf Starter-Hintergründe `background_studio_cream`, `_sage`, `_blue`, `_rose` und `_sand` (derselbe Studio-Hintergrund in fünf Farben) und 20 Starter-Frisuren: vier Schnitte `hair_shaggy_*`, `hair_quiff_*`, `hair_swept_*` und `hair_wavy_*` in `_blond`, `_brown`, `_black`, `_red` und `_grey` | stehen in ihrer Ebene vor den bisherigen Teilen; die Platzhalter-Frisuren `hair_short`, `hair_side_swept`, `hair_curly` und `hair_buzz` werden ausgeschaltet (`enabled = false`) |

### V14 – Haare hinten

| Tabelle | Inhalt | Wichtige Regeln |
|---|---|---|
| `cosmetics` | neue Spalte `blocks_hair_back` (`boolean`, Standard `false`); fünf Starter-Frisuren `hair_parted_*` (Mittelscheitel mit langen Strähnen vorne) und fünf Starter-Teile `hair_back_long_*` (lange Haare hinten), jeweils in `_blond`, `_brown`, `_black`, `_red` und `_grey` | `blocks_hair_back` ist bei den kurzen Schnitten `hair_shaggy_*`, `hair_quiff_*`, `hair_swept_*` und `hair_wavy_*` gesetzt: Zu ihnen darf ein Avatar keine Haare hinten tragen; die Platzhalter `hair_back_long`, `hair_back_ponytail` und `hair_back_bun` werden ausgeschaltet |
| `avatars` | Avatare mit kurzer Frisur verlieren ihre Haare hinten (`parts - 'HAIR_BACK'`) | |

### V15 – Avatar im 2D-Stil mit Farben

| Tabelle | Inhalt | Wichtige Regeln |
|---|---|---|
| `avatars` | neue Spalten `skin_tone` (`SKIN_1` bis `SKIN_6`, Standard `SKIN_3`) und `hair_color` (`BLACK`, `DARK_BROWN`, `CHESTNUT`, `BLOND`, `GINGER`, `PINK`, `TEAL`, `SILVER`, Standard `DARK_BROWN`) und `eye_color` (`BLACK`, `GREY`, `LIGHT_BLUE`, `DARK_BLUE`, `LIGHT_GREEN`, `DARK_GREEN`, `LIGHT_BROWN`, `DARK_BROWN`, `RED`, Standard `DARK_BROWN`) | per `check` auf diese Werte begrenzt; bestehende Avatare übernehmen die Farbe aus ihrer bisherigen Figur und Frisur und bekommen die Teile ohne Farbe |
| `cosmetics` | eine Figur `body_base`, fünfzehn Frisuren ohne Farbe in der Reihenfolge des Design-Teams (`hair_shaggy`, `hair_bob`, `hair_afro`, `hair_medium`, `hair_locs`, `hair_pigtails`, `hair_wavy`, `hair_quiff`, `hair_bun`, `hair_layered`, `hair_shoulder`, `hair_straight`, `hair_curls_short`, `hair_curls_medium`, `hair_curls_long`; Strubbelig, Tolle, Dutt und Kurze Locken sperren die Haare hinten); `hair_back_long` wird wieder eingeschaltet | die Teile je Farbe (`body_1` bis `body_5`, `hair_*_blond` usw., `hair_back_long_*`) werden gelöscht, ihre Bilder mit; Avatare mit Seitenscheitel bekommen Strubbelig, mit Mittelscheitel Mittellang; die Studio-Hintergründe werden ausgeschaltet, Avatare damit bekommen den Kinosaal |
| `cosmetics` (Augen) | zehn Augenpaare in der Reihenfolge des Design-Bogens: neu `eyes_annoyed`, `eyes_lashes`, `eyes_bored`; `sort_order` 10 bis 100 | `eyes_dot`, `eyes_hearts` und `eyes_worried` werden gelöscht; Avatare damit bekommen `eyes_wide` bzw. `eyes_sparkle` (Verliebt) |
| `cosmetics` (Nasen) | fünf Nasen `nose_hook`, `nose_dot`, `nose_arch`, `nose_u`, `nose_curve`, `sort_order` 10 bis 50 | `nose_round` und `nose_oval` werden gelöscht; Avatare damit bekommen `nose_dot` bzw. `nose_u` |
| `cosmetics` (Münder) | vier neue Münder `mouth_wide`, `mouth_wavy`, `mouth_dimple`, `mouth_grimace`; alle zehn in der Reihenfolge des Teams, `sort_order` 10 bis 100 | `mouth_tongue` und `mouth_cat` werden gelöscht; Avatare damit bekommen `mouth_laugh` bzw. `mouth_smile` |
| `cosmetics` (Augenbrauen) | neue Ebene `EYEBROWS` im `check` von `category`; zehn Brauen `brows_block` bis `brows_bushy`, `sort_order` 10 bis 100 | – |
| `avatars.hair_color` | `LIGHT_BROWN` kommt als neunte Haarfarbe in den `check` | – |
| `avatars` (Augenbrauen) | neue Spalten `brow_height`, `brow_spacing`, `brow_size` (je 1–3, Standard 2) | Höhe und Abstand kommen zu denen der Augen dazu |
| `cosmetics` (Feinjustierung) | neue Spalten `placement_height` (−60 bis 60, positiv höher), `placement_size` (40 bis 200 %) und `placement_spacing` (−60 bis 60) für Stufe 2 der Regler; `eyes_happy` Höhe 8, alle Nasen Größe 80 | bei Augen, Augenbrauen, Nase, Mund, den Haaren (Frisur, Haare hinten) und Kopfbedeckungen (dort nur Höhe und Größe), Abstand nur bei Augen und Augenbrauen |
| `cosmetics` (Kopfbedeckungen) | vier Kopfbedeckungen des Design-Teams als Level-Belohnungen mit neuen Meilensteinen: `headwear_cap` (Level 35, COMMON, Höhe 25), `headwear_headphones` (Level 40, RARE), `headwear_bucket_hat` (Level 45, COMMON), `headwear_crown` (Level 100, LEGENDARY); `headwear_beanie` (Level 20) bleibt, Reihenfolge Basecap, Mütze, Fischerhut, Kopfhörer, Krone | die App färbt sie nicht |
| `cosmetics` (Outfits) | zwölf Outfits des Design-Teams, ein Teil je Farbe, alle `STARTER`: `outfit_tshirt_{blue,light_blue,grey,black}_jeans`, `outfit_dress_{red,black,blue,pink}`, `outfit_suit_{navy,white,black}`, `outfit_bee`; `outfit_sweater_*_jeans` mit neuen Namen und Reihenfolge Blau, Hellblau, Grau, Schwarz | `outfit_hoodie`, `outfit_tshirt`, `outfit_cardigan`, `outfit_usher` werden ausgeschaltet, Avatare damit bekommen `outfit_tshirt_blue_jeans` bzw. `outfit_sweater_blue_jeans`; Outfits für Abzeichen stehen dahinter |
| `cosmetics` (Schuhe) | dreizehn Schuhe des Design-Teams, ein Teil je Farbe, alle `STARTER`: `shoes_runner_{blue,green,black}`, `shoes_high_top_{red,navy,green}`, `shoes_boot_{wheat,black}`, `shoes_slip_on_{checker_black,checker_pink,black,white}` und `shoes_fluffy`; die fünf Platzhalter ohne Bild sind ausgeschaltet, Avatare damit bekommen das nächstliegende Modell. Die Ebene `SHOES` liegt jetzt über `OUTFIT`. |
