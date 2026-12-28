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
| `users` | Konto, eindeutiger Nutzername (`username`, klein, nur `a–z`, `0–9`, `.`, `_`), Vor- und Nachname (`first_name`, `last_name`), Geburtsdatum (`birth_date`), Land, eigene Streamingdienste (`integer[]` mit TMDB-Provider-IDs), Fehlversuche, Sperre | `email` eindeutig und klein geschrieben; `password_hash` nur BCrypt (Kosten 12); `username` eindeutig, 3–30 Zeichen, kein Punkt am Rand und keine zwei Punkte hintereinander (`check`); `country` zwei Großbuchstaben; Vor- und Nachname 1–50 Zeichen, Geburtsdatum ab 1900 (`check`, `V36`); bei Konten von vor `V36` sind sie leer |
| `refresh_tokens` | Refresh-Tokens je Gerät | nur SHA-256-Hash gespeichert; `replaced_by_id` zeigt auf den Nachfolger nach einer Erneuerung |

### V2 – Katalog und Einträge

| Tabelle | Inhalt | Wichtige Regeln |
|---|---|---|
| `movies` | Zwischenspeicher der Filmdetails von TMDB, 7 Tage gültig | `tmdb_id` eindeutig; `payload` ist die Roh-Antwort, damit bei einem Ausfall von TMDB der letzte Stand gezeigt werden kann |
| `genres`, `keywords` | Genres und Stichwörter von TMDB | `tmdb_id` eindeutig; Grundlage für Geschmacksprofil und Statistiken |
| `movie_genres`, `movie_keywords` | Zuordnung Film ↔ Genre bzw. Stichwort | Paar eindeutig |
| `entries` | Filmliste einer Person (gesehen oder Watchlist; abgebrochene Filme werden seit `V34` nicht getrackt) | eindeutig je `user_id` + `tmdb_id`; Bewertung 0–10 Punkte in 0,5er-Schritten und nur bei `WATCHED`; höchstens 10 Tags; `version` für Optimistic Locking; `watched_on` (`date`, seit `V6` wieder ohne Uhrzeit), `created_at` ist der Zeitpunkt des Speicherns. Endpunkte unter `/api/me/entries` |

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
| `avatars` | Auswahl der Teile je Kategorie als JSON (`parts`), Hautfarbe (`skin_tone`), Haarfarbe (`hair_color`) und Augenfarbe (`eye_color`) | seit `V37` mehrere je `user_id`, höchstens einer `active` (Profilbild); nur freigeschaltete Teile; wird mit dem Konto gelöscht |

### V9 – Abzeichen

| Tabelle | Inhalt | Wichtige Regeln |
|---|---|---|
| `badges` | Verdiente Abzeichen mit Schlüssel (`badge_key`, z. B. `MOVIES_10`) und Zeitpunkt (`earned_at`) | eindeutig je `user_id` + `badge_key`; die Regeln stehen im Code (`BadgeKey`, `BadgeRules`); bleibt, wenn Einträge gelöscht werden; XP dafür stehen in `xp_events` (seit `V30`, Quelle `MILESTONE_REACHED`); wird mit dem Konto gelöscht |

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
| `badges` | enthält jetzt alle erreichten Meilensteine, auch die, die kein Abzeichen sind; `badge_key` ist der Schlüssel des Meilensteins | keine XP |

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
| `cosmetics` | eine Figur `body_base`, fünf Frisuren `hair_shaggy`, `hair_quiff`, `hair_swept`, `hair_wavy` und `hair_parted` ohne Farbe; `hair_back_long` wird wieder eingeschaltet | die Teile je Farbe (`body_1` bis `body_5`, `hair_*_blond` usw., `hair_back_long_*`) werden gelöscht, ihre Bilder mit; die Studio-Hintergründe werden ausgeschaltet, Avatare damit bekommen den Kinosaal |
| `cosmetics` (Augen) | zehn Augenpaare in der Reihenfolge des Design-Bogens: neu `eyes_annoyed`, `eyes_lashes`, `eyes_bored`; `sort_order` 10 bis 100 | `eyes_dot`, `eyes_hearts` und `eyes_worried` werden gelöscht; Avatare damit bekommen `eyes_wide` bzw. `eyes_sparkle` (Verliebt) |
| `cosmetics` (Nasen) | fünf Nasen `nose_hook`, `nose_dot`, `nose_arch`, `nose_u`, `nose_curve`, `sort_order` 10 bis 50 | `nose_round` und `nose_oval` werden gelöscht; Avatare damit bekommen `nose_dot` bzw. `nose_u` |

### V16 – Meilensteine aus dem Google Sheet

| Tabelle | Inhalt | Wichtige Regeln |
|---|---|---|
| `milestones` | neue Spalten `hidden` (erst nach dem Erreichen sichtbar), `description_de` und `description_en` (Voraussetzung) und `from_sheet` (kommt aus dem Google Sheet); neuer Typ `SPECIAL` für eigene Regeln, die der Code über den Schlüssel findet | Meilensteine aus dem Sheet sind immer Abzeichen mit Voraussetzung in beiden Sprachen; die Zeilen schreibt nicht die Migration, sondern `MilestoneSheetService` beim Start. Fehlt eine Zeile im Sheet oder ist Hidden dort leer, wird der Meilenstein ausgeschaltet, nicht gelöscht |
| `milestone_sheet_imports` | Übertragungen des Sheets mit Prüfsumme der Dateien (`checksum`) | übertragen wird nur, wenn sich die Prüfsumme geändert hat |
| `groups` | neue Spalte `founded_by` (wer die Gruppe gegründet hat) | bei bestehenden Gruppen das am längsten dabei gewesene Mitglied; wird `null`, wenn das Konto gelöscht wird |

### V17 – Bewertung in Punkten

| Tabelle | Inhalt | Wichtige Regeln |
|---|---|---|
| `entries` | `rating` ist jetzt `numeric(3, 1)`: 0 bis 10 Punkte in halben Schritten | vorhandene Sterne werden verdoppelt; `null` heißt ohne Bewertung, 0 ist eine Bewertung |
| `milestones`, `badges`, `xp_events` | `FIVE_STARS_10` heißt `TEN_POINTS_10`, `HALF_STAR` heißt `ZERO_POINTS` | erreichte Abzeichen und ihre XP bleiben |

### V18 – Cosmetics ohne Meilensteine

| Tabelle | Inhalt | Wichtige Regeln |
|---|---|---|
| `cosmetics` | `milestone_id` ist bei allen Teilen `null`, bis das Team sie in der Verwaltung verbindet | `milestone_id` darf nur bei `unlock_type = 'MILESTONE'` gesetzt sein, muss es dort aber nicht; ohne Meilenstein ist das Teil gesperrt |

### V19 – Icons der Meilensteine

| Tabelle | Inhalt | Wichtige Regeln |
|---|---|---|
| `milestone_images` | Hochgeladenes Icon eines Meilensteins (`content_type`, `data`) | eines je Meilenstein, wird mit ihm gelöscht; nur `image/webp` oder `image/png`, höchstens 2 MB. Ohne Zeile zeigt das Frontend sein mitgeliefertes Icon |

### V20 – Abzeichen anpinnen

| Tabelle | Inhalt | Wichtige Regeln |
|---|---|---|
| `badges` | neue Spalte `pin_position`: Platz im Profil, wenn das Abzeichen angepinnt ist | 1 bis 3, eindeutig je `user_id` + `pin_position`; `null` heißt nicht angepinnt, dann zählt `earned_at` |

### V21 – Abzeichen ohne XP

| Tabelle | Inhalt | Wichtige Regeln |
|---|---|---|
| `xp_events` | alle Gutschriften für Abzeichen (`BADGE_EARNED`) sind gelöscht | das Level folgt aus den übrigen Punkten und kann dadurch sinken; erreichte Abzeichen in `badges` bleiben |

### V22 – Münder und Augenbrauen

| Tabelle | Inhalt | Wichtige Regeln |
|---|---|---|
| `avatars.hair_color` | `LIGHT_BROWN` kommt als neunte Haarfarbe in den `check` | – |
| `cosmetics` (Münder) | vier neue Münder `mouth_wide`, `mouth_wavy`, `mouth_dimple`, `mouth_grimace`; alle zehn in der Reihenfolge des Teams, `sort_order` 10 bis 100 | `mouth_tongue` und `mouth_cat` werden gelöscht; Avatare damit bekommen `mouth_laugh` bzw. `mouth_smile` |
| `cosmetics` (Augenbrauen) | neue Ebene `EYEBROWS` im `check` von `category`; zehn Brauen `brows_block` bis `brows_bushy`, `sort_order` 10 bis 100 | freiwillig; die App färbt sie mit der Haarfarbe |
| `avatars` (Augenbrauen) | neue Spalten `brow_height`, `brow_spacing`, `brow_size` (je 1–3, Standard 2) | unabhängig von Höhe und Abstand der Augen; gerechnet wird im Frontend |
| `cosmetics` (Feinjustierung) | neue Spalten `placement_height` (−60 bis 60, positiv höher), `placement_size` (40 bis 200 %) und `placement_spacing` (−60 bis 60) für Stufe 2 der Regler; `eyes_happy` Höhe 8, alle Nasen Größe 80 | zählt bei Augen, Augenbrauen, Nase, Mund, Haaren, Kopfbedeckungen (ab V24) und Brillen (ab V28); Abstand nur bei Augen und Augenbrauen |

### V23 – Frisuren des Teams

| Tabelle | Inhalt | Wichtige Regeln |
|---|---|---|
| `cosmetics` (Frisuren) | zwölf neue Frisuren ohne Farbe; mit `hair_shaggy`, `hair_wavy` (jetzt „Lange Wellen“) und `hair_quiff` sind es fünfzehn in der Reihenfolge des Design-Teams | Strubbelig, Tolle, Dutt und Kurze Locken sperren die Haare hinten; `hair_swept` und `hair_parted` werden gelöscht, Avatare damit bekommen `hair_shaggy` bzw. `hair_medium` |

### V24 – Kopfbedeckungen des Teams

| Tabelle | Inhalt | Wichtige Regeln |
|---|---|---|
| `cosmetics` (Kopfbedeckungen) | `headwear_cap` (COMMON, Höhe 25), `headwear_bucket_hat` (COMMON), `headwear_headphones` (RARE), `headwear_crown` (LEGENDARY); Reihenfolge Basecap, Mütze, Fischerhut, Kopfhörer, Krone | `unlock_type = 'MILESTONE'` ohne Meilenstein, also gesperrt, bis das Team sie verbindet (wie V18); die App färbt sie nicht |

### V25 – Outfits und Schuhe des Teams

| Tabelle | Inhalt | Wichtige Regeln |
|---|---|---|
| `cosmetics` (Outfits) | zwölf Outfits, ein Teil je Farbe, alle `STARTER`: `outfit_tshirt_{blue,light_blue,grey,black}_jeans`, `outfit_dress_{red,black,blue,pink}`, `outfit_suit_{navy,white,black}`, `outfit_bee`; `outfit_sweater_*_jeans` mit neuen Namen und Reihenfolge Blau, Hellblau, Grau, Schwarz | `outfit_hoodie`, `outfit_tshirt`, `outfit_cardigan`, `outfit_usher` werden ausgeschaltet, Avatare damit bekommen `outfit_tshirt_blue_jeans` bzw. `outfit_sweater_blue_jeans`; gesperrte Outfits stehen dahinter |
| `cosmetics` (Schuhe) | dreizehn Schuhe, ein Teil je Farbe, alle `STARTER`: `shoes_runner_*`, `shoes_high_top_*`, `shoes_boot_*`, `shoes_slip_on_*` und `shoes_fluffy` | die fünf Platzhalter ohne Bild werden ausgeschaltet, Avatare damit bekommen das nächstliegende Modell; die Ebene `SHOES` liegt jetzt über `OUTFIT` |

### V26 – Gespeicherte Outfits

| Tabelle | Inhalt | Wichtige Regeln |
|---|---|---|
| `avatar_looks` | Outfits je Person: `name` (1–30 Zeichen), `parts` (JSON: Haare, Kleidung, Schuhe, Zubehör), `hair_color` (die neun Haarfarben, per `check`) | höchstens 20 je Person (`moviesrus.avatar.max-looks`, geprüft im Service unter einer Sperre je Person); `on delete cascade` mit dem Konto |

### V27 – Glatze, ohne Haare hinten

| Tabelle | Inhalt | Wichtige Regeln |
|---|---|---|
| `cosmetics` | alle Teile der Ebene `HAIR_BACK` sind ausgeschaltet; Nasen in Stufe 2 um 15 Prozentpunkte kleiner (mindestens 40 %) | Haare hinten verschwinden aus `avatars` und `avatar_looks`; die Frisur ist freiwillig, ohne sie trägt der Avatar eine Glatze |

### V28 – Frisurmerkmale, Brillen, Hand-Items, Hintergründe und Schuhe

| Tabelle | Inhalt | Wichtige Regeln |
|---|---|---|
| `cosmetics` (Frisurmerkmale) | neue Spalten `hair_length` (`SHORT`, `MEDIUM`, `LONG`), `hair_texture` (`STRAIGHT`, `WAVY`, `CURLY`) und `hair_shape` (`OPEN`, `UPDO`), alle `text` mit `check`; Merkmale für alle Frisuren, auch den gesperrten Popcorn-Dutt (`MEDIUM`, `STRAIGHT`, `UPDO`) | nur bei `HAIR_FRONT`; dort Länge und Form Pflicht, Struktur darf fehlen (Dreadlocks) |
| `cosmetics` (Frisuren) | fünf kurze Frisuren `hair_crew_cut`, `hair_curls_tight`, `hair_swept_up`, `hair_pompadour`, `hair_messy`; alle Frisuren nach Länge sortiert | die kurzen sperren die Haare hinten |
| `avatars` (Brille) | neue Spalten `glasses_height`, `glasses_size` (je 1–3, Standard 2) | wie Nase und Mund |
| `cosmetics` (Zubehör) | acht Brillen (`glasses_wayfarer` bis `glasses_visor`), fünf Hand-Items (`hand_phone`, `hand_boombox`, `hand_bubble_tea`, `hand_skateboard`, `hand_spray_can`), sechs Hintergründe (`background_grid_studio` bis `background_town_square_storm`), alle `STARTER` | die Hände der Hand-Items färbt die App mit der Hautfarbe |
| `cosmetics` (Schuhe) | neu `shoes_trainer_white`, `shoes_canvas_black`; die Lederschuhe sind wieder eingeschaltet | die Laufschuhe werden ausgeschaltet, Avatare und Outfits damit bekommen `shoes_trainer_white` |

### V29 – High-Tops entfernt

| Tabelle | Inhalt | Wichtige Regeln |
|---|---|---|
| `cosmetics` (Schuhe) | `shoes_high_top_red`, `shoes_high_top_navy` und `shoes_high_top_green` werden gelöscht | hochgeladene Bilder in `cosmetic_images` fallen per `on delete cascade` mit weg |
| `avatars`, `avatar_looks` | wer High-Tops trägt, bekommt `shoes_trainer_white` | |

### V30 – XP für Meilensteine

| Tabelle | Inhalt | Wichtige Regeln |
|---|---|---|
| `xp_events` | Gutschriften `MILESTONE_REACHED` für alle schon erreichten Meilensteine: 25 Punkte, versteckte 50; `source_ref` ist der Schlüssel, `created_at` der Zeitpunkt des Erreichens | nicht für `LEVEL_REACHED` und Meilensteine ohne Abzeichen; je Person und Meilenstein einmal |

### V31 – Kategorien der Abzeichen

| Tabelle | Inhalt | Wichtige Regeln |
|---|---|---|
| `badge_categories` | Kategorien, nach denen das Frontend Abzeichen sammelt: `key`, `name_de`, `name_en`, `sheet_name` (Name im Google Sheet), `sort_order`; Startbestand sind acht | `key` eindeutig und nie `HIDDEN`; `name_de` eindeutig ohne Groß- und Kleinschreibung; `sheet_name` bleibt beim Umbenennen |
| `milestones` | `badge_category` verweist auf `badge_categories.key` | eine Kategorie mit Meilensteinen lässt sich nicht löschen |

### V32 – Kaffee statt Boombox und Bubble Tea

| Tabelle | Inhalt | Wichtige Regeln |
|---|---|---|
| `cosmetics` (Hand-Items) | `hand_boombox` und `hand_bubble_tea` werden gelöscht, `hand_coffee` kommt ins Starter-Set | hochgeladene Bilder in `cosmetic_images` fallen per `on delete cascade` mit weg |
| `avatars`, `avatar_looks` | wer Boombox oder Bubble Tea trägt, verliert das Hand-Item (`parts - 'HAND_ITEM'`) | das Hand-Item ist freiwillig |

### V33 – Elf neue Hintergründe

| Tabelle | Inhalt | Wichtige Regeln |
|---|---|---|
| `cosmetics` (Hintergründe) | `background_jungle_gate`, `background_city_rooftop`, `background_city_corner`, `background_classroom`, `background_park`, `background_beach`, `background_space_station`, `background_enchanted_forest`, `background_candy_land`, `background_neon_alley` und `background_underwater` im Starter-Set, `sort_order` 160 bis 260 | die ersten beiden sind Hommagen ohne geschützte Logos; Namen nennen keine Filmreihe |

### V34 – Status „abgebrochen“ entfernt

| Tabelle | Inhalt | Wichtige Regeln |
|---|---|---|
| `entries` | abgebrochene Einträge (`DROPPED`) kommen auf die Watchlist, ohne Gesehen-Datum, `version` zählt hoch | `entries_status_check` erlaubt nur noch `WATCHED` und `WATCHLIST` |

### V35 – Haustiere, Farbvarianten und aufgeräumte Ebenen

| Tabelle | Inhalt | Wichtige Regeln |
|---|---|---|
| `cosmetics` (gelöscht) | alle Teile der Ebenen `AURA`, `FRAME` und `STATUS`, die Hintergründe Kinosaal, Nachthimmel, Pastell-Bühne, Autokino, Retro-Kino und Sternennacht, der Mund `mouth_dimple` | hochgeladene Bilder in `cosmetic_images` fallen per `on delete cascade` mit weg |
| `cosmetics` (ausgeschaltet) | alle Gegenstände der Ebene `HAND_ITEM` | die Verwaltung kann sie wieder einschalten |
| `cosmetics` (neu) | 20 Farben der fünf Kopfbedeckungen, 5 weitere Farben des Studios mit Raster, 5 Haustiere, `outfit_tshirt_logo_blue_jeans`, `shoes_trainer_black` | alle `STARTER`; die bisherigen Kopfbedeckungen werden `STARTER` ohne Meilenstein und heißen nach ihrer ersten Farbe |
| `cosmetics` (Feinjustierung) | Basecaps `placement_height` 25, Kronen −15, Fischerhüte 0; `nose_hook` `placement_size` 81, `nose_u` `placement_height` −4 | |
| `avatars` | Aura, Rahmen, Status und Hand-Item entfernt; entfallene Hintergründe werden `background_grid_studio`, `mouth_dimple` wird `mouth_smile` | `updated_at` wird gesetzt |
| `avatar_looks` | Aura, Rahmen, Status und Hand-Item entfernt | |

### V36 – Vorname, Nachname und Geburtsdatum

| Tabelle | Inhalt | Wichtige Regeln |
|---|---|---|
| `users` | neue Spalten `first_name`, `last_name` (je bis 50 Zeichen) und `birth_date` | bei neuen Konten Pflicht, bestehende Konten dürfen `null` haben, bis sie sie im Profil eintragen; `check`: Namen nach dem Trimmen 1 bis 50 Zeichen, Geburtsdatum ab 1900-01-01 |

### V37 – Mehrere Avatare

| Tabelle | Inhalt | Wichtige Regeln |
|---|---|---|
| `avatars` | `avatars_user_unique` entfällt, neue Spalte `active` (bestehende Avatare `true`, neue standardmäßig `false`); Index `avatars_user_idx` auf `user_id` | höchstens ein aktiver je Person (eindeutiger Teilindex `avatars_one_active_per_user`); höchstens 20 je Person (`moviesrus.avatar.max-avatars`, geprüft im Service unter einer Sperre je Person) |
| `avatar_looks` (gelöscht) | gespeicherte Outfits entfallen; wer eine Zusammenstellung behalten will, speichert einen weiteren Avatar | |

### V38 – Geschmacksprofil

| Tabelle | Inhalt | Wichtige Regeln |
|---|---|---|
| `taste_profiles` | letzter berechneter Stand des Geschmacksprofils je Person: `weights` (`jsonb`, Art → Schlüssel → Name und Gewicht, z. B. `{"GENRE": {"878": {"name": "Science Fiction", "weight": 1.0}}}`), `updated_at` | `user_id` eindeutig, `on delete cascade`; wird bei jedem Abruf von `GET /api/me/taste-profile` ganz ersetzt, die erste Zeile legt `insert … on conflict (user_id) do nothing` an. Arten: `GENRE`, `DECADE`, `KEYWORD`, `DIRECTOR`, `ACTOR`; Schlüssel ist die TMDB-ID, bei Jahrzehnten das erste Jahr |
