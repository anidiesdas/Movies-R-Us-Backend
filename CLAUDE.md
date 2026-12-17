# CLAUDE.md – Movies "R" Us Backend

Anweisungen für Claude und alle, die an diesem Repository arbeiten. Diese Datei hält fest, **was** entschieden ist, **in welcher Reihenfolge** gebaut wird und **welche Standardwerte** gelten. Was die Funktionen tun, steht in der `README.md`.

## Projekt in einem Satz

Movies "R" Us ist ein sozialer Film-Tracker mit Gruppen (Studienprojekt „Komponentenbasierte Entwicklung“, HTW Berlin, WS 2026/27, Gruppe 8). Dieses Repository ist das Quarkus-Backend; das Frontend liegt in `anidiesdas/movies-r-us-frontend`.

## Quellen und Vorrang

Bei Widersprüchen gilt die erste Quelle in dieser Liste:

1. **Diese `CLAUDE.md`**: Entscheidungen, Reihenfolge, Standardwerte
2. **`README.md`**: Funktionen, Module, Endpunkte, Konfiguration, Technik
3. **Die Projektidee** (Google Doc, bereits abgegeben): nur Hintergrund, wird **nicht** mehr geändert

Bekannte Abweichungen der Projektidee, die bewusst so aufgelöst sind:

| Projektidee | Gilt |
|---|---|
| Build mit Gradle | **Maven** mit Wrapper (`./mvnw`) |
| Teilweise andere oder fehlende Endpunkte | Die Tabelle „REST-API“ in der `README.md` |
| Kein Paketname | **`de.htw.kbe`** (wie `groupId` in der `pom.xml`) |

## Feste Entscheidungen

Nicht neu diskutieren, sondern so umsetzen:

- **Technik:** Java 21, Quarkus 3 (Version aus der `pom.xml`), Maven, PostgreSQL, Flyway, SmallRye JWT, Hibernate ORM mit Panache.
- **Pakete:** Jedes Modul ist ein Unterpaket von `de.htw.kbe`, z. B. `de.htw.kbe.entry`. Aufbau je Modul: `Resource`, `Service`, `Repository`, `Entity`, DTOs.
- **Beispielcode:** `GreetingResource`, `MyEntity`, `MyLivenessCheck`, ihre Tests und `import.sql` stammen vom Quarkus-Generator und werden in Meilenstein 0 entfernt.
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
- **Bewusst nicht umgesetzt:** „Second Screen“ (App begleitet den Film während des Schauens) und ein Erkunden- bzw. Expeditionsmodus für die Geschmackslandkarte.
- **Sprache:** Code, Bezeichner und Commit-Typen auf Englisch; Dokumentation, Fehlermeldungen an Nutzer und Commit-Beschreibungen auf Deutsch.
- **Geheimnisse:** API-Schlüssel und Passwörter nie committen, nie in Logs ausgeben, nur über Umgebungsvariablen (`.env`, GitHub Secrets).

## Umsetzungsreihenfolge

Jeder Meilenstein ist ein eigener Branch (`feature/<kurzname>`) und Pull Request. Ein Meilenstein ist fertig, wenn `./mvnw verify` grün ist, die neuen Endpunkte in Swagger UI erscheinen, Tests die genannten Fälle abdecken und die README-Tabelle „REST-API“ stimmt.

| # | Inhalt | Fertig, wenn |
|---|---|---|
| 0 | Grundgerüst: Beispielcode entfernen, Paketstruktur, `common` (ExceptionMapper, Fehler-JSON), `.env.example`, Checkstyle, `docker-compose.yml`, CI-Workflow, Flyway `V1` | CI läuft grün; `/q/health` und `/q/swagger-ui` erreichbar |
| 1 | `auth`, `user` | Registrieren, Login, JWT, `/api/me` lesen und ändern; ohne Token `401` |
| 2 | `movie` | Suche, Details, Filmreihen, Trailer, Anbieter für alle Länder; Cache; WireMock-Tests ohne echten Schlüssel |
| 3 | `entry` | CRUD; nur eigene Einträge; CSV-Import für alle drei Formate mit Beispieldateien in `src/test/resources`; Export; Scan-Zuordnung |
| 4 | `group` und Basis-`stats` | Gruppen, Beitritt per Code, Rollen, Gruppenfilme, Vorschläge, Wertungsmodus; eigene und Gruppenstatistiken |
| 5 | `discovery` I | Swipe-Karten (auch Filmreihen), Swipes, Geschmacksprofil, Vorschläge mit Stimmung, Duelle und Rangliste |
| 6 | `discovery` II | Trailer-Feed mit Signalen, Gruppenvorschläge für alle, Gruppen-Match per SSE |
| 7 | Räume und `gamification` | Räume mit Code, Beitritt, Aktionen, SSE-Stream; Poster-Quiz im Raum; Abzeichen; Challenges |
| 8 | `stats` erweitert | Geschmackslandkarte (Person und Gruppe), Geschmacks-Match, Rückblicke per Scheduler |
| 9 | `event` | Filmabende, Zusagen, `.ics`, Kalender-Abo, manuelle Verfügbarkeit, Google- und Microsoft-Anbindung, `free-slots` |
| 10 | optional: `ai`, `notification` | Abschaltbar; ohne Schlüssel startet die Anwendung trotzdem |

## Datenmodell (grob)

Tabellennamen im Plural, Schlüssel `id` als `bigint` oder `uuid`, Zeitstempel `created_at`. Die Feinheiten entscheidet der jeweilige Meilenstein.

| Tabelle | Wichtige Felder |
|---|---|
| `users` | `email` (eindeutig), `password_hash`, `display_name`, `country` (ISO, Standard `DE`), `streaming_services` (Liste von TMDB-Provider-IDs) |
| `entries` | `user_id`, `tmdb_id`, `status` (`WATCHED`, `WATCHLIST`, `DROPPED`), `rating` (0,5–5), `watched_on`, `tags`; eindeutig je `user_id` + `tmdb_id` |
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

**Geschmacksprofil**

- Swipe rechts `+1,0`, links `−1,0`, hoch `+1,5`, runter `−0,3`; bei Filmreihen gilt der Wert für jeden Teil.
- Bewertung im Tracker (0,5–5 Sterne): Beitrag `(Sterne − 3) / 2`.
- Duell: Gewinner `+0,2`, Verlierer `−0,1`.
- Trailer-Feed: mehr als 70 % angesehen `+0,3`, nach weniger als 3 Sekunden übersprungen `−0,2`, gemerkt `+1,0`.
- Ältere Signale verlieren an Gewicht (Halbwertszeit 180 Tage).
- Erwartete Wertung eines Films: Skalarprodukt aus Profilgewichten und Filmmerkmalen, auf 0–1 normiert.

**Onboarding**

- 30 Karten, davon etwa 5 Filmreihen; abbrechen ist jederzeit möglich.
- Kandidaten aus TMDB `popular` und `top_rated`, verteilt über Genres und Jahrzehnte; als Nächstes kommt die Karte aus dem Genre oder Jahrzehnt mit den wenigsten Signalen.

**Vorschläge**

- Stimmungen: `leicht` (Komödie, Animation, Familie, unter 110 Minuten), `spannend` (Thriller, Action, Krimi), `gruselig` (Horror, Mystery), `romantisch` (Liebesfilm, Drama), `nachdenklich` (Drama, Dokumentarfilm, Geschichte), `episch` (Abenteuer, Fantasy, Science-Fiction, ab 140 Minuten).
- Gruppenvorschläge: Schwelle `0,6`. Fairness-Bonus `+0,1` je Filmabend, bei dem ein Mitglied zurückgesteckt hat (seine erwartete Wertung lag unter `0,7`), aus den letzten drei Abenden, höchstens `+0,3`.
- Gruppen-Match: Stapel aus 20 Gruppenvorschlägen; ein Match ist ein Film, den alle Anwesenden nach rechts gewischt haben.

**Duelle:** Elo mit Startwert 1500 und K-Faktor 32.

**Räume (Großbild-Modus)**

- Code mit 6 Zeichen aus `A–Z` ohne `I` und `O` und `2–9`.
- Ablauf nach 30 Minuten ohne Aktivität, höchstens 20 Teilnehmende.
- Der QR-Code zeigt auf `APP_PUBLIC_URL/join/{code}`.

**Poster-Quiz:** 10 Runden zu je 20 Sekunden, 6 Schärfestufen. Punkte: `1000 × verbleibende Zeit / 20 s`, falsche Antworten 0. Es kommen nur Filme vor, die mindestens ein Mitglied eingetragen hat.

**Abzeichen (erste Liste):** Erster Film; 10, 50, 100 und 500 Filme; Filme aus sechs Jahrzehnten; zehn Genres; Marathon (drei Filme an einem Tag); Onboarding abgeschlossen; erster Filmabend; erster Quizsieg; Filmreihe komplett.

**Challenge-Vorlagen:** ein Film je Jahrzehnt (1950er bis 2020er); Genre-Monat (fünf Filme eines Genres); Filmreihe komplett; X Filme in einem Monat.

**Geschmacks-Match:** `0,7 × Kosinus-Ähnlichkeit der Profile + 0,3 × Übereinstimmung bei gemeinsam bewerteten Filmen` (Letzteres erst ab drei gemeinsamen Filmen, sonst nur der erste Teil).

**Rückblicke:** Monatsrückblick am 1. jedes Monats um 03:00 Uhr, Jahresrückblick am 1. Januar; Zeitzone `Europe/Berlin`.

**Gemeinsame Termine:** Betrachtet werden die nächsten 21 Tage. Ein Abend ist frei, wenn zwischen 19 und 23 Uhr kein Termin liegt. Sortiert nach Anzahl freier Mitglieder, dann nach Datum.

**CSV-Import**

- **Letterboxd** (`diary.csv`, `ratings.csv`, `watchlist.csv`): Spalten `Name`, `Year`, `Rating` (0,5–5), `Watched Date`; Zuordnung über TMDB-Suche mit Titel und Jahr.
- **IMDb** (`ratings.csv`, Watchlist-Export): Spalten `Const` (IMDb-ID), `Your Rating` (1–10, geteilt durch 2), `Title`, `Year`; Zuordnung über TMDB `/find/{imdb_id}`.
- **Netflix** (`NetflixViewingHistory.csv`): Spalten `Title`, `Date`; Zeilen mit Staffel- oder Folgenangabe (Serien) werden übersprungen.
- Treffer unter 80 % Sicherheit gehen zur Bestätigung an das Frontend.
- **Export:** `tmdb_id`, `title`, `year`, `status`, `rating`, `watched_on`, `tags`.

**Zwischenspeicher:** Filmdetails 7 Tage, Streaming-Anbieter 24 Stunden, Suchergebnisse 1 Stunde.

## Arbeitsweise

- Vor jedem Commit `./mvnw verify`.
- Commits im Format Conventional Commits, z. B. `feat(entry): CSV-Import für Letterboxd`.
- Neue oder geänderte Endpunkte: README-Tabelle „REST-API“ im selben Pull Request anpassen und das Frontend-Repository darauf hinweisen.
- Externe Dienste in Tests immer mit WireMock simulieren; Tests brauchen weder Internet noch echte Schlüssel.
- Wenn etwas hier und in der README fehlt: eine vernünftige, kleine Lösung wählen, sie unten unter „Entscheidungen während der Umsetzung“ eintragen und weitermachen.

## Stand

Nach jedem abgeschlossenen Meilenstein hier abhaken.

- [ ] 0 Grundgerüst
- [ ] 1 `auth`, `user`
- [ ] 2 `movie`
- [ ] 3 `entry`
- [ ] 4 `group`, Basis-`stats`
- [ ] 5 `discovery` I
- [ ] 6 `discovery` II
- [ ] 7 Räume, `gamification`
- [ ] 8 `stats` erweitert
- [ ] 9 `event`
- [ ] 10 optional: `ai`, `notification`

## Entscheidungen während der Umsetzung

_Noch keine._
