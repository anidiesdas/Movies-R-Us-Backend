# CLAUDE.md – Movies "R" Us Backend

Anweisungen für Claude und alle, die an diesem Repository arbeiten. Diese Datei hält fest, **was** entschieden ist, **in welcher Reihenfolge** gebaut wird und **welche Standardwerte** gelten. Was die Funktionen tun, steht in der `README.md`.

## Projekt in einem Satz

Movies "R" Us ist ein sozialer Film-Tracker mit Gruppen (Studienprojekt „Komponentenbasierte Entwicklung“, HTW Berlin, WS 2026/27, Gruppe 8). Dieses Repository ist das Quarkus-Backend; das Frontend liegt in `anidiesdas/movies-r-us-frontend`.

## Quellen und Vorrang

Bei Widersprüchen gilt die erste Quelle in dieser Liste:

1. **Diese `CLAUDE.md`**: Entscheidungen, Reihenfolge, Standardwerte
2. **`KONVENTIONEN.md`**: Benennung, Code-Stil, REST, Datenbank, Tests, Git. **Wird streng bewertet; jede Änderung muss sie einhalten.**
3. **`README.md`**: Funktionen, Module, Endpunkte, Konfiguration, Technik
4. **Die Projektidee** (Google Doc, bereits abgegeben): nur Hintergrund, wird **nicht** mehr geändert

Bekannte Abweichungen der Projektidee, die bewusst so aufgelöst sind:

| Projektidee | Gilt |
|---|---|
| Build mit Gradle | **Maven** mit Wrapper (`./mvnw`) |
| Teilweise andere oder fehlende Endpunkte | Die Tabelle „REST-API“ in der `README.md` |
| Kein Paketname | **`de.htw.kbe`** (wie `groupId` in der `pom.xml`) |

## Feste Entscheidungen

Nicht neu diskutieren, sondern so umsetzen:

- **Technik:** Java 21, Quarkus 3 (Version aus der `pom.xml`), Maven, PostgreSQL, Flyway, SmallRye JWT, Hibernate ORM mit Panache.
- **Pakete:** Jedes Modul ist ein Unterpaket von `de.htw.kbe`, z. B. `de.htw.kbe.catalog`, mit einem Unterpaket je Schicht: `resource`, `service`, `repository`, `entity`, `dto`, bei Bedarf `client`. Das Modul für Filme und TMDB heißt `catalog` (so wurde es im Code angelegt).
- **Beispielcode** des Quarkus-Generators ist entfernt. Jedes Modulpaket existiert bereits mit `package-info.java`, das seine Aufgabe beschreibt.
- **Schema:** nur über Flyway (`quarkus.hibernate-orm.schema-management.strategy=none`), nie über Hibernate oder `import.sql`.
- **Pfade:** eigene Daten unter `/api/me/...`, Gruppendaten unter `/api/groups/{id}/...`, Räume unter `/api/rooms/...`.
- **Module sprechen nur über Services oder CDI-Events miteinander**, nie über fremde Repositories oder Tabellen.
- **Pflicht und optional:** Alles ist Pflicht außer `ai` und `notification`. Diese beiden lassen sich per Konfiguration abschalten, und ohne sie muss alles andere funktionieren.
- **Geschmacksprofil ohne KI:** gewichtete Merkmale (siehe Standardwerte), keine Gemini-Aufrufe.
- **Gruppenvorschläge:** kein Durchschnitt in Prozent; ein Film zählt nur, wenn **jedes** Mitglied über der Schwelle liegt, sortiert nach dem niedrigsten Einzelwert.
- **Duell-Bewertung** ist ein Extra-Modus, kein Standard-Bewertungsweg. Die normale Bewertung sind Sterne im Tracker.
- **Streaming-Anbieter weltweit kommen allein von TMDB** (ein Aufruf liefert alle Länder). Kein zusätzlicher Dienst, kein VPN-Bezug; Begründung ist Reisen. JustWatch-Quellenangabe ist Pflicht.
- **Kalender:** nur Free/Busy lesen (Google `freeBusy`, Microsoft Graph `getSchedule`). Keine Termintitel speichern. OAuth-Tokens verschlüsselt speichern. Manuelle Verfügbarkeit muss ohne Kalender funktionieren.
- **Scan:** Die Texterkennung läuft im Browser. Das Backend bekommt nur Textzeilen, nie Fotos.
- **Großbild-Räume** liegen nur im Speicher (keine Tabelle). Live-Zustand per SSE, Eingaben per REST.
- **Posterfarben** sind reine Frontend-Sache; das Backend liefert nur die Poster-URL.
- **Gamification ohne Druck und ohne Geld:** Erfahrungspunkte, Level, Spielfeld und Cosmetics; keine Käufe, keine Ranglisten über Gruppen hinweg. Jede XP-Gutschrift ist idempotent (eine Quelle zählt nur einmal).
- **Avatar** wird nur als Auswahl von Teilen gespeichert (JSON), kein Foto-Upload. Gezeichnet wird im Frontend.
- **Konten:** Passwörter mit BCrypt, JWT plus Refresh-Token, Sperre nach Fehlversuchen, Konto löschen entfernt alle personenbezogenen Daten.
- **Bewusst nicht umgesetzt:** „Second Screen“ (App begleitet den Film während des Schauens) und ein Erkunden- bzw. Expeditionsmodus für die Geschmackslandkarte.
- **Sprache:** Code, Bezeichner und Commit-Typen auf Englisch; Dokumentation, Fehlermeldungen an Nutzer und Commit-Beschreibungen auf Deutsch.
- **Geheimnisse:** API-Schlüssel und Passwörter nie committen, nie in Logs ausgeben, nur über Umgebungsvariablen (`.env`, GitHub Secrets).

## Umsetzungsreihenfolge

Die Reihenfolge ist verbindlich: **erst Konventionen, dann Datenmodell und Schnittstellen, dann die Basics, dann die Features.** Jeder Meilenstein ist ein eigener Branch (`feature/m<nr>-<inhalt>`, benannt nach dem, was er umsetzt) und Pull Request. Für jeden Meilenstein gilt die Definition of Done aus `KONVENTIONEN.md`.

| # | Inhalt | Fertig, wenn |
|---|---|---|
| 0 | **Konventionen und Grundgerüst** *(erledigt)*: `KONVENTIONEN.md`, Checkstyle, EditorConfig, Pull-Request-Vorlage, Modulpakete, `common` (Fehlerformat, ExceptionMapper), `application.properties` mit Profilen, `.env.example`, `docker-compose.yml`, CI-Workflow | `./mvnw verify` grün, CI läuft |
| 1 | **Datenmodell und Schnittstellen:** alle Tabellen als Flyway-Skripte `V1`–`V7` (siehe Datenmodell), alle Entities, alle Resources mit DTOs laut README-Tabelle. Noch nicht umgesetzte Endpunkte antworten mit `501` und dem Fehlerformat. | Flyway läuft durch; Swagger UI zeigt **alle** Endpunkte mit Beschreibung und Beispiel-DTOs; das Frontend kann daraus Typen erzeugen |
| 2 | **Konto und Anmeldung:** Registrieren, Login, Refresh, Logout, Sperre nach Fehlversuchen, Profil, Passwort ändern, Konto löschen; Avatar speichern (Starter-Set), XP-Grundlage (`xp_events`, Level berechnen) | Passwort nur als BCrypt-Hash in der DB; ohne Token `401`; fremde Daten `403`/`404`; Konto löschen entfernt alles; Tests für jeden Fall |
| 3 | **Katalog und Filmliste (Basics):** TMDB-Client mit Cache, Suche, Details, Filmreihen, Trailer, Anbieter; Film als gesehen oder auf die Watchlist, ändern, löschen; XP für Einträge. Alle Grenzfälle aus der Liste unten abgedeckt. | Grenzfälle haben je einen Test; WireMock-Tests ohne echten Schlüssel; TMDB nicht erreichbar → verständlicher Fehler statt `500` |
| 4 | **Import und Export:** CSV aus Letterboxd, IMDb und Netflix mit Bestätigung unsicherer Treffer; Export als CSV | Beispieldateien aller drei Formate in `src/test/resources/entry/` werden korrekt importiert; Import doppelt ausführen erzeugt keine Duplikate |
| 5 | **Gruppen und Statistiken:** Gruppen, Beitritt per Code, Rollen, Gruppenfilme, Vorschläge, Wertungsmodus; eigene und Gruppenstatistiken | Rechte laut README; Statistik folgt dem Wertungsmodus |
| 6 | **Entdecken I:** Swipe-Karten (auch Filmreihen), Swipes, Geschmacksprofil, Vorschläge mit Stimmung, Duelle und Rangliste, Scan-Zuordnung | Profil ändert sich nachvollziehbar mit den Standardwerten |
| 7 | **Entdecken II:** Trailer-Feed mit Signalen, Gruppenvorschläge für alle, Gruppen-Match per SSE | Match kommt bei allen Teilnehmenden an |
| 8 | **Gamification:** Level und Spielfeld mit Welten, Timeline-Highlights, Cosmetics freischalten, Abzeichen, Challenges; Räume (Großbild-Modus) mit Poster-Quiz | Keine doppelten XP; gesperrte Cosmetics lassen sich nicht speichern; Quiz mit mehreren Teilnehmenden im Test |
| 9 | **Statistiken erweitert:** Geschmackslandkarte (Person und Gruppe), Geschmacks-Match, Rückblicke per Scheduler | Rückblick entsteht zum Stichtag; Highlights landen in der Timeline |
| 10 | **Filmabende und Termine:** Filmabende, Zusagen, `.ics`, Kalender-Abo, manuelle Verfügbarkeit, Google- und Microsoft-Anbindung, `free-slots` | Vorgeschlagene Abende passen zu den Verfügbarkeiten; keine Termindetails gespeichert |
| 11 | optional: `ai`, `notification` | Abschaltbar; ohne Schlüssel startet die Anwendung trotzdem |

### Grenzfälle für Meilenstein 3 (Katalog und Filmliste)

Jeder Fall braucht ein festgelegtes Verhalten und einen Test:

| Fall | Verhalten |
|---|---|
| Film ist schon in der eigenen Liste und wird nochmal hinzugefügt | `409` mit verständlicher Meldung; das Frontend bietet „Eintrag öffnen“ an |
| Film steht auf der Watchlist und wird als gesehen markiert | derselbe Eintrag wechselt den Status auf `WATCHED`, kein zweiter Eintrag; Watchlist-Eintrag verschwindet |
| Bewertung für einen Film auf der Watchlist | nicht erlaubt (`400`); bewerten geht nur bei `WATCHED` |
| Gesehen-Datum in der Zukunft | `400` |
| Gesehen ohne Datum | erlaubt; Statistiken nutzen dann das Eintragsdatum |
| Bewertung außerhalb 0,5–5 oder nicht in 0,5er-Schritten | `400` |
| Mehr als 10 Tags oder Tag länger als 30 Zeichen | `400`; Tags werden getrimmt, klein geschrieben und doppelte entfernt |
| Ein Film wurde mehrfach gesehen | ein Eintrag mit `rewatch_count`; das Eintragen zählt nur einmal, jedes erneute Sehen bringt 2 XP |
| Eintrag löschen | `204`; zugehörige XP werden wieder abgezogen, Abzeichen bleiben |
| Fremden Eintrag ändern oder löschen | `404` (nicht verraten, dass es ihn gibt) |
| Unbekannte TMDB-ID | `404` |
| TMDB nicht erreichbar oder Zeitüberschreitung | `503` mit Meldung; bereits gespeicherte Daten aus dem Cache werden weiter angezeigt |
| Leere oder sehr kurze Suche (unter 2 Zeichen) | leere Liste, kein Aufruf bei TMDB |
| Film ohne Poster, ohne Laufzeit oder ohne deutsche Übersetzung | Felder sind `null`; Titel fällt auf den Originaltitel zurück |
| Erwachsenen-Inhalte | werden nicht angezeigt (`include_adult=false`) |
| Zwei Geräte ändern denselben Eintrag gleichzeitig | Optimistic Locking (`@Version`); das zweite Speichern bekommt `409` |
| Filmreihe auf einmal als gesehen markieren | gibt es nicht; Filmreihen kommen nur im Onboarding als Swipe-Karte vor (Meilenstein 6) |

## Datenmodell (grob)

Tabellennamen im Plural, Schlüssel `id` als `bigint` oder `uuid`, Zeitstempel `created_at`. Die Feinheiten entscheidet der jeweilige Meilenstein.

| Tabelle | Wichtige Felder |
|---|---|
| `users` | `email` (eindeutig, klein geschrieben), `password_hash`, `username` (eindeutig, klein geschrieben), `country` (ISO, Standard `DE`), `streaming_services` (Liste von TMDB-Provider-IDs), `failed_logins`, `locked_until` |
| `refresh_tokens` | `user_id`, `token_hash`, `expires_at`, `revoked_at` |
| `entries` | `user_id`, `tmdb_id`, `status` (`WATCHED`, `WATCHLIST`, `DROPPED`), `rating` (0,5–5), `watched_on` (nur Datum), `rewatch_count`, `tags`, `version`; eindeutig je `user_id` + `tmdb_id` |
| `movie_cache` | `tmdb_id`, `payload` (JSON), `fetched_at` |
| `groups` | `name`, `invite_code` (eindeutig), `scoring_mode` (`ALL_MOVIES`, `GROUP_MOVIES`) |
| `group_members` | `group_id`, `user_id`, `role` (`ADMIN`, `MEMBER`), `joined_at` |
| `group_movies` | `group_id`, `tmdb_id`, `added_by` |
| `group_movie_proposals` | `group_id`, `tmdb_id`, `proposed_by`, `state` (`OPEN`, `ACCEPTED`, `REJECTED`) |
| `swipes` | `user_id`, `tmdb_id` oder `collection_id`, `direction` (`RIGHT`, `LEFT`, `UP`, `DOWN`), `context` (`ONBOARDING`, `DISCOVER`, `MATCH`) |
| `taste_profiles` | `user_id`, `weights` (JSON: Genres, Jahrzehnte, Stichwörter, Personen), `updated_at` |
| `duels` | `user_id`, `winner_tmdb_id`, `loser_tmdb_id` |
| `duel_ratings` | `user_id`, `tmdb_id`, `elo` |
| `trailer_signals` | `user_id`, `tmdb_id`, `watched_ratio`, `skipped`, `saved` |
| `match_sessions` | `group_id`, `state`, `deck` (JSON), `matched_tmdb_id` |
| `xp_events` | `user_id`, `source` (z. B. `ENTRY_WATCHED`), `source_ref` (z. B. Eintrag-ID), `points`; eindeutig je `user_id` + `source` + `source_ref` |
| `avatars` | `user_id` (eindeutig), `config` (JSON: Teil je Kategorie) |
| `cosmetics` | `key`, `category`, `rarity`, `unlock_type` (`STARTER`, `LEVEL`, `BADGE`, `CHALLENGE`), `unlock_value` |
| `user_cosmetics` | `user_id`, `cosmetic_key`, `unlocked_at` |
| `timeline_highlights` | `user_id`, `type`, `ref`, `level_at`, `happened_at` |
| `badges` | `user_id`, `badge_key`, `earned_at` |
| `challenges` | `group_id`, `template_key`, `params` (JSON), `starts_on`, `ends_on` |
| `quiz_results` | `group_id`, `user_id`, `points`, `played_at` |
| `recaps` | `user_id` oder `group_id`, `period` (`2026-11` oder `2026`), `payload` (JSON) |
| `events` | `group_id`, `starts_at`, `location`, `tmdb_id`, `created_by` |
| `event_rsvps` | `event_id`, `user_id`, `answer` (`YES`, `NO`, `MAYBE`) |
| `availabilities` | `user_id`, `date`, `from_time`, `to_time` (manuell eingetragen) |
| `calendar_connections` | `user_id`, `provider` (`GOOGLE`, `MICROSOFT`), `refresh_token_encrypted`, `connected_at` |
| `calendar_feed_tokens` | `user_id`, `token` (für den abonnierbaren `.ics`-Link) |

## Standardwerte

Für diese Detailfragen gibt es keine Vorgabe aus dem Team. **Nicht nachfragen, sondern diese Werte verwenden**; alle Zahlen stehen als Konfiguration in `application.properties` (`moviesrus.*`), damit sie später leicht änderbar sind.

### Konto und Anmeldung

- BCrypt mit Kostenfaktor 12 (`BcryptUtil` aus `quarkus-elytron-security-common`); Passwort mindestens 10 Zeichen, höchstens 128.
- JWT RS256, 60 Minuten gültig; Refresh-Token 14 Tage, zufällig (32 Byte), nur als SHA-256-Hash gespeichert, wird bei jeder Erneuerung ersetzt.
- Nach 5 Fehlversuchen 15 Minuten Sperre; Login-Fehler immer mit derselben Meldung „E-Mail oder Passwort falsch.“
- Statt eines Anzeigenamens hat jede Person einen eindeutigen Nutzernamen wie bei Instagram (in der App mit `@` davor): 3–30 Zeichen aus `a–z`, `0–9`, Punkt und Unterstrich, keine Umlaute, Akzente oder anderen Zeichen; kein Punkt am Anfang oder Ende, keine zwei Punkte hintereinander. Groß geschriebene Eingaben werden klein gespeichert.

### Erfahrungspunkte

| Aktion | XP | Grenze |
|---|---|---|
| Film als gesehen eintragen | 10 | einmal pro Film, kein Tageslimit |
| Film bewerten | 5 | einmal pro Film |
| Film erneut gesehen | 2 | je erneutem Sehen |
| Avatar erstellen (Onboarding) | 25 | einmalig, beim ersten Speichern |
| Onboarding abschließen | 50 | einmalig |
| Swipe | 1 | höchstens 50 pro Tag |
| Duell | 2 | höchstens 40 pro Tag |
| Film aus dem Trailer-Feed merken | 2 | höchstens 20 pro Tag |
| Import abschließen | 50 | einmalig je Quelle; importierte Filme selbst bringen **keine** XP |
| Filmabend (zugesagt und Termin vorbei) | 30 | je Filmabend |
| Challenge geschafft | 100 | je Challenge |
| Poster-Quiz Platz 1, 2, 3 | 50, 30, 20 | je Quiz |
| Abzeichen erhalten | 25 | je Abzeichen |

### Level und Spielfeld

- Gesamt-XP für Level `n`: `50 × n × (n − 1)` (Level 2 ab 100 XP, Level 5 ab 1000, Level 10 ab 4500). Höchstes Level 100.
- Jedes Level ist ein Feld; alle 10 Level eine neue Welt in dieser Reihenfolge: Kinosaal, Autokino, Filmstudio, Filmfestival, Walk of Fame, Sci-Fi-Station, Gruselschloss, Western-Stadt, Animationswelt, Oscar-Gala.
- Jedes fünfte Feld ist ein Belohnungsfeld mit einem Cosmetic; jede neue Welt bringt einen neuen Hintergrund.
- Timeline-Highlights: erster Film, 10., 50., 100., 250. und 500. Film, jedes Abzeichen, erster Filmabend, jeder Rückblick, Onboarding abgeschlossen, Level-Aufstieg in eine neue Welt.

### Avatar und Cosmetics

- Kategorien sind die 17 Ebenen von hinten nach vorne: `BACKGROUND`, `AURA`, `HAIR_BACK`, `BODY`, `FACE`, `EYEBROWS`, `NOSE`, `MOUTH`, `HAIR_FRONT`, `OUTFIT`, `SHOES`, `HAND_ITEM`, `FACE_ACCESSORY`, `HEADWEAR`, `PET`, `FRAME`, `STATUS`. Pflicht sind `BACKGROUND`, `BODY`, `FACE`, `MOUTH` und `OUTFIT`; ohne `HAIR_FRONT` hat der Avatar eine Glatze, `HAIR_BACK` ist ausgeschaltet. Haut, Haare und Augen färbt die App: Hautfarbe (6 Stufen), Haarfarbe (9 Farben, auch für die Augenbrauen) und Augenfarbe (9 Farben) stehen am Avatar, nicht als Teil; Figur und Frisuren gibt es nur einmal.
- Starter-Set: 1 Figur (`body_base`), 10 Augenpaare, 10 Augenbrauen, 5 Nasen, 10 Münder, 13 Paar Schuhe (Laufschuhe, High-Tops, Boots und Slip-ons in mehreren Farben, Plüschschuhe zum Bienenkostüm), 15 Frisuren (Strubbelig, Bob mit Pony, Afro, Mittellang, Dreadlocks, Zwei Zöpfe, Lange Wellen, Tolle, Dutt, Stufenschnitt, Schulterlang, Lang und glatt, Kurze Locken, Locken mittellang, Lange Locken), 16 Outfits in vier Schnitten mit Farben und ein Bienenkostüm (Standard für neue Avatare siehe „Glatze, ohne Haare hinten“), 1 Brille, 2 Hintergründe (Kinosaal und Nachthimmel), 1 Rahmen; alles andere wird freigeschaltet.
- Hautfarben `SKIN_1` bis `SKIN_6` von hell nach dunkel (`#FADEC4`, `#F5CCA9`, `#D9A073`, `#B57F53`, `#7A4C2B`, `#452818`), Haarfarben `BLACK`, `DARK_BROWN`, `CHESTNUT`, `LIGHT_BROWN`, `BLOND`, `GINGER`, `PINK`, `TEAL`, `SILVER` (vom Team: `#232020`, `#4A3222`, `#784F32`, `#B28153`, `#D9B36C`, `#C06435`, `#E89EB8`, `#5BA8B0`, `#D5DCDF`); Augenfarben `BLACK`, `GREY`, `LIGHT_BLUE`, `DARK_BLUE`, `LIGHT_GREEN`, `DARK_GREEN`, `LIGHT_BROWN`, `DARK_BROWN`, `RED`; Standard für neue Avatare `SKIN_2`, Haare `DARK_BROWN` und Augen `DARK_BROWN`. Die Farbwerte stehen nur im Frontend.
- Seltenheit `COMMON`, `RARE`, `EPIC`, `LEGENDARY`; Belohnungen auf Feld 5, 15, 25 … sind `COMMON`, auf 10, 20, 30 … `RARE`, Weltwechsel ab Level 50 `EPIC`, Level 100 `LEGENDARY`.
- Die Liste aller Cosmetics liegt als Seed in einer Flyway-Migration (Schlüssel wie `hair_popcorn_bun`, `frame_gold_reel`).

### Geschmacksprofil

- Swipe rechts `+1,0`, links `−1,0`, hoch `+1,5`, runter `−0,3`; bei Filmreihen gilt der Wert für jeden Teil. Eine Filmreihe ist die TMDB-Collection, also die genaue Reihe (z. B. nur die vier Avengers-Filme, nicht das ganze MCU; bei Iron Man nur Teil 1 bis 3).
- Bewertung im Tracker (0,5–5 Sterne): Beitrag `(Sterne − 3) / 2`.
- Duell: Gewinner `+0,2`, Verlierer `−0,1`.
- Trailer-Feed: mehr als 70 % angesehen `+0,3`, nach weniger als 3 Sekunden übersprungen `−0,2`, gemerkt `+1,0`.
- Ältere Signale verlieren an Gewicht (Halbwertszeit 180 Tage).
- Erwartete Wertung eines Films: Skalarprodukt aus Profilgewichten und Filmmerkmalen, auf 0–1 normiert.

### Onboarding

- 30 Karten, davon etwa 5 Filmreihen; abbrechen ist jederzeit möglich.
- Kandidaten aus TMDB `popular` und `top_rated`, verteilt über Genres und Jahrzehnte; als Nächstes kommt die Karte aus dem Genre oder Jahrzehnt mit den wenigsten Signalen.

### Vorschläge

- Stimmungen: `leicht` (Komödie, Animation, Familie, unter 110 Minuten), `spannend` (Thriller, Action, Krimi), `gruselig` (Horror, Mystery), `romantisch` (Liebesfilm, Drama), `nachdenklich` (Drama, Dokumentarfilm, Geschichte), `episch` (Abenteuer, Fantasy, Science-Fiction, ab 140 Minuten).
- Gruppenvorschläge: Schwelle `0,6`. Fairness-Bonus `+0,1` je Filmabend, bei dem ein Mitglied zurückgesteckt hat (seine erwartete Wertung lag unter `0,7`), aus den letzten drei Abenden, höchstens `+0,3`.
- Gruppen-Match: Stapel aus 20 Gruppenvorschlägen; ein Match ist ein Film, den alle Anwesenden nach rechts gewischt haben.

**Duelle:** Elo mit Startwert 1500 und K-Faktor 32.

### Räume (Großbild-Modus)

- Code mit 6 Zeichen aus `A–Z` ohne `I` und `O` und `2–9`.
- Ablauf nach 30 Minuten ohne Aktivität, höchstens 20 Teilnehmende.
- Der QR-Code zeigt auf `APP_PUBLIC_URL/join/{code}`.

**Poster-Quiz:** 10 Runden zu je 20 Sekunden, 6 Schärfestufen. Punkte: `1000 × verbleibende Zeit / 20 s`, falsche Antworten 0. Es kommen nur Filme vor, die mindestens ein Mitglied eingetragen hat.

**Abzeichen (erste Liste):** Erster Film; 10, 50, 100 und 500 Filme; Filme aus sechs Jahrzehnten; zehn Genres; Marathon (drei Filme an einem Tag); Onboarding abgeschlossen; erster Filmabend; erster Quizsieg; Filmreihe komplett.

**Challenge-Vorlagen:** ein Film je Jahrzehnt (1950er bis 2020er); Genre-Monat (fünf Filme eines Genres); Filmreihe komplett; X Filme in einem Monat.

**Geschmacks-Match:** `0,7 × Kosinus-Ähnlichkeit der Profile + 0,3 × Übereinstimmung bei gemeinsam bewerteten Filmen` (Letzteres erst ab drei gemeinsamen Filmen, sonst nur der erste Teil).

**Rückblicke:** Monatsrückblick am 1. jedes Monats um 03:00 Uhr, Jahresrückblick am 1. Januar; Zeitzone `Europe/Berlin`.

**Gemeinsame Termine:** Betrachtet werden die nächsten 21 Tage. Ein Abend ist frei, wenn zwischen 19 und 23 Uhr kein Termin liegt. Sortiert nach Anzahl freier Mitglieder, dann nach Datum.

### CSV-Import

- **Letterboxd** (`diary.csv`, `ratings.csv`, `watchlist.csv`): Spalten `Name`, `Year`, `Rating` (0,5–5), `Watched Date`; Zuordnung über TMDB-Suche mit Titel und Jahr.
- **IMDb** (`ratings.csv`, Watchlist-Export): Spalten `Const` (IMDb-ID), `Your Rating` (1–10, geteilt durch 2), `Title`, `Year`; Zuordnung über TMDB `/find/{imdb_id}`.
- **Netflix** (`NetflixViewingHistory.csv`): Spalten `Title`, `Date`; Zeilen mit Staffel- oder Folgenangabe (Serien) werden übersprungen.
- Treffer unter 80 % Sicherheit gehen zur Bestätigung an das Frontend.
- **Export:** `tmdb_id`, `title`, `year`, `status`, `rating`, `watched_on`, `tags`.

**Zwischenspeicher:** Filmdetails 7 Tage, Streaming-Anbieter 24 Stunden, Suchergebnisse (Filme und Personen) 1 Stunde.

## Arbeitsweise

- **`KONVENTIONEN.md` immer einhalten**; sie wird streng bewertet.
- **Pull Requests immer als Paket:** Ein Pull Request enthält genau ein zusammenhängendes Thema (ein Meilenstein oder ein Feature) mit Code, Tests und Doku, nichts Fremdes und nichts Halbes.
- **Branches genau nach dem benennen, was umgesetzt wurde:** `<art>/<inhalt>`, z. B. `feature/m3-watchlist-und-gesehen`, `fix/doppelter-eintrag-409`, `docs/readme-und-claude-md`. Hat sich der Inhalt während der Arbeit verändert, den Branch vor dem Pull Request umbenennen (`git branch -m`, neu pushen, alten Remote-Branch löschen). Keine allgemeinen oder automatisch erzeugten Namen wie `dev`, `update` oder `claude/…`. Details in `KONVENTIONEN.md`, Abschnitt Git.
- Vor jedem Commit `./mvnw verify`.
- Commits im Format Conventional Commits, z. B. `feat(entry): CSV-Import für Letterboxd`.
- Neue oder geänderte Endpunkte: README-Tabelle „REST-API“ im selben Pull Request anpassen und das Frontend-Repository darauf hinweisen.
- Externe Dienste in Tests immer mit WireMock simulieren; Tests brauchen weder Internet noch echte Schlüssel.
- Wenn etwas hier und in der README fehlt: eine vernünftige, kleine Lösung wählen, sie unten unter „Entscheidungen während der Umsetzung“ eintragen und weitermachen.

## Stand

Nach jedem abgeschlossenen Meilenstein hier abhaken.

- [x] 0 Konventionen und Grundgerüst
- [ ] 1 Datenmodell und Schnittstellen
- [ ] 2 Konto und Anmeldung
- [x] 3 Katalog und Filmliste
- [ ] 4 Import und Export
- [ ] 5 Gruppen und Statistiken
- [ ] 6 Entdecken I
- [ ] 7 Entdecken II
- [ ] 8 Gamification
- [ ] 9 Statistiken erweitert
- [ ] 10 Filmabende und Termine
- [ ] 11 optional: `ai`, `notification`

## Entscheidungen während der Umsetzung

- **Modul `catalog` statt `movie`:** Der TMDB-Client und der Filmzwischenspeicher wurden als `de.htw.kbe.catalog` angelegt. Die Doku folgt dem Code; die REST-Pfade bleiben `/api/movies/...`.
- **Unterpakete je Schicht** (`client`, `dto`, `entity`, `repository`, `service`, `resource`) statt flacher Module, wie im vorhandenen Code.
- **Filmzwischenspeicher als Tabellen:** `movies` (mit Roh-Antwort in `payload`), `genres`, `keywords`, `movie_genres`, `movie_keywords` ersetzen `movie_cache` aus dem Datenmodell oben; sie stehen in `V2__katalog_und_eintraege.sql`. Verknüpfungstabellen haben wie alle Tabellen eine eigene `id` und `created_at`.
- **Paket „Konten, Katalog, Gruppen und Datenbank“ vor den Meilensteinen:** Auf Wunsch des Teams wurden `V1`–`V3`, Konto und Anmeldung, der TMDB-Katalog (ohne Einträge) und die Gruppen (ohne Vorschläge) als ein Paket gebaut. Die Meilensteine 1, 2, 3 und 5 sind damit teilweise erledigt und werden erst abgehakt, wenn ihr ganzer Umfang steht. die übrigen Skripte folgen mit ihren Modulen (siehe „Migrationsnummern“).
- **TMDB-Zugang v3 oder v4:** `TMDB_API_TOKEN` darf ein Lesezugriffs-Token (v4, JWT mit zwei Punkten, als Bearer-Header) oder ein API-Schlüssel (v3, als Parameter `api_key`) sein; `TmdbAuthFilter` erkennt die Art.
- **Namen der TMDB-Records:** Records, die Antworten von TMDB abbilden, heißen `Tmdb…` (`TmdbMovieDetails`, `TmdbMoviePage`) statt `…Response`; so sind sie klar von den eigenen DTOs getrennt.
- **Wenige, wiederverwendbare DTOs:** `MovieSummaryResponse` dient Suche, Listen, Filmreihen und Gruppenfilmen; `PageResponse<T>` jeder Seitenabfrage; `UserResponse` steckt auch in `AuthTokenResponse`.
- **CDI-Events in `<modul>.event`:** z. B. `de.htw.kbe.user.event.UserDeletionRequestedEvent`, damit andere Module sie benutzen dürfen, ohne von `service` abzuhängen.
- **Login-Sperre:** Auch ein gesperrtes Konto bekommt „E-Mail oder Passwort falsch.“, damit niemand erfährt, ob ein Konto existiert.
- **Refresh-Token-Wiederverwendung:** Ein bereits ersetztes Token wird 30 Sekunden lang still abgelehnt (zwei Tabs erneuern gleichzeitig); danach gilt es als gestohlen und alle Sitzungen der Person enden (`moviesrus.auth.refresh-reuse-grace-seconds`).
- **Gelöschtes Konto mit noch gültigem JWT:** `GET /api/me` antwortet `404`, `POST /api/auth/refresh` `401`; das Frontend meldet in beiden Fällen ab.
- **Gruppen:** Einladungscode 8 Zeichen ohne `I`, `O`, `0`, `1`, beim Beitritt sind Leerzeichen, Bindestriche und Kleinschreibung erlaubt. Verlässt der letzte Admin die Gruppe, wird das am längsten dabei gewesene Mitglied Admin; verlässt das letzte Mitglied sie, wird sie gelöscht. Nur Admins fügen Gruppenfilme hinzu oder entfernen sie; fremde Gruppen antworten mit `404`.
- **JWT-Schlüssel im Dev- und Testmodus:** SmallRye JWT erzeugt sie beim Start im Speicher; nur `prod` braucht `keys/`.
- **`.env.example` für den Dev-Start:** JDBC-URL und JWT-Schlüsselpfade sind auskommentiert. Umgebungsvariablen gelten für alle Profile; gesetzt würden sie Dev Services und die Schlüssel im Speicher abschalten. `docker-compose.yml` setzt beide selbst.
- **Katalog ohne Anmeldung:** Suche, Listen, Filmdetails, Trailer, Anbieter und Filmreihen (`MovieResource`, `CollectionResource`, `ProviderResource`) sind `@PermitAll`, wie bei TMDB oder IMDb. Ein ungültiges oder abgelaufenes Token führt dort nicht zu `401`. Eigene Daten und Gruppen brauchen weiter ein JWT; der TMDB-Zwischenspeicher fängt die zusätzliche Last ab.
- **Testport zufällig:** `%test.quarkus.http.test-port=0`; `@QuarkusTest` nimmt einen freien Port statt fest `8081`. Sonst schlägt `./mvnw package` fehl, sobald auf dem Rechner etwas anderes Port 8081 belegt.
- **Zeilenenden:** `.gitattributes` erzwingt LF für alle Textdateien (CRLF nur für `*.cmd` und `*.bat`). Sonst checkt Git unter Windows mit `core.autocrlf` CRLF aus, und Checkstyle (`NewlineAtEndOfFile`) bricht schon `./mvnw quarkus:dev` ab.
- **Filmliste nur mit Datum:** `V4__eintraege_mit_zeitpunkt.sql` hatte `watched_on` zu `watched_at` mit Uhrzeit gemacht; auf Wunsch des Teams macht `V6__eintraege_nur_datum.sql` das wieder rückgängig (`watched_on`, `date`; alte Werte zählen mit ihrem Tag in Berlin). Die API heißt `watchedOn` (`2026-12-17`). Gesehen ohne Datum bekommt den heutigen Tag in `moviesrus.time-zone`; ein Datum nach heute ist Zukunft (`400`). Wann gespeichert wurde, steht weiter mit Uhrzeit in `created_at`, ebenso der Registrierungszeitpunkt. Liste neueste zuerst nach `coalesce(watched_on, created_at)`, dann `created_at`, Seiten zu 20 (höchstens 100).
- **Meilenstein 3 komplett:** `POST /api/me/entries/{id}/rewatch` zählt `rewatch_count` hoch und braucht wie `PUT` die `version`, damit ein doppelter Klick nicht zweimal zählt; `watched_on` wird das späteste Schauen.
- **Keine Filmreihe auf einmal als gesehen:** Auf Wunsch des Teams gibt es dafür keinen Endpunkt. Filmreihen dienen nur im Onboarding dazu, den Geschmack festzuhalten (ein Swipe gilt für jeden Teil). Gemeint ist immer die TMDB-Collection, also die genaue Reihe: „Avengers“ sind nur die Avengers-Filme, nicht alle MCU-Filme.
- **Erfahrungspunkte über Events:** `EntryService` feuert `EntryChangedEvent` und `EntryDeletedEvent` (`de.htw.kbe.entry.event`); `XpService` in `gamification` schreibt in derselben Transaktion gut. `ENTRY_WATCHED` und `ENTRY_RATED` haben die ID des Eintrags als `source_ref`. Wechselt ein Eintrag zurück auf die Watchlist oder verliert er die Bewertung, bleiben die Punkte; erst Löschen zieht sie ab. Auf Wunsch des Teams gibt es für gesehene Filme kein Tageslimit. `ENTRY_REWATCHED` (2 XP) hat `<Eintrag-ID>:<Nummer des erneuten Sehens>` als `source_ref`; Löschen entfernt auch diese Gutschriften.
- **Migrationsnummern:** `V5__erfahrungspunkte.sql` kam vor den übrigen geplanten Skripten; diese bekommen jeweils die nächste freie Nummer statt fester Nummern.
- **Optimistic Locking:** `PUT` braucht die zuletzt gelesene `version`. Weicht sie ab oder ändert ein zweites Gerät gleichzeitig, antwortet der Service mit `409` statt dem allgemeinen Fehler.
- **Avatar mit XP im Onboarding:** `PUT /api/me/avatar` speichert ein Teil je Kategorie (Zubehör freiwillig) als JSON in `avatars.parts`; `GET` antwortet `404`, solange es keinen gibt. Der erste gespeicherte Avatar bringt einmalig 25 XP (`AVATAR_CREATED`, `source_ref` `avatar`, `moviesrus.xp.avatar-created`); die Antwort nennt sie in `xpAwarded`, damit das Frontend „+25 XP“ zeigen kann. Erlaubt sind das Starter-Set, Level-Belohnungen ab ihrem Level und Teile für Abzeichen mit ihrem Abzeichen; Teile für Challenges sind bis zu den Challenges gesperrt (`400`, „Dieses Teil ist noch nicht freigeschaltet.“). `V7__avatar_und_cosmetics.sql` legt `cosmetics` mit dem Starter-Set (22 Teile) und drei ersten Level-Belohnungen an; `user_cosmetics` folgt mit den Abzeichen. JSON-Spalten nutzen Jackson ohne die REST-Einstellungen (`quarkus.hibernate-orm.mapping.format.global=ignore`).
- **Nutzernamen statt Anzeigenamen:** Auf Wunsch des Teams ersetzt `username` den Anzeigenamen überall (`UserResponse`, Registrierung, Profil, Mitgliederlisten `MemberResponse.username`, Gruppenfilme `addedByUsername`). Gespeichert wird ohne `@`; ein `@` in der Eingabe ist nicht erlaubt. Ist der Name vergeben, antworten Registrierung und `PUT /api/me` mit `409` („Dieser Nutzername ist schon vergeben.“); gleiche Namen in anderer Schreibweise zählen als vergeben, weil alles klein gespeichert wird. `GET /api/users/username-available?username=` ist öffentlich, damit das Registrierungsformular schon beim Tippen „frei“ oder „vergeben“ zeigen kann. `V8__nutzernamen.sql` gibt bestehenden Konten den Anzeigenamen ohne unerlaubte Zeichen plus ID (z. B. `ani_1`) und prüft die Regeln zusätzlich per `check`.
- **Suche nach Filmen, Personen und Nutzern:** Das Frontend sucht in drei Bereichen. Filme (`/api/movies/search`) und Personen (`/api/people/search`, TMDB `search/person`, je Person höchstens drei bekannte Filme, Serien fallen weg) sind öffentlich wie der übrige Katalog. Nutzer (`/api/users/search`) gibt es nur angemeldet, damit niemand alle Nutzernamen abgreifen kann; die Antwort enthält nur `id` und `username`, nie die E-Mail. Gesucht wird ab 2 Zeichen in Nutzernamen (ein `@` davor wird ignoriert, Unterstriche zählen wörtlich), Namen mit diesem Anfang zuerst, dann kürzere; höchstens 20 Treffer. Ein Profil anderer Personen und Freundschaften folgen später.
- **Abzeichen mit Fortschritt:** `GET /api/me/badges` liefert alle Abzeichen aus `BadgeKey` mit Gruppe (`MOVIES`, `VARIETY`, `MOMENTS`, `SOCIAL`), Ziel und bisherigem Stand, damit das Frontend zeigt, was noch fehlt; Namen und Beschreibungen stehen nur im Frontend. Geprüft wird bei jedem gesehenen Film (`EntryChangedEvent`) und beim Abruf, so bekommen auch ältere Konten ihre Abzeichen. `V9__abzeichen.sql` legt `badges` an; jedes Abzeichen bringt einmal 25 XP (`BADGE_EARNED`, `moviesrus.xp.badge-earned`). Abzeichen und ihre XP bleiben, wenn Einträge gelöscht werden. Gezählt werden Jahrzehnte und Genres aus dem Filmzwischenspeicher (`CatalogService.movieFacts`, ohne TMDB-Aufruf), ein Marathon sind drei Filme mit demselben Gesehen-Datum, und eine Filmreihe ist komplett, wenn alle schon erschienenen Teile der TMDB-Collection gesehen sind (mindestens zwei; angezeigt wird die Reihe, die am weitesten ist). Ist TMDB nicht erreichbar, zählen Filmreihen erst beim nächsten Mal. Onboarding, erster Filmabend und erster Quizsieg stehen schon mit `available = false` in der Liste und lassen sich erst mit ihren Funktionen verdienen. Versteckte Erfolge folgen später.
- **Abzeichen schalten Avatar-Teile frei:** Auf Wunsch des Teams laufen Abzeichen und Cosmetics nach derselben Logik: Wer ein Abzeichen erreicht, bekommt das Abzeichen, 25 XP und ein Teil für den Avatar. `V10__cosmetics_fuer_abzeichen.sql` ergänzt `cosmetics.unlock_badge` (ein Teil je Abzeichen, auch für die noch nicht verfügbaren) und legt zwölf Platzhalter-Teile an; welche Meilensteine es gibt und wie Abzeichen und Teile aussehen, passt das Team später an. Ob ein Teil frei ist, folgt direkt aus `badges` (`BadgeService.earnedKeys`); `user_cosmetics` braucht es dafür nicht und kommt erst, falls Challenges es brauchen. `GET /api/cosmetics` nennt das Abzeichen (`unlockBadge`), `GET /api/me/badges` die Belohnung (`reward`).
- **Avatar in 16 Ebenen mit 3D-Figur:** Auf Wunsch des Teams besteht der Avatar aus 16 Ebenen von hinten nach vorne (Hintergrund, Aura, Haare hinten, Körper, Gesicht, Nase, Mund, Schuhe, Kleidung, Hand-Item, Frisur, Gesichts-Accessoire, Kopfbedeckung, Begleiter, Rahmen, Status-Bubble). Die Reihenfolge von `CosmeticCategory` ist die Zeichenreihenfolge. Der Körper ist auf Wunsch des Teams eine einheitliche 3D-Figur auf einem Podest in fünf Hautfarben (`body_1` bis `body_5`); eine Auswahl weiblich oder männlich gibt es nicht. Farben färbt die App nicht selbst: Jede Farbvariante ist ein eigenes Teil mit eigenem Bild, das das Team liefert; das gilt später auch für Haare und Kleidung. Standard-Kleidung ist Pulli mit dunkelblauer Jeans (`outfit_sweater_blue_jeans`), hellblaue, schwarze und graue Jeans sind von Anfang an freie Farbvarianten; jedes Kleidungsstück ist ein Bild, das auf die Figur passt. Die Ebene Gesicht sind Augen mit Brauen; zehn Augenpaare (`eyes_dot` bis `eyes_skeptical`) sind von Anfang an frei, ebenso acht Münder (`mouth_smile` bis `mouth_cat`). Auf Wunsch des Teams gibt es zwei Nasen (`nose_round`, `nose_oval`) als freiwillige Ebene zwischen Augen und Mund; jede Nase hat ein Bild je Hautfarbe, und das Frontend zeichnet automatisch die zur gewählten Figur passende (`body_3` → Hautfarbe 3). Gespeichert wird nur die Form. Schuhe sind eine freiwillige Ebene unter der Kleidung, damit die Hose darüber fällt: Sneaker in Schwarz und Grün (`shoes_sneaker_black`, `_green`), rote Sneaker als eigenes Modell (`shoes_red_sneaker`) und Lederschuhe in Schwarz und Braun (`shoes_loafer_black`, `_brown`), alle von Anfang an frei. Wie bei den Jeans ist jede Farbe ein eigenes Teil; das Frontend zeigt Farbvarianten desselben Modells als ein Teil mit Farbkreisen. Wie bei Spielfiguren stellt man bei den Augen Größe, Höhe und Abstand, bei Nase und Mund Größe und Höhe unabhängig voneinander in drei Stufen ein (auf Wunsch des Teams immer in dieser Reihenfolge): 1 kleiner, tiefer oder enger, 2 wie gezeichnet (auch ohne Angabe), 3 größer, höher oder weiter. Die API fasst sie im Objekt `face` zusammen (`AvatarFace`: `eyeHeight`, `eyeSpacing`, `eyeSize`, `noseHeight`, `noseSize`, `mouthHeight`, `mouthSize`); gespeichert werden sie in `avatars.eye_height`, `eye_spacing`, `eye_size`, `nose_height`, `nose_size`, `mouth_height` und `mouth_size`, die Verschiebung je Stufe rechnet das Frontend. Pflicht sind Hintergrund, Körper, Gesicht, Mund, Kleidung und Frisur; die übrigen Ebenen sind freiwillig, auch der Rahmen. `V11__avatar_ebenen.sql` überträgt bestehende Avatare: Kopfform entfällt, der alte Hautton wählt die nächstliegende Hautfarbe, alle bekommen Punktaugen und Lächeln, die alte Frisur wird zu Frisur und hinterer Haarform. Die Abzeichen-Teile wandern auf ihre Ebene (Kinokarte, Popcorn-Eimer und Filmklappe in die Hand, 3D-Brille ins Gesicht). Neue Level-Belohnungen auf Feld 15 (Aura), 20 (Mütze), 25 (Katze) und 30 (Popcorn-Bubble) zeigen die freiwilligen Ebenen.
- **Meilensteine einheitlich formuliert:** Auf Wunsch des Teams heißt jeder Meilenstein, der ein Abzeichen oder ein Avatar-Teil freischaltet, nach dem Muster Zahl (wenn es eine gibt), Subjekt, Verb im Partizip: „100 Filme gesehen“, „1 Filmreihe komplett gesehen“, „Level 5 erreicht“, „1 Filmabend beigetreten“. Gesperrte Teile zeigen im Frontend Titel und Voraussetzung, z. B. „Schalte „Erster Film – 1 Film gesehen“ frei“; Meilensteine ohne Namen (Level-Belohnungen) nur die Voraussetzung. Seit der Verwaltung liefert das Backend Regel (`type`) und Zielwert (`target`), und das Frontend baut den Text nach diesem Muster; Namen von Abzeichen kommen aus der Verwaltung.
- **Verwaltung für Meilensteine, Abzeichen und Cosmetics:** Auf Wunsch des Teams pflegt eine Verwaltung, was es gibt, statt `BadgeKey` im Code. Ein Meilenstein ist eine Regel mit Zielwert (`MilestoneType`, z. B. `MOVIES_WATCHED` mit 100 = „100 Filme gesehen“; dazu `MOVIES_RATED`, `DECADES_WATCHED`, `GENRES_WATCHED`, `MOVIES_ON_ONE_DAY`, `COLLECTIONS_COMPLETED`, `LEVEL_REACHED` und die noch nicht verfügbaren `ONBOARDING_FINISHED`, `MOVIE_NIGHTS_JOINED`, `QUIZZES_WON`). Mit Gruppe und Namen auf Deutsch und Englisch ist er ein Abzeichen; jeder Meilenstein kann Cosmetics freischalten (`unlock_type` `MILESTONE`, Spalte `cosmetics.milestone_id`). `V12__verwaltung.sql` legt `milestones` und `cosmetic_images` an, macht die zwölf Abzeichen und die Level-Belohnungen (`LEVEL_5` usw.) zu Meilensteinen und gibt jedem Cosmetic Namen, `enabled` und `sort_order` (je Ebene). Erreichte Meilensteine stehen in `badges`, auch die, die kein Abzeichen sind; XP gibt es nur für Abzeichen. Teile für „Level erreicht“ sind zusätzlich sofort ab dem Level frei. Ein ausgeschalteter Meilenstein wird nicht mehr verliehen, schon erreichte bleiben. Der Zugang zur Verwaltung ist kein Konto: `ADMIN_EMAIL` und `ADMIN_PASSWORD_HASH` (BCrypt; `$2b$` und `$2y$` z. B. von `htpasswd` werden wie `$2a$` geprüft) kommen aus der Umgebung, ohne sie ist `POST /api/admin/auth/login` abgeschaltet. Das JWT hat das Subjekt `admin` und die Rolle `admin` (`Roles.ADMIN`), kein Refresh-Token; eigene Daten unter `/api/me` gehen damit nicht (`401`), Nutzer-Tokens bekommen in der Verwaltung `403`. Fehlversuche sperren wie beim Login nach 5 Versuchen 15 Minuten, nur im Speicher. Schlüssel bleiben nach dem Anlegen fest, bei Cosmetics auch die Ebene. Löschen geht nur bei Meilensteinen, die niemand erreicht hat und an denen kein Teil hängt (sonst `409`); Cosmetics schaltet man aus: `GET /api/cosmetics` zeigt sie nicht mehr, wer sie trägt, darf sie behalten. Die Reihenfolge setzen `PUT /api/admin/milestones/order` und `PUT /api/admin/cosmetics/order` (je Ebene) mit allen Schlüsseln; feste Pfade gehen in JAX-RS vor `{key}`, und `order` passt auf kein Schlüsselmuster. Bilder lädt die Verwaltung roh hoch (`PUT …/image`, WebP oder PNG, erkannt an den ersten Bytes, höchstens 2 MB); `GET /api/cosmetics/{key}/image` ist öffentlich, damit `<img>` ohne Token lädt, und `imageUrl` trägt `?v=` mit dem Änderungszeitpunkt. Teile ohne hochgeladenes Bild zeichnet das Frontend weiter selbst.
- **Studio-Hintergründe und Frisuren in fünf Farben:** Auf Wunsch des Teams sind fünf Bilder desselben Studio-Hintergrunds in Creme, Salbei, Hellblau, Rosé und Sand die Standard-Hintergründe (`background_studio_cream` bis `background_studio_sand`); Kinosaal und Nachthimmel bleiben frei und stehen dahinter. Frisuren gibt es in vier Schnitten (`hair_shaggy_*` strubbelig, `hair_quiff_*` Tolle, `hair_swept_*` Seitenscheitel, `hair_wavy_*` Wellen) in Blond, Braun, Schwarz, Rot und Grau (`…_blond`, `_brown`, `_black`, `_red`, `_grey`). Alle sind Bilder des Teams im Starter-Set, und wie bei den Jeans ist jede Farbe ein eigenes Teil. `V13__hintergruende_und_frisuren.sql` legt sie an und stellt sie in ihrer Ebene nach vorne. Die vier Platzhalter-Frisuren ohne Bild (`hair_short`, `hair_side_swept`, `hair_curly`, `hair_buzz`) schaltet sie aus: Wer sie trägt, behält sie, neu wählen lassen sie sich nicht mehr; die Verwaltung kann sie wieder einschalten. Im Frontend wählt man bei den Frisuren zuerst die Haarfarbe, dann den Schnitt; bei den Hintergründen ist das Studio eine Kachel mit Farbkreisen.
- **Haare in zwei Ebenen:** Auf Wunsch des Teams wählt man Frisur (vorne) und Haare hinten getrennt. Kurze Frisuren haben keine Haare hinten: `cosmetics.blocks_hair_back` sperrt dann die Ebene Haare hinten. `PUT /api/me/avatar` antwortet bei beidem zusammen mit `400` („Zu dieser Frisur passen keine Haare hinten.“), und `GET /api/cosmetics` nennt die Sperre in `blocksHairBack`, damit das Frontend die Auswahl sperrt. Die Verwaltung setzt sie je Frisur (`blocksHairBack` beim Anlegen und Ändern, zählt nur bei `HAIR_FRONT`), so bekommen auch neue Frisuren sie. `V14__haare_hinten.sql` sperrt die vier kurzen Schnitte, entfernt bei bestehenden Avataren mit kurzer Frisur die Haare hinten und legt Bilder des Teams an: den Mittelscheitel mit langen Strähnen vorne (`hair_parted_*`), der Haare hinten zulässt, und lange Haare hinten (`hair_back_long_*`), beide in Blond, Braun, Schwarz, Rot und Grau. Die drei Platzhalter ohne Bild (`hair_back_long`, `hair_back_ponytail`, `hair_back_bun`) schaltet sie aus; wer sie trägt, behält sie. Der Popcorn-Dutt sperrt keine Haare hinten.
- **Avatar im 2D-Stil, Haut und Haare färbt die App:** Auf Wunsch des Design-Teams ersetzt ein 2D-Stil (dicke schwarze Linien, Designer-Toy-Look) die 3D-Figur. Statt eines Teils je Farbe liefert das Team jedes Teil einmal mit weißer Füllung und schwarzen Linien, und die App färbt Körper und Nase mit der Hautfarbe, Frisur und Haare hinten mit der Haarfarbe. `avatars.skin_tone` (`SkinTone`, `SKIN_1` bis `SKIN_6`) und `avatars.hair_color` (`HairColor`, acht Farben) sind Pflicht in `PUT /api/me/avatar` (`skinTone`, `hairColor`; ohne sie `400`) und stehen in der Antwort; die Farbwerte stehen nur im Frontend, damit das Team sie ändern kann, ohne die Datenbank anzufassen. Weitere Farben brauchen einen neuen Wert in der Aufzählung und eine Migration. `V15__avatar_2d_mit_farben.sql` legt die Figur `body_base` und die fünf Frisuren ohne Farbe an (die kurzen Schnitte sperren weiter die Haare hinten), schaltet `hair_back_long` wieder ein, löscht die Teile je Farbe (`body_1` bis `body_5`, `hair_*_blond` usw., `hair_back_long_*`) und überträgt bestehende Avatare: Die alte Figur wählt die nächste Hautfarbe, die alte Frisurfarbe die Haarfarbe. Die Studio-Hintergründe waren Bilder im 3D-Stil und sind ausgeschaltet; Avatare damit tragen jetzt den Kinosaal. Augen, Münder, Nasen, Schuhe und Kleidung bleiben als Teile mit ihren Schlüsseln, ihre neuen Bilder liefert das Team im 2D-Stil (hochgeladen in der Verwaltung oder im Frontend). Die zehn Augenpaare des Design-Bogens heißen in dessen Reihenfolge `eyes_annoyed` (Genervt), `eyes_lashes` (Wimpern), `eyes_happy`, `eyes_wink`, `eyes_sparkle`, `eyes_sleepy`, `eyes_bored` (Gelangweilt), `eyes_wide`, `eyes_skeptical` und `eyes_fierce`; Punktaugen, Verliebt und Besorgt gibt es darin nicht, V15 löscht sie und gibt Avataren damit Kulleraugen bzw. Funkelnd. Auf Wunsch des Teams färbt die App auch die Iris: `avatars.eye_color` (`EyeColor`, neun Farben von Schwarz bis Rot, Standard Dunkelbraun) ist wie Haut- und Haarfarbe Pflicht in `PUT /api/me/avatar` (`eyeColor`, ohne sie `400` „Bitte wähle eine Augenfarbe.“). Das Team zeichnet die Iris rot; Rot ist deshalb auch wählbar und zeigt die Augen genau wie gezeichnet. Die Lider von „Verschlafen“ färbt das Frontend mit der Hautfarbe. Die fünf Nasen sind nur schwarze Linien und heißen in der Reihenfolge des Teams `nose_hook` (Haken), `nose_dot` (Punkt), `nose_arch` (Bogen), `nose_u` (U-Form) und `nose_curve` (Schwung); Rund und Oval löscht V15, Avatare damit bekommen Punkt bzw. U-Form. Die zehn Münder sind schwarze Linien, zwei mit roter Zunge, und heißen in der Reihenfolge des Teams `mouth_smile` (Lächeln), `mouth_wide` (Breites Lächeln), `mouth_smirk` (Schmunzeln), `mouth_neutral` (Neutral), `mouth_surprised` (Staunen), `mouth_wavy` (Wellig), `mouth_dimple` (Grübchen), `mouth_laugh` (Lachen), `mouth_grimace` (Grimasse) und `mouth_sad` (Traurig); Zunge raus und Katzenmund löscht V15, Avatare damit bekommen Lachen bzw. Lächeln. Auf Wunsch des Teams sind Augenbrauen eine eigene, freiwillige Ebene `EYEBROWS` zwischen Augen und Nase (17 Ebenen statt 16); die App färbt sie mit der Haarfarbe. Die zehn Formen heißen in der Reihenfolge des Teams `brows_block` (Kantig), `brows_soft` (Sanft), `brows_thin` (Schmal), `brows_angry` (Wütend), `brows_raised` (Hochgezogen), `brows_worried` (Besorgt), `brows_stern` (Streng), `brows_flat` (Gerade), `brows_skeptical` (Skeptisch) und `brows_bushy` (Buschig). Mit der neuen Farbpalette des Teams kommt Hellbraun (`LIGHT_BROWN`) als neunte Haarfarbe zwischen Kastanie und Blond dazu.
- **Augenbrauen mit eigenen Reglern, Feinjustierung in der Verwaltung:** Auf Wunsch des Teams haben die Augenbrauen wie die Augen drei Regler: Größe, Höhe und Abstand (`AvatarFace.browSize`, `browHeight`, `browSpacing`; `avatars.brow_size`, `brow_height`, `brow_spacing`, je 1–3). Seit V17 hängen sie nicht mehr an den Reglern der Augen (siehe „Glatze, ohne Haare hinten, eigenständige Augenbrauen“). Außerdem legt die Verwaltung je Teil fest, wo Stufe 2 der Regler liegt: `cosmetics.placement_height` (Bildpunkte der Zeichenfläche 432 × 576, positiv höher, −60 bis 60), `placement_size` (Prozent, 40 bis 200) und `placement_spacing` (nur Augen und Augenbrauen, −60 bis 60). Die Stufen 1 und 3 liegen immer einen festen Schritt darunter und darüber (die Schritte stehen im Frontend), wandern also mit. Das gilt nur für Augen, Augenbrauen, Nase und Mund (`CosmeticPlacement.ADJUSTABLE`); bei anderen Ebenen bleibt die Angabe wie gezeichnet. `GET /api/cosmetics` und die Verwaltung liefern sie als `placement`; beim Anlegen und Ändern ist `placement` freiwillig, ohne Angabe bleibt sie, wie sie ist. V15 überträgt die beiden bisher im Frontend festen Ausnahmen: Fröhliche Augen liegen 8 Bildpunkte höher, alle Nasen bei 80 %.
- **Fünfzehn Frisuren des Teams, Kleidung über der Frisur:** Auf Wunsch des Teams ersetzen fünfzehn Frisuren im 2D-Stil die bisherigen fünf; sie heißen in der Reihenfolge des Teams `hair_shaggy` (Strubbelig), `hair_bob` (Bob mit Pony), `hair_afro` (Afro), `hair_medium` (Mittellang), `hair_locs` (Dreadlocks), `hair_pigtails` (Zwei Zöpfe), `hair_wavy` (Lange Wellen), `hair_quiff` (Tolle), `hair_bun` (Dutt), `hair_layered` (Stufenschnitt), `hair_shoulder` (Schulterlang), `hair_straight` (Lang und glatt), `hair_curls_short` (Kurze Locken), `hair_curls_medium` (Locken mittellang) und `hair_curls_long` (Lange Locken). Strubbelig, Tolle, Dutt und Kurze Locken sperren die Haare hinten. Seitenscheitel und Mittelscheitel gibt es nicht mehr; V15 gibt Avataren damit Strubbelig bzw. Mittellang. Die Feinjustierung der Verwaltung gilt auch für Frisur und Haare hinten (`CosmeticPlacement.ADJUSTABLE`), dort nur Höhe und Größe, weil es keine Regler gibt: So lässt sich je Frisur festlegen, wie hoch und wie groß sie auf dem Kopf sitzt. Auf Wunsch des Teams liegt die Kleidung über der Frisur (`HAIR_FRONT` kommt in `CosmeticCategory` vor `OUTFIT`), lange Haare fallen also hinter Pulli und Jacke.
- **Kopfbedeckungen des Teams als Level-Belohnungen:** Auf Wunsch des Teams gibt es fünf Kopfbedeckungen im Urban-Stil, fertig gefärbt (die App färbt sie nicht): Basecap (`headwear_cap`), Mütze (`headwear_beanie`, wie bisher Level 20), Fischerhut (`headwear_bucket_hat`), Kopfhörer (`headwear_headphones`) und Krone (`headwear_crown`), in dieser Reihenfolge. Wann sie frei werden, gab das Team nicht vor; nach den Standardwerten für Belohnungsfelder sind es Level 35 (Basecap, `COMMON`), 40 (Kopfhörer, `RARE`), 45 (Fischerhut, `COMMON`) und 100 (Krone, `LEGENDARY`). Die Verwaltung kann das ändern. V15 legt dafür die Meilensteine `LEVEL_35`, `LEVEL_40`, `LEVEL_45` und `LEVEL_100` an. Die Feinjustierung der Verwaltung gilt jetzt auch für Kopfbedeckungen (`CosmeticPlacement.ADJUSTABLE`, nur Höhe und Größe); die Basecap sitzt damit 25 Bildpunkte höher als geliefert, damit der Schirm über den Augenbrauen endet.
- **Outfits des Teams mit Farben je Teil:** Auf Wunsch des Teams gehören Ober- und Unterteil eines Outfits immer zusammen (ein Teil auf der Ebene `OUTFIT`), nur Schuhe wählt man getrennt. Das Design-Team liefert jedes Outfit farbig und als weiße Vorlage; daraus entsteht beim Einbau im Frontend je Farbe ein fertiges Bild. Jede Farbe ist ein eigenes Teil, damit die Verwaltung später einzelne Farben an Meilensteine hängen kann, nicht nur das Outfit; vorerst sind alle von Anfang an frei. V15 legt in der Reihenfolge des Teams an: T-Shirt mit Jeans-Shorts in Blau, Hellblau, Grau und Schwarz (`outfit_tshirt_<farbe>_jeans`, nur die Shorts wechseln die Farbe), ein Kleid in Rot, Schwarz, Blau und Rosa (`outfit_dress_<farbe>`), den schwarzen Pulli mit Jeans in denselben vier Farben (die bisherigen Teile `outfit_sweater_<farbe>_jeans`, jetzt in der Reihenfolge Blau, Hellblau, Grau, Schwarz und mit „blaue“ statt „dunkelblaue“ Jeans), einen Anzug in Marineblau, Weiß und Schwarz (`outfit_suit_<farbe>`) und das Bienenkostüm (`outfit_bee`). Standard bleibt `outfit_sweater_blue_jeans`. Die vier Platzhalter ohne Bild (`outfit_hoodie`, `outfit_tshirt`, `outfit_cardigan`, `outfit_usher`) schaltet V15 aus; wer sie trägt, bekommt T-Shirt mit blauen Shorts bzw. den Standard-Pulli. Die Belohnungen für Abzeichen (`outfit_usher_vest` usw.) bleiben Platzhalter und stehen hinter den Outfits des Teams.
- **Schuhe des Teams mit Farben je Teil, über der Kleidung:** Auf Wunsch des Teams gibt es vier Schuhmodelle im Urban-Stil in mehreren Farben, wie die Outfits ein Teil je Farbe und vorerst alle von Anfang an frei: Laufschuhe mit blauen oder grünen Akzenten und ganz in Schwarz (`shoes_runner_blue`, `_green`, `_black`), High-Tops in Rot, Dunkelblau und Dunkelgrün (`shoes_high_top_red`, `_navy`, `_green`), Boots in Gelb und Schwarz (`shoes_boot_wheat`, `_black`) und Slip-ons mit schwarzem oder rosa Karo, in Schwarz und in Weiß (`shoes_slip_on_checker_black`, `_checker_pink`, `_black`, `_white`), dazu die Plüschschuhe zum Bienenkostüm (`shoes_fluffy`, eine Farbe). Die Schlüssel nennen das Modell, keine Marke. V15 legt sie an und schaltet die fünf Platzhalter ohne Bild aus (`shoes_sneaker_black` usw.); wer sie trägt, bekommt das nächstliegende Modell. Auf Wunsch des Teams liegen die Schuhe über der Kleidung (`SHOES` steht in `CosmeticCategory` jetzt hinter `OUTFIT`), weil Shorts und Kleider über den Knöcheln enden und Boots und High-Tops sonst von Hosenbeinen verdeckt würden.
- **Gespeicherte Outfits:** Auf Wunsch des Teams kann jede Person Outfits speichern und später mit einem Klick wieder anziehen. Ein Outfit ist ein Name (1–30 Zeichen, getrimmt) mit den Teilen der Kategorien, die man „anzieht“ (`CosmeticCategory.wearable()`: Frisur, Haare hinten, Kleidung, Schuhe, Hand-Item, Gesichts-Accessoire, Kopfbedeckung) und der Haarfarbe, weil eine Frisur ohne Farbe nicht vollständig ist. Figur, Hautfarbe, Gesicht und alles um die Figur herum (Hintergrund, Aura, Begleiter, Rahmen, Status) gehören nicht dazu und bleiben beim Anziehen, wie sie sind. Frisur und Kleidung sind Pflicht. Es gelten dieselben Regeln wie beim Avatar (`AvatarService.checkedParts`): nur freigeschaltete Teile, keine Haare hinten zu kurzen Frisuren, Teile des getragenen Avatars dürfen auch ausgeschaltet sein. Anziehen ist Sache des Frontends, es übernimmt die Teile in den Entwurf und speichert wie immer mit `PUT /api/me/avatar`; so gibt es keinen zweiten Weg, den Avatar zu ändern. `GET`/`POST /api/me/avatar/looks` und `DELETE /api/me/avatar/looks/{id}` (fremde `404`); höchstens 20 je Person (`moviesrus.avatar.max-looks`, darüber `409`). Wird ein Teil später ausgeschaltet, bleibt es im Outfit; das Frontend lässt es beim Anziehen weg. `V16__gespeicherte_outfits.sql` legt `avatar_looks` an, Konto löschen entfernt sie per `on delete cascade`.
- **Glatze, ohne Haare hinten, eigenständige Augenbrauen:** Auf Wunsch des Teams ist die Frisur freiwillig; ohne Frisur hat der Avatar eine Glatze (`CosmeticCategory.HAIR_FRONT` nicht mehr `required`), die Haarfarbe bleibt für die Augenbrauen gespeichert. Ein gespeichertes Outfit braucht nur noch Kleidung („Ein Outfit braucht Kleidung.“). Haare hinten gibt es nicht mehr: `V17__glatze_ohne_haare_hinten.sql` schaltet alle Teile der Ebene aus und entfernt sie aus `avatars.parts` und `avatar_looks.parts`. Die Ebene und `blocksHairBack` bleiben im Code, damit die Verwaltung sie wieder einschalten kann; bis dahin antwortet `PUT /api/me/avatar` mit Haaren hinten `400` („Dieses Teil ist noch nicht freigeschaltet.“). Alle Nasen sitzen eine Spur kleiner (`placement_size` 65 statt 80). Die Augenbrauen bewegen sich nicht mehr mit den Augen; Größe, Höhe und Abstand stellt man nur mit ihren eigenen Reglern ein (`browSize`, `browHeight`, `browSpacing`), gerechnet wird weiter im Frontend. Hautfarbe 1 ist etwas kräftiger (`#FADEC4`, steht nur im Frontend). Der Vorschlag für neue Avatare kommt vom Team: Kinosaal, Hautfarbe 2, Augen „Genervt“ in Größe 3, Augenbrauen „Sanft“ in Größe und Höhe 3, Nase „Bogen“, Mund „Wellig“, Strubbelig in Dunkelbraun, T-Shirt mit blauen Jeans-Shorts und Slip-ons mit schwarzem Karo, ohne Rahmen; er steht nur im Frontend.
- **Profilseite, Freunde und Kommentare wie bei Steam:** Auf Wunsch des Teams gibt es ein neues Modul `social` (`de.htw.kbe.social`), das Profile, Freundschaften und Kommentare bündelt und die Daten der anderen Module nur über deren Services liest (`UserService.findPublic`, `EntryService.entryFacts` und `list`, `CatalogService.movieFacts` jetzt mit Laufzeit, `CatalogService.genreNames`, `XpService.progress`, `BadgeService.list`, `AvatarService.findAll`). `GET /api/users/{username}/profile` liefert Avatar, Nutzername, Bio, Fortschritt, Zahlen (gesehen, Watchlist, bewertet, Abzeichen, Freunde, Kommentare), die wichtigsten Statistiken (Filme im laufenden Jahr in `moviesrus.time-zone`, Durchschnittsbewertung auf zwei Stellen, Minuten samt erneutem Sehen, Zahl der erneuten Male), die fünf meistgesehenen Genres mit Durchschnittsbewertung als ersten Blick auf den Geschmack (bis das Geschmacksprofil aus Meilenstein 6 da ist), die fünf zuletzt gesehenen Filme, die sechs neuesten Filme der Watchlist, die sechs zuletzt erhaltenen Abzeichen und die sechs zuletzt gewonnenen Freunde (Anzahlen als Konstanten in `ProfileService`, weil sie nur die Anzeige betreffen). Wie bei einem öffentlichen Steam-Profil sieht jede angemeldete Person jedes Profil; Gäste bekommen `401`, die E-Mail-Adresse steht nie darin. Einstellungen zur Sichtbarkeit folgen später. Der Abruf verleiht wie `GET /api/me/badges` schon erreichte Abzeichen. Die Bio (`users.bio`, höchstens 300 Zeichen, getrimmt) kommt in `PUT /api/me` dazu; ohne `bio` bleibt sie, wie sie ist, damit ältere Clients sie nicht löschen. Freundschaften (`friendships`) beginnen als Anfrage (`PENDING`) und gelten nach dem Annehmen für beide (`ACCEPTED`); je Paar gibt es nur eine Zeile, egal wer gefragt hat. `POST /api/me/friends` mit einem Nutzernamen fragt an oder nimmt eine Anfrage der anderen Person an, `DELETE /api/me/friends/{userId}` beendet die Freundschaft, lehnt ab oder zieht zurück. Die Beziehung aus Sicht der angemeldeten Person steht im Profil (`SELF`, `NONE`, `REQUEST_SENT`, `REQUEST_RECEIVED`, `FRIENDS`). Kommentare (`profile_comments`, 1–500 Zeichen, getrimmt) schreiben wie bei Steam nur Freunde und die Person selbst (`403` „Nur Freunde können auf diesem Profil kommentieren.“); lesen darf jede angemeldete Person, löschen darf, wer den Kommentar geschrieben hat oder wem das Profil gehört (`deletable`). Konto löschen entfernt Freundschaften und Kommentare per `on delete cascade` (`V18__profil_freunde_kommentare.sql`).
- **Geschmacksprofil zuerst aus der Filmliste:** Auf Wunsch des Teams entsteht das Geschmacksprofil schon vor dem Onboarding aus den Einträgen. Für die Bewertung gilt der Standardwert `(Sterne − 3) / 2`; für die übrigen Einträge gab es keine Vorgabe, deshalb zählen gesehen ohne Bewertung `+0,3`, jedes erneute Sehen `+0,25` (höchstens 4), Watchlist `+0,5` und abgebrochen `−0,5` (`moviesrus.taste.*`). Merkmale eines Films sind Genres, Jahrzehnt, die ersten 10 Stichwörter, Regie und die 3 Hauptrollen, je mit Gewicht 1; sie kommen ohne TMDB-Aufruf aus dem Filmzwischenspeicher (`CatalogService.movieFeatures`). Die Halbwertszeit von 180 Tagen rechnet ab dem Gesehen-Datum, sonst ab dem Tag des Eintragens. `GET /api/me/taste-profile` berechnet das Profil bei jedem Abruf neu und speichert es in `taste_profiles` (`V19__geschmacksprofil.sql`, Gewichte als JSON je Art und Schlüssel), damit Vorschläge und Gruppen es später lesen können; Konto löschen entfernt es per `on delete cascade`. Die Antwort zeigt je Art die stärksten Merkmale (10 Genres und Jahrzehnte, 10 Stichwörter, je 6 Personen) mit Gewicht und `affinity` (Anteil am stärksten Merkmal, −1 bis 1). Das Profil ist privat; andere sehen auf der Profilseite weiter nur die meistgesehenen Genres. Swipes, Duelle und Trailer-Signale kommen mit ihren Funktionen dazu.
- **Claude-Code-Team aus Rollen:** Auf Wunsch des Teams arbeitet Claude Code als Team aus festen Rollen in `.claude/agents/`, in Backend und Frontend mit denselben Dateien: `projektkoordinator` (einzige Ansprechperson, verteilt und prüft, Bericht alle 5 Minuten, solange etwas läuft), `software-architekt`, `ui-ux-experte`, `backend-entwickler`, `frontend-entwickler`, `qualitaetssicherung`, `code-reviewer`, `sicherheit-datenschutz`, `devops-ci` und `technische-redaktion`. Gestartet wird mit `claude --agent projektkoordinator`; als Standard in `.claude/settings.json` steht er bewusst nicht, damit andere Sitzungen normal beginnen. Ein Feature gilt erst als fertig, wenn es in allen fünf Testarten geprüft ist: UI/UX (Bedienung mit Tastatur, Handy bis Fernseher, beide Designs, beide Sprachen), Stabilität (Fehler, Abbrüche, Gleichzeitigkeit, Live-Test gegen das echte Backend), Qualität (alle Prüfbefehle, KONVENTIONEN), Logik (jede Regel und jeder Grenzfall mit genauen Zahlen) und Technik (REST-Statuscodes, Flyway, Vertrag zwischen OpenAPI und `schema.d.ts`). Die Qualitätssicherung führt dafür je Repository eine Testmatrix in `docs/teststrategie.md`.
