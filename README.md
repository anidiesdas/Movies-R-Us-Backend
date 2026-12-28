# Movies "R" Us – Backend

REST-API für den sozialen Film-Tracker mit Gruppen, gebaut mit **Quarkus**. Das Backend ist in fachliche Module aufgeteilt. Es verwaltet Nutzer, Filmlisten und Gruppen, lernt den Filmgeschmack jeder Person, berechnet Statistiken und Vorschläge, steuert Live-Sitzungen wie Gruppen-Match und Poster-Quiz und bindet externe Dienste an (TMDB, Kalender, optional Gemini).

> Das Frontend liegt in einem eigenen Repository: **movies-r-us-frontend**. Die OpenAPI-Spezifikation dieses Backends ist der gemeinsame Vertrag zwischen beiden Repositories.

## Funktionen im Überblick

Alle Funktionen sind Pflicht, außer **KI-Funktionen** und **Benachrichtigungen** (optional). Die Tabelle zeigt, welches Modul eine Funktion im Backend umsetzt. Details stehen weiter unten unter [Funktionen im Detail](#funktionen-im-detail).

| Funktion | Modul | Kurz erklärt |
|---|---|---|
| Registrierung und Login | `auth`, `user` | Konto mit eindeutigem @-Nutzernamen anlegen, Passwort sicher gespeichert (BCrypt), JWT mit Refresh-Token, Profil und eigene Streamingdienste |
| Onboarding-Swipe | `discovery` | Filmgeschmack in wenigen Minuten per Swipe erfassen, auch ganze Filmreihen |
| Mitlernendes Geschmacksprofil | `discovery` | Swipes, Bewertungen, „Dies oder das“ und Trailer-Feed schärfen das Profil laufend, ohne KI |
| Minispiele | `discovery` | „Dies oder das“: zwei zufällige gesehene Filme, einen wählen, daraus entsteht eine persönliche Rangliste; oder eigene Tierlists bauen |
| Filmsuche | `catalog` | Filme, Filmreihen und Details über TMDB |
| Streaming-Anbieter | `catalog` | Wo ein Film läuft, in Deutschland und weltweit; Filter auf eigene Dienste |
| Persönlicher Tracker | `entry` | Filme mit Status, Bewertung, Datum und Tags |
| Import und Export | `entry` | Letterboxd, IMDb, Netflix (CSV) übernehmen; Export als CSV |
| Regal- und Plakat-Scan | `entry` | Erkannte Titel aus einem Foto den richtigen Filmen zuordnen |
| Eigene Statistiken und Gruppenstatistiken | `stats` | Genres, Bewertungen, Laufzeit, Verlauf; Wertungsmodus pro Gruppe |
| Geschmackslandkarte | `stats` | Daten für die animierte Karte, pro Person und pro Gruppe |
| Geschmacks-Match | `stats` | Übereinstimmung zwischen Mitgliedern in Prozent, Geschmackszwilling |
| Rückblicke | `stats` | Monats- und Jahresrückblick pro Person und Gruppe |
| Was schauen wir als Nächstes? | `discovery` | Vorschläge allein, Gruppen-Match live, Glücksrad, Stimmungs-Picker |
| Trailer-Feed | `discovery` | Senkrechter Trailer-Feed; Wischen und Ansehdauer fließen ins Profil |
| Gruppenvorschläge für alle | `discovery` | Nur Filme, die jedes Mitglied wirklich schauen würde |
| Großbild-Modus | `discovery`, `gamification` | Räume mit Code und QR-Code, Handys als Fernbedienung, Live-Updates per SSE |
| Gruppen | `group` | Gründen, per Code beitreten, Rollen, Gruppenfilme, Filme vorschlagen |
| Gruppen-Challenges | `gamification` | Gemeinsame Ziele mit Fortschritt |
| Poster-Quiz | `gamification` | Film am unscharfen Poster erraten, live in der Gruppe |
| Abzeichen | `gamification` | Für Meilensteine, z. B. Filme aus sechs Jahrzehnten |
| Level, Avatar und Spielfeld | `gamification` | Eigener Avatar; Erfahrungspunkte und Level schalten Cosmetics frei; der Fortschritt ist ein Spielfeld mit den Highlights der eigenen Film-Timeline |
| Filmabende planen | `event` | Termin, Ort und Film; Zu- und Absagen |
| Gemeinsame Termine finden | `event` | Kalender verbinden (nur frei/belegt), besten Abend vorschlagen, `.ics`-Export |
| KI-Funktionen (optional) | `ai` | Wünsche als Freitext, Begründungen zu Vorschlägen |
| Benachrichtigungen (optional) | `notification` | In-App per Server-Sent Events und Web Push |

## Module

| Modul | Aufgabe |
|---|---|
| `auth` | Registrierung, Login, JWT und Refresh-Tokens, Passwort-Hashing mit BCrypt, Sperre nach Fehlversuchen |
| `user` | Profil, Einstellungen, eigene Streamingdienste, Land, Passwort ändern, Konto löschen |
| `catalog` | Filmsuche, Filmdetails, Filmreihen, Trailer und Streaming-Anbieter weltweit über die TMDB-API (REST Client), mit Zwischenspeicher |
| `entry` | Persönlicher Tracker (Status, Bewertung, Datum, Tags), Import und Export, Scan-Zuordnung |
| `group` | Gruppen, Einladungscodes, Rollen, Gruppenfilme, Filmvorschläge der Mitglieder, Wertungsmodus |
| `stats` | Statistiken pro Person und Gruppe, Geschmackslandkarte, Geschmacks-Match, Rückblicke |
| `discovery` | Onboarding-Swipe, Geschmacksprofil, Minispiele, Trailer-Feed, Vorschläge, Gruppenvorschläge, Gruppen-Match, Räume für den Großbild-Modus |
| `gamification` | Erfahrungspunkte, Level, Spielfeld und Timeline, Avatar und Cosmetics, Abzeichen, Gruppen-Challenges, Poster-Quiz |
| `event` | Filmabende, Zu- und Absagen, Verfügbarkeiten, Kalender-Anbindung, `.ics`-Export |
| `ai` (optional) | Freitext-Wünsche und Begründungen über die Gemini API |
| `notification` (optional) | In-App-Nachrichten per Server-Sent Events und Web Push |

## Technologien

| Bereich | Technologie |
|---|---|
| Sprache und Framework | Java 21, Quarkus 3 |
| REST | Quarkus REST mit Jackson |
| Live-Updates | Server-Sent Events (Quarkus REST, Mutiny `Multi`) |
| Persistenz | Hibernate ORM mit Panache, PostgreSQL |
| Migrationen | Flyway (`quarkus-flyway`) |
| Sicherheit | SmallRye JWT, BCrypt |
| Validierung | Hibernate Validator (Bean Validation) |
| Externe APIs | Quarkus REST Client (TMDB, Google Calendar API, Microsoft Graph, Gemini) |
| Kalender-Login | Quarkus OIDC Client bzw. OAuth 2.0 (Google, Microsoft) |
| CSV | Apache Commons CSV (Import und Export) |
| Zwischenspeicher | Quarkus Cache (`quarkus-cache`, Caffeine mit Laufzeit und Obergrenze je Cache) |
| Geplante Aufgaben | Quarkus Scheduler (Rückblicke, Challenge-Fortschritt) |
| API-Dokumentation | SmallRye OpenAPI, Swagger UI |
| Betrieb | SmallRye Health |
| Build | Maven (Wrapper im Repository) |
| Tests | JUnit 5, `@QuarkusTest`, REST Assured, Mockito, Testcontainers (Dev Services), WireMock, JaCoCo |
| Code-Qualität | Checkstyle (`checkstyle.xml`), EditorConfig (`.editorconfig`) |
| Auslieferung | Docker, Docker Compose, GitHub Actions |

## Voraussetzungen

- JDK 21
- Docker: Quarkus startet damit im Dev-Modus und in Tests automatisch eine PostgreSQL (Dev Services)
- Ein TMDB-Zugang (kostenlos): Lesezugriffs-Token (v4) oder API-Schlüssel (v3), beides unter <https://www.themoviedb.org/settings/api>
- Für die Kalender-Anbindung: je eine OAuth-App bei Google Cloud und Microsoft Entra (kostenlos); ohne sie funktioniert nur die manuelle Eingabe freier Abende
- Optional: ein Gemini-API-Schlüssel aus Google AI Studio (kostenloses Kontingent)
- Optional: die Quarkus CLI

## Schnellstart

```bash
git clone https://github.com/anidiesdas/movies-r-us-backend.git
cd movies-r-us-backend
cp .env.example .env          # TMDB_API_TOKEN eintragen
./mvnw quarkus:dev
```

Docker muss laufen, sonst kann Quarkus keine Datenbank starten. Im Dev-Modus erzeugt SmallRye JWT beim Start ein Schlüsselpaar im Speicher; nach einem Neustart sind alte Tokens ungültig und man meldet sich neu an. Die Schlüssel aus `keys/` braucht nur der Produktivbetrieb. In der `.env.example` sind JDBC-URL und Schlüsselpfade deshalb auskommentiert; im Dev-Modus genügt `TMDB_API_TOKEN`.

**Unter Windows (PowerShell):** `Copy-Item .env.example .env` statt `cp`, danach `TMDB_API_TOKEN` im Editor eintragen. Die `.env` nicht mit `echo … > .env` anlegen, Windows PowerShell 5.1 schreibt sie sonst als UTF-16 und Quarkus liest sie nicht. `&&` gibt es erst ab PowerShell 7, Befehle also einzeln ausführen. Alle Dateien werden dank `.gitattributes` mit LF ausgecheckt, wie Checkstyle es verlangt. Wer vor dieser Datei geklont hat, holt die Zeilenenden einmal neu:

```powershell
git rm -r --cached -q .
git reset --hard
```

Zusammen mit dem Frontend (zweites Terminal, Repository `movies-r-us-frontend`):

```bash
npm ci
npm run dev
```

Danach `http://localhost:5173` öffnen, ein Konto anlegen und loslegen. Der Vite-Dev-Server leitet `/api` an `http://localhost:8080` weiter.

Die API läuft danach unter `http://localhost:8080`. Im Dev-Modus gilt:

- **Live Reload:** Codeänderungen sind beim nächsten Aufruf aktiv, ohne Neustart.
- **Dev Services:** Ist keine Datenbank konfiguriert, startet Quarkus selbst eine PostgreSQL in Docker.
- **Flyway** spielt beim Start alle Migrationen ein.
- **Dev UI** unter `http://localhost:8080/q/dev-ui`.
- Mit `r` in der Konsole laufen die Tests kontinuierlich mit (Continuous Testing).

Alles zusammen im Container starten:

```bash
./mvnw package
docker compose up --build
```

## Konfiguration

Die Werte stehen in `src/main/resources/application.properties` und werden über Umgebungsvariablen überschrieben (lokal über `.env`, in der CI über GitHub Secrets). Für Dev und Test gibt es eigene Profile (`%dev.`, `%test.`).

| Variable | Beispiel | Beschreibung |
|---|---|---|
| `QUARKUS_DATASOURCE_JDBC_URL` | `jdbc:postgresql://db:5432/moviesrus` | JDBC-URL, nur im Produktivbetrieb; gesetzt schaltet sie auch im Dev-Modus die Dev Services ab |
| `QUARKUS_DATASOURCE_USERNAME` | `moviesrus` | Datenbanknutzer |
| `QUARKUS_DATASOURCE_PASSWORD` | – | Datenbankpasswort |
| `SMALLRYE_JWT_SIGN_KEY_LOCATION` | `keys/private.pem` | Privater Schlüssel zum Signieren der Tokens, nur im Produktivbetrieb |
| `MP_JWT_VERIFY_PUBLICKEY_LOCATION` | `keys/public.pem` | Öffentlicher Schlüssel zum Prüfen der Tokens, nur im Produktivbetrieb |
| `MP_JWT_VERIFY_ISSUER` | `movies-r-us` | Aussteller der Tokens |
| `TMDB_API_TOKEN` | – | Lesezugriffs-Token (v4, wird als Bearer-Header gesendet) oder API-Schlüssel (v3, wird als `api_key` angehängt); die Art wird automatisch erkannt |
| `TMDB_DEFAULT_REGION` | `DE` | Land für Streaming-Anbieter, wenn das Profil keins angibt |
| `GOOGLE_CALENDAR_CLIENT_ID` | – | OAuth-Client für Google Calendar (Free/Busy) |
| `GOOGLE_CALENDAR_CLIENT_SECRET` | – | Geheimnis des Google-OAuth-Clients |
| `MS_GRAPH_CLIENT_ID` | – | OAuth-Client für Microsoft Graph (Outlook-Kalender) |
| `MS_GRAPH_CLIENT_SECRET` | – | Geheimnis des Microsoft-OAuth-Clients |
| `CALENDAR_TOKEN_ENCRYPTION_KEY` | – | Schlüssel, mit dem Kalender-Tokens verschlüsselt gespeichert werden |
| `APP_PUBLIC_URL` | `http://localhost:5173` | Öffentliche Adresse des Frontends, z. B. für QR-Codes und OAuth-Rückleitung |
| `JWT_ACCESS_TOKEN_MINUTES` | `60` | Gültigkeit des JWT |
| `JWT_REFRESH_TOKEN_DAYS` | `14` | Gültigkeit des Refresh-Tokens |
| `GEMINI_API_KEY` | – | Optional; ohne Schlüssel ist das KI-Modul deaktiviert |
| `QUARKUS_HTTP_CORS_ORIGINS` | `http://localhost:5173` | Erlaubte Herkunft des Frontends; ohne Angabe gilt `APP_PUBLIC_URL` |

Schlüsselpaar für JWT erzeugen:

```bash
mkdir -p keys
openssl genrsa -out keys/private.pem 2048
openssl rsa -in keys/private.pem -pubout -out keys/public.pem
```

`.env` und `keys/` stehen in `.gitignore`. Schlüssel und Passwörter werden **nie** committet; `.env.example` enthält nur Platzhalter.

## Maven-Befehle

| Befehl | Zweck |
|---|---|
| `./mvnw quarkus:dev` | Dev-Modus mit Live Reload und Dev Services |
| `./mvnw test` | Alle Tests ausführen |
| `./mvnw verify` | Tests, Checkstyle, EditorConfig, PMD, SpotBugs, ArchUnit und Abdeckung (JaCoCo, mindestens 70 %) |
| `./mvnw package` | Anwendung bauen nach `target/quarkus-app` |
| `./mvnw package -Dquarkus.native.enabled=true` | Optional: natives Image mit GraalVM |

## Projektstruktur

```text
src/main/java/de/htw/kbe/
├── auth/            Resource, Service, Token-Erzeugung
├── user/            Profil, eigene Streamingdienste, Land
├── catalog/         TMDB-REST-Client, Filmreihen, Trailer, Anbieter, Caching
├── entry/           Tracker, CSV-Import und -Export, Scan-Zuordnung
├── group/           Gruppen, Mitgliedschaften, Gruppenfilme, Vorschläge, Wertungsmodus
├── stats/           Statistiken, Geschmackslandkarte, Geschmacks-Match, Rückblicke
├── discovery/       Swipes, Geschmacksprofil, Minispiele, Trailer-Feed, Vorschläge, Match, Räume
├── gamification/    Level, Spielfeld, Avatar, Cosmetics, Abzeichen, Challenges, Quiz
├── event/           Filmabende, Verfügbarkeiten, Kalender-Clients, ICS
├── ai/              optional, Gemini-REST-Client
├── notification/    optional
└── common/          Fehlerbehandlung (ExceptionMapper), Konfiguration, SSE-Hilfen
src/main/resources/
├── application.properties
└── db/migration/    Flyway-Skripte
src/main/docker/     Dockerfiles (von Quarkus erzeugt)
src/test/java/...    Tests je Modul
```

Jedes Modul ist gleich aufgebaut, mit einem Unterpaket je Schicht: `resource` (REST-Endpunkte), `service` (Fachlogik, CDI-Bean), `repository` (Panache), `entity`, `dto` und bei Bedarf `client` (REST-Client für externe Dienste), z. B. `de.htw.kbe.catalog.client.TmdbClient`. Module sprechen nur über ihre Services oder über CDI-Events miteinander, nicht über fremde Repositories. Beispiel: Speichert `entry` einen neuen Eintrag, feuert es ein `EntryChangedEvent`; `discovery` aktualisiert daraufhin das Geschmacksprofil, `gamification` prüft Abzeichen und Challenges.

## Datenbank und Flyway

Das Schema wird ausschließlich über Flyway-Migrationen verwaltet. Hibernate erzeugt kein Schema selbst; `quarkus.flyway.migrate-at-start=true` spielt die Skripte beim Start ein.

```text
src/main/resources/db/migration/
├── V1__konten.sql                   users, refresh_tokens                                  (umgesetzt)
├── V2__katalog_und_eintraege.sql    movies, genres, keywords, movie_genres, movie_keywords,
│                                    entries                                                (umgesetzt)
├── V3__gruppen.sql                  groups, group_members, group_movies,
│                                    group_movie_proposals                                  (umgesetzt)
├── V4__eintraege_mit_zeitpunkt.sql  entries: watched_at mit Uhrzeit (von V6 zurückgenommen)  (umgesetzt)
├── V5__erfahrungspunkte.sql         xp_events                                              (umgesetzt)
├── V6__eintraege_nur_datum.sql      entries: watched_on nur mit Datum                      (umgesetzt)
├── V7__avatar_und_cosmetics.sql     avatars, cosmetics mit Starter-Set                     (umgesetzt)
├── V8__nutzernamen.sql              users: eindeutiger username statt display_name         (umgesetzt)
├── V9__abzeichen.sql                badges                                                (umgesetzt)
├── V10__cosmetics_fuer_abzeichen.sql cosmetics.unlock_badge, ein Teil je Abzeichen         (umgesetzt)
├── V11__avatar_ebenen.sql           Avatar in 16 Ebenen, eine Figur in fünf Hautfarben       (umgesetzt)
├── V12__verwaltung.sql              milestones, cosmetic_images, cosmetics mit Namen         (umgesetzt)
├── V13__hintergruende_und_frisuren.sql Studio-Hintergründe und Frisuren in fünf Farben     (umgesetzt)
├── V14__haare_hinten.sql            Haare hinten und Mittelscheitel                          (umgesetzt)
├── V15__avatar_2d_mit_farben.sql    avatars: skin_tone, hair_color, eye_color; Teile ohne Farbvarianten (umgesetzt)
├── V16__meilensteine_aus_dem_sheet.sql milestones: hidden, Voraussetzung; groups.founded_by (umgesetzt)
├── V17__bewertung_in_punkten.sql    entries: rating 0 bis 10 Punkte statt Sterne         (umgesetzt)
├── V18__cosmetics_ohne_meilensteine.sql cosmetics: Verbindung zu Meilensteinen gelöst      (umgesetzt)
├── V19__meilenstein_bilder.sql      milestone_images                                         (umgesetzt)
├── V20__abzeichen_anpinnen.sql      badges: pin_position                                     (umgesetzt)
├── V21__abzeichen_ohne_xp.sql       xp_events: Punkte für Abzeichen entfernt                  (umgesetzt)
├── V22__muender_und_augenbrauen.sql zehn Münder, Augenbrauen, Hellbraun, Feinjustierung      (umgesetzt)
├── V23__frisuren_des_teams.sql      fünfzehn Frisuren des Design-Teams                       (umgesetzt)
├── V24__kopfbedeckungen_des_teams.sql vier Kopfbedeckungen, vorerst gesperrt                 (umgesetzt)
├── V25__outfits_und_schuhe_des_teams.sql Outfits und Schuhe mit einem Teil je Farbe          (umgesetzt)
├── V26__gespeicherte_outfits.sql    avatar_looks: gespeicherte Outfits je Person             (umgesetzt)
├── V27__glatze_ohne_haare_hinten.sql Frisur freiwillig, Haare hinten aus, Nasen kleiner      (umgesetzt)
├── V28__neue_avatar_teile_und_frisurfilter.sql Frisurmerkmale, Brillen einstellen, Frisuren,
│                                    Hintergründe, Brillen, Hand-Items und Schuhe             (umgesetzt)
├── V29__high_tops_entfernt.sql      High-Tops gelöscht, Träger bekommen weiße Sneaker        (umgesetzt)
├── V30__xp_fuer_meilensteine.sql   xp_events: Punkte für erreichte Meilensteine              (umgesetzt)
├── V31__abzeichen_kategorien.sql   badge_categories; milestones gehören zu einer Kategorie   (umgesetzt)
├── V32__kaffee_statt_boombox_und_bubble_tea.sql  Boombox und Bubble Tea gelöscht, Kaffeebecher neu  (umgesetzt)
├── V33__elf_neue_hintergruende.sql             elf Hintergründe des Teams     (umgesetzt)
├── V34__status_abgebrochen_entfernt.sql   entries: abgebrochene Einträge auf die Watchlist     (umgesetzt)
├── V35__haustiere_farbvarianten_und_aufgeraeumte_ebenen.sql Haustiere, Kopfbedeckungen in
│                                    Farben, Studio-Hintergründe, Ebenen aufgeräumt          (umgesetzt)
├── V36__vorname_nachname_geburtsdatum.sql  users: Vor- und Nachname, Geburtsdatum   (umgesetzt)
├── V37__mehrere_avatare.sql         avatars: mehrere je Person, einer aktiv; avatar_looks entfällt (umgesetzt)
├── V38__geschmacksprofil.sql        taste_profiles                                           (umgesetzt)
├── V…__discovery.sql                swipes, movie_comparisons, movie_ranks, tier_lists, trailer_signals, match_sessions
├── V…__gamification.sql             user_cosmetics, timeline_highlights, challenges, quiz_results
├── V…__statistiken.sql              recaps
└── V…__events_und_kalender.sql      events, event_rsvps, availabilities, calendar_connections, calendar_feed_tokens
```

`V1` bis `V38` gibt es bereits; die übrigen folgen mit den jeweiligen Modulen und bekommen dann die nächste freie Nummer. Tabellen, Spalten, Schlüssel und Regeln beschreibt [`docs/datenbank.md`](docs/datenbank.md) mit einem ER-Diagramm.

Regeln:

- Eine Schemaänderung ist immer ein **neues** Skript mit der nächsten Versionsnummer.
- Bereits eingespielte Skripte werden nie nachträglich geändert.
- Migrationen laufen beim Start automatisch, auch in der CI und in den Tests mit Dev Services.

**Im Code nie Hosts, Schlüssel oder Grenzwerte selbst lesen.** Alle eigenen Werte unter `moviesrus.*` stehen in der Schnittstelle `de.htw.kbe.common.config.MoviesRusConfig` (`@ConfigMapping`). Eine Klasse lässt sie sich per Konstruktor übergeben:

```java
public InviteService(MoviesRusConfig config) {
    this.inviteBaseUrl = config.publicUrl() + "/invite/";
}
```

Hosts externer Dienste stehen nur als `quarkus.rest-client.<name>.url` in `application.properties`; der REST-Client nennt nur den `configKey` (z. B. `@RegisterRestClient(configKey = "tmdb")`).

### Verbindung zum Frontend

- Das Frontend ruft immer `/api/...` auf. Der Vite-Dev-Server (`npm run dev`) und nginx im Container leiten das an `http://localhost:8080` bzw. `BACKEND_URL` weiter. Für den Browser ist es dieselbe Adresse, CORS ist dafür nicht nötig.
- Ruft das Frontend das Backend direkt auf (andere Adresse), muss sie in `APP_PUBLIC_URL` bzw. `QUARKUS_HTTP_CORS_ORIGINS` stehen; alle anderen Herkünfte bekommen `403`.
- `GET /api/status` (ohne Anmeldung) zeigt, ob die Verbindung steht. Das Frontend zeigt das Ergebnis in der Fußzeile.

## REST-API

Die Dokumentation erzeugt SmallRye OpenAPI automatisch aus den Resources:

- Swagger UI: `http://localhost:8080/q/swagger-ui`
- OpenAPI-Spezifikation: `http://localhost:8080/q/openapi`
- Health-Check: `http://localhost:8080/q/health`
- Status für das Frontend: `http://localhost:8080/api/status`

Endpunkte je Modul. Umgesetzt sind bisher `auth`, `user`, `catalog` und `group` (ohne Vorschläge); der Katalog (alle `catalog`-Endpunkte), Registrieren, Anmelden, Erneuern, Abmelden und `/api/status` sind ohne Anmeldung erreichbar; alle anderen Endpunkte brauchen ein JWT im Header `Authorization: Bearer …`. Ohne JWT, mit ungültigem JWT oder mit dem JWT eines gelöschten Kontos antworten sie mit `401`.

| Modul | Methode | Pfad | Zweck |
|---|---|---|---|
| auth | `POST` | `/api/auth/register` | Konto anlegen: E-Mail, Passwort, Nutzername, Vor- und Nachname, Geburtsdatum (mindestens 16 Jahre) |
| auth | `POST` | `/api/auth/login` | Anmelden, JWT und Refresh-Token erhalten |
| auth | `POST` | `/api/auth/refresh` | Neues JWT mit dem Refresh-Token |
| auth | `POST` | `/api/auth/logout?all=` | Refresh-Token ungültig machen; mit `all=true` auf allen Geräten, aber nur mit einem noch gültigen Token (sonst `204` ohne Wirkung) |
| user | `GET`, `PUT` | `/api/me` | Profil: Nutzername, Land, eigene Streamingdienste, Vor- und Nachname, Geburtsdatum; `PUT` ersetzt alle Felder |
| user | `GET` | `/api/users/username-available?username=` | Prüfen, ob ein Nutzername frei ist (öffentlich, für die Registrierung) |
| user | `GET` | `/api/users/search?q=` | Andere Personen nach Nutzernamen suchen (mit oder ohne `@`); bis zu 20 Treffer, Namen mit diesem Anfang zuerst; nur angemeldet, ohne E-Mail |
| user | `PUT` | `/api/me/password` | Passwort ändern (bisheriges und neues Passwort höchstens 128 Zeichen) |
| user | `DELETE` | `/api/me` | Konto und alle eigenen Daten löschen |
| catalog | `GET` | `/api/movies/search?q=&page=` | Filme suchen (TMDB); unter 2 Zeichen leere Seite ohne TMDB-Aufruf |
| catalog | `GET` | `/api/people/search?q=&page=` | Schauspielerinnen, Regie und andere Personen suchen (TMDB) mit bis zu drei bekannten Filmen; unter 2 Zeichen leere Seite |
| catalog | `GET` | `/api/movies/lists/{list}` | Startseiten-Listen: `trending`, `popular`, `top-rated`, `upcoming`, `now-playing` |
| catalog | `GET` | `/api/movies/{tmdbId}` | Filmdetails mit Genres, Regie, Besetzung, Trailern, Altersfreigabe und Filmreihe |
| catalog | `GET` | `/api/movies/{tmdbId}/providers?country=` | Streaming-Anbieter eines Landes (ohne `country` das Standardland) und Liste aller Länder mit Angebot |
| catalog | `GET` | `/api/movies/{tmdbId}/videos` | Trailer (YouTube-Schlüssel) |
| catalog | `GET` | `/api/collections/{id}` | Filmreihe mit allen Teilen |
| catalog | `GET` | `/api/providers?country=` | Alle Streamingdienste eines Landes, z. B. für die Auswahl im Profil |
| entry | `GET` | `/api/me/entries?status=&tmdbId=&page=&size=` | Eigene Einträge, neueste zuerst; mit `tmdbId` höchstens einer (zeigt in den Filmdetails, ob der Film schon in der Liste ist) |
| entry | `POST` | `/api/me/entries` | Film eintragen (gesehen mit Datum oder Watchlist); schon vorhanden `409` |
| entry | `GET`, `PUT`, `DELETE` | `/api/me/entries/{id}` | Eintrag lesen, ändern (mit `version`, sonst `409`) oder löschen; fremde Einträge `404` |
| entry | `POST` | `/api/me/entries/{id}/rewatch` | Film nochmal gesehen: `rewatchCount` + 1 und 3 XP, `watchedOn` wird das letzte Schauen (mit `version`); nur bei `WATCHED` |
| entry | `POST` | `/api/me/import?source=letterboxd\|imdb\|netflix` | CSV-Datei importieren |
| entry | `GET` | `/api/me/export` | Eigene Daten als CSV |
| entry | `POST` | `/api/me/scan` | Erkannte Texte aus einem Foto Filmen zuordnen |
| group | `GET`, `POST` | `/api/groups` | Eigene Gruppen lesen, Gruppe anlegen |
| group | `GET` | `/api/groups/{id}` | Gruppe mit Mitgliedern (nur für Mitglieder, sonst `404`) |
| group | `POST` | `/api/groups/join` | Per Einladungscode beitreten |
| group | `DELETE` | `/api/groups/{id}/members/{userId}` | Mitglied entfernen oder selbst austreten |
| group | `PUT` | `/api/groups/{id}/settings` | Wertungsmodus setzen (nur Admin) |
| group | `GET`, `POST` | `/api/groups/{id}/movies` | Gruppenfilme lesen, hinzufügen (Admin) |
| group | `DELETE` | `/api/groups/{id}/movies/{tmdbId}` | Gruppenfilm entfernen (Admin) |
| group | `POST` | `/api/groups/{id}/proposals` | Film vorschlagen (Mitglied); bis Meilenstein 5 `501` |
| group | `PUT` | `/api/groups/{id}/proposals/{proposalId}` | Vorschlag annehmen oder ablehnen (Admin) |
| stats | `GET` | `/api/me/stats` | Eigene Statistiken |
| stats | `GET` | `/api/me/taste-map` | Daten der eigenen Geschmackslandkarte |
| stats | `GET` | `/api/me/recap?period=2026-11` | Monats- oder Jahresrückblick |
| stats | `GET` | `/api/groups/{id}/stats` | Gruppenstatistiken |
| stats | `GET` | `/api/groups/{id}/taste-map` | Geschmackslandkarte der Gruppe |
| stats | `GET` | `/api/groups/{id}/taste-match` | Geschmacks-Match zwischen Mitgliedern |
| discovery | `GET` | `/api/me/taste-profile` | Eigenes Geschmacksprofil aus der Filmliste: stärkste Genres, Jahrzehnte, Stichwörter, Regie und Hauptrollen (nur für die Person selbst) |
| discovery | `GET` | `/api/discovery/cards` | Nächste Swipe-Karten (Film oder Filmreihe) |
| discovery | `POST` | `/api/discovery/swipes` | Swipe speichern |
| discovery | `GET`, `POST` | `/api/me/comparisons` | „Dies oder das“: zwei zufällige gesehene Filme holen, Wahl speichern |
| discovery | `GET` | `/api/me/ranking` | Persönliche Rangliste aus „Dies oder das“ |
| discovery | `GET`, `POST` | `/api/me/tier-lists` | Eigene Tierlists anzeigen, neue anlegen |
| discovery | `GET`, `PUT`, `DELETE` | `/api/me/tier-lists/{id}` | Tierlist öffnen, speichern, löschen |
| discovery | `GET` | `/api/discovery/suggestions?mood=` | Vorschläge, optional nach Stimmung |
| discovery | `GET` | `/api/discovery/trailer-feed` | Nächste Trailer für den Feed |
| discovery | `POST` | `/api/discovery/trailer-feed/signals` | Ansehdauer, Überspringen, Merken |
| discovery | `GET` | `/api/groups/{id}/suggestions` | Gruppenvorschläge für alle |
| discovery | `POST` | `/api/groups/{id}/match-sessions` | Gruppen-Match starten |
| discovery | `POST` | `/api/rooms` | Raum für den Großbild-Modus öffnen (Code und QR-Link) |
| discovery | `POST` | `/api/rooms/{code}/join` | Raum per Code, QR-Code oder Knopf beitreten |
| discovery | `POST` | `/api/rooms/{code}/actions` | Eingabe vom Handy (Swipe, Antwort) |
| discovery | `GET` | `/api/rooms/{code}/stream` | Live-Zustand des Raums (SSE) |
| gamification | `GET` | `/api/me/progress` | Erfahrungspunkte, Level, Welt und Feld auf dem Spielfeld |
| gamification | `GET` | `/api/me/timeline` | Highlights der eigenen Film-Timeline mit Feld auf dem Spielfeld |
| gamification | `GET`, `PUT` | `/api/me/avatar` | Aktiven Avatar (Profilbild) lesen und zusammenstellen, ohne Avatar den ersten: Teile je Ebene, Hautfarbe (`skinTone`, `SKIN_1`–`SKIN_6`), Haarfarbe (`hairColor`), Augenfarbe (`eyeColor`) und Regler für Augen, Augenbrauen, Nase, Mund und Brille (`face`) |
| gamification | `GET`, `POST` | `/api/me/avatars` | Alle eigenen Avatare lesen (älteste zuerst, mit `id` und `active`) und einen neuen speichern (`201` mit `Location`); der neue wird das Profilbild; höchstens 20 (`409`) |
| gamification | `PUT` | `/api/me/avatars/{id}` | Einen eigenen Avatar ändern; er wird das Profilbild (fremde und unbekannte `404`) |
| gamification | `POST` | `/api/me/avatars/{id}/activate` | Einen eigenen Avatar ohne Änderung zum Profilbild machen |
| gamification | `DELETE` | `/api/me/avatars/{id}`, `/api/me/avatars?ids=` | Einen oder mehrere eigene Avatare löschen (`204`); alle oder keiner: leere Auswahl `400`, fremde oder unbekannte `404`, der aktive `409` |
| gamification | `GET` | `/api/cosmetics` | Alle eingeschalteten Cosmetics nach Ebene und Reihenfolge, mit Namen, Bildpfad (`imageUrl`), Meilenstein (`milestone`), Feinjustierung (`placement`), Frisurmerkmalen (`hair`) und Freischaltstatus für die angemeldete Person |
| gamification | `GET` | `/api/cosmetics/{key}/image` | Hochgeladenes Bild eines Cosmetics (WebP oder PNG), öffentlich, mit `ETag` |
| gamification | `GET` | `/api/me/badges` | Alle eingeschalteten Abzeichen in der Reihenfolge des Google Sheets mit Namen, Voraussetzung (`descriptionDe`, `descriptionEn`), Regel, Ziel, Fortschritt und Avatar-Teilen als Belohnung (`rewards`) und hochgeladenem Icon (`imageUrl`, sonst `null`) und Platz im Profil (`pinPosition`, 1 bis 3, sonst `null`); versteckte (`hidden`) erst, wenn man sie erreicht hat; erreichte Meilensteine werden dabei verliehen |
| gamification | `GET` | `/api/me/badges/categories` | Kategorien der Abzeichen mit Namen in der Reihenfolge der Anzeige (`categories`) und Anzahl der versteckten Abzeichen (`hiddenTotal`), ohne deren Namen und Voraussetzungen |
| gamification | `PUT` | `/api/me/badges/pins` | Bis zu drei erreichte Abzeichen im Profil anpinnen (`keys` in der gewünschten Reihenfolge, ersetzt die bisherige Auswahl); Antwort wie `GET /api/me/badges` |
| gamification | `GET` | `/api/milestones/{key}/image` | Hochgeladenes Icon eines Meilensteins (WebP oder PNG), öffentlich, mit `ETag` |
| admin | `POST` | `/api/admin/auth/login` | Zur Verwaltung anmelden (Zugang aus `ADMIN_EMAIL` und `ADMIN_PASSWORD_HASH`), JWT mit der Rolle `admin` |
| admin | `GET`, `POST` | `/api/admin/milestones` | Meilensteine lesen (auch ausgeschaltete) und anlegen |
| admin | `PUT`, `DELETE` | `/api/admin/milestones/{key}` | Meilenstein ändern: Namen, Voraussetzung, Kategorie, an oder aus (Regel und Zielwert nur, wenn er nicht aus dem Google Sheet kommt); löschen nur, solange ihn niemand erreicht hat und kein Teil an ihm hängt |
| admin | `GET`, `POST` | `/api/admin/badge-categories` | Kategorien der Abzeichen lesen (auch leere, mit Anzahl der Meilensteine) und anlegen; den Schlüssel bildet das Backend aus dem englischen Namen |
| admin | `PUT`, `DELETE` | `/api/admin/badge-categories/{key}` | Kategorie umbenennen; löschen nur, wenn kein Meilenstein mehr darin ist (sonst `409`) |
| admin | `PUT` | `/api/admin/badge-categories/order` | Reihenfolge aller Kategorien setzen |
| admin | `PUT` | `/api/admin/milestones/order` | Reihenfolge aller Meilensteine setzen |
| admin | `PUT`, `DELETE` | `/api/admin/milestones/{key}/image` | Icon hochladen oder austauschen (WebP oder PNG, höchstens 2 MB) oder entfernen |
| admin | `GET`, `POST` | `/api/admin/cosmetics` | Cosmetics lesen (auch ausgeschaltete) und anlegen |
| admin | `PUT` | `/api/admin/cosmetics/{key}` | Cosmetic ändern, an- oder ausschalten, mit einem Meilenstein verbinden, im Gesicht, an Frisur oder Kopfbedeckung feinjustieren (`placement`), Frisurmerkmale setzen (`hair`) |
| admin | `PUT` | `/api/admin/cosmetics/order` | Reihenfolge der Teile einer Ebene setzen |
| admin | `PUT`, `DELETE` | `/api/admin/cosmetics/{key}/image` | Bild hochladen (WebP oder PNG, höchstens 2 MB) oder entfernen |
| gamification | `GET`, `POST` | `/api/groups/{id}/challenges` | Challenges lesen und anlegen |
| gamification | `POST` | `/api/groups/{id}/quiz` | Poster-Quiz starten (läuft in einem Raum) |
| event | `GET`, `POST` | `/api/groups/{id}/events` | Filmabende lesen und ankündigen |
| event | `PUT` | `/api/events/{id}/rsvp` | Zu- oder Absage für sich selbst |
| event | `GET` | `/api/events/{id}/ics` | Filmabend als Kalenderdatei |
| event | `PUT` | `/api/me/availability` | Freie Abende manuell eintragen |
| event | `POST` | `/api/me/calendar/connect/{provider}` | Google oder Microsoft verbinden (OAuth) |
| event | `DELETE` | `/api/me/calendar/{provider}` | Kalender-Verbindung trennen |
| event | `GET` | `/api/me/calendar.ics?token=` | Abonnierbarer Kalender mit allen zugesagten Filmabenden |
| event | `GET` | `/api/groups/{id}/free-slots` | Abende, an denen alle oder die meisten frei sind |
| ai (optional) | `POST` | `/api/ai/wish` | Wunsch als Freitext, z. B. „was Leichtes unter 2 Stunden“ |
| ai (optional) | `GET` | `/api/ai/explain/{tmdbId}` | Begründung zu einem Vorschlag |
| notification (optional) | `GET` | `/api/me/notifications/stream` | In-App-Nachrichten (SSE) |
| notification (optional) | `POST` | `/api/me/push-subscriptions` | Web-Push-Abo speichern |

Fehler werden über `ExceptionMapper` einheitlich als JSON zurückgegeben (Status, Meldung, betroffene Felder).

## Funktionen im Detail

### Konto und Sicherheit

- **Passwörter** werden nie im Klartext gespeichert, sondern mit **BCrypt** (Kostenfaktor 12) gehasht. Mindestlänge 10 Zeichen.
- **E-Mail-Adressen** werden klein geschrieben gespeichert und sind eindeutig.
- **Anmeldung:** Login liefert ein kurzlebiges **JWT** (RS256, 60 Minuten) und ein **Refresh-Token** (14 Tage). Das Refresh-Token wird nur als Hash gespeichert und bei jeder Erneuerung ausgetauscht; Logout macht es ungültig.
- **Schutz vor Raten:** Nach 5 Fehlversuchen ist das Konto 15 Minuten gesperrt. Fehlermeldungen verraten nicht, ob es eine E-Mail-Adresse gibt.
- **Kalender-Tokens** werden mit AES-GCM verschlüsselt gespeichert (`CALENDAR_TOKEN_ENCRYPTION_KEY`).
- **Transport:** außerhalb der Entwicklung nur über HTTPS (nginx).
- **Stammdaten:** Vor- und Nachname und Geburtsdatum sind bei der Registrierung Pflicht. Das Geburtsdatum darf nicht in der Zukunft und nicht vor 1900 liegen, und man muss mindestens 16 Jahre alt sein (`moviesrus.auth.min-age`). Andere Personen sehen diese Daten nie; Suche und Mitgliederlisten liefern nur den Nutzernamen.
- **Konto löschen** entfernt alle personenbezogenen Daten: Stammdaten, Einträge, Swipes, Profil, Avatar, Mitgliedschaften und Kalender-Verbindungen.

### Onboarding-Swipe und Geschmacksprofil

Neue Nutzer bekommen Karten mit bekannten Filmen aus vielen Genres und Jahrzehnten. Eine Karte kann auch eine ganze **Filmreihe** sein (TMDB-Collection, im Frontend mit drei Postern); ein Swipe gilt dann für alle Teile. Gemeint ist die genaue Reihe, z. B. nur die Avengers-Filme und nicht das ganze MCU. Filmreihen gibt es nur hier; eine ganze Reihe auf einmal als gesehen markieren lässt sich bewusst nicht.

| Geste | Bedeutung | Wirkung auf das Profil |
|---|---|---|
| rechts | gefällt | positiv, Film gilt als gesehen |
| links | gefällt nicht | negativ, Film gilt als gesehen |
| hoch | auf die Watchlist | stark positiv, Film ungesehen |
| runter | kein Interesse | leicht negativ, Film wird nicht mehr vorgeschlagen |

Das **Geschmacksprofil** besteht aus Gewichten für Genres, Jahrzehnte, Stichwörter, Regie und Besetzung. Jede Aktion verändert diese Gewichte: Swipes, Bewertungen im Tracker, „Dies oder das“, die Watchlist und Signale aus dem Trailer-Feed. Neuere Aktionen zählen stärker als alte. Das Profil wird ohne KI berechnet und ist privat.

Schon jetzt entsteht es aus der **Filmliste** (`GET /api/me/taste-profile`): Eine Bewertung zählt `(Punkte − 5) / 5`, also 10 Punkte `+1,0`, 5 Punkte nichts und 0 Punkte `−1,0`; ein gesehener Film ohne Bewertung `+0,3`, jedes erneute Sehen `+0,25` mehr (höchstens viermal) und ein Film auf der Watchlist `+0,5`. Abgebrochene Filme zählen nicht, weil die App keinen Abbruch trackt. Der Beitrag gilt für jedes Merkmal des Films: Genres, Jahrzehnt, die ersten zehn Stichwörter, Regie und die drei Hauptrollen. Nach 180 Tagen zählt ein Eintrag nur noch halb (Gesehen-Datum, sonst Tag des Eintragens). Die Antwort nennt je Art die stärksten Merkmale (je 10 Genres, Jahrzehnte und Stichwörter, je 6 Personen), vom stärksten „mag“ bis zum stärksten „mag nicht“, mit Gewicht und Anteil am stärksten Merkmal (`affinity`, −1 bis 1), dazu in `basedOn`, wie viele Einträge eingeflossen sind. Swipes, „Dies oder das“ und der Trailer-Feed kommen mit ihren Funktionen dazu.

Damit das Onboarding kurz bleibt, wählt `discovery` die nächsten Karten so, dass sie möglichst viel Neues über die Person verraten (Genres und Jahrzehnte, zu denen noch wenig bekannt ist).

### Minispiele

Extras zum Spaß, kein Standard-Bewertungsweg und ohne XP.

**Dies oder das:** Die App zeigt zwei zufällige gesehene Filme, die Person wählt den besseren. Aus den Ergebnissen entsteht mit einem Elo-ähnlichen Verfahren eine persönliche Rangliste (`/api/me/ranking`). Die Wahl fließt zusätzlich ins Geschmacksprofil.

**Tierlist:** Wer lieber selbst sortiert, ordnet gesehene Filme in die Stufen S, A, B, C und D ein. Man kann mehrere Listen anlegen, z. B. nur für Horrorfilme.

### Streaming-Anbieter weltweit

TMDB liefert mit einem Aufruf die Anbieter (Flatrate, Leihen, Kaufen) für alle Länder. `catalog` speichert die Antwort zwischen und filtert nach Land. So sieht man auch auf Reisen, wo ein Film läuft. Vorschläge lassen sich auf die eigenen Dienste aus dem Profil beschränken. Die Anbieterdaten stammen von **JustWatch** und müssen im Frontend mit Quellenangabe angezeigt werden.

### Import und Export

`POST /api/me/import` nimmt CSV-Exporte aus **Letterboxd**, **IMDb** (Bewertungen, Watchlist) und **Netflix** (Verlauf) an. Jede Zeile wird per Titel und Jahr über TMDB einem Film zugeordnet; unsichere Treffer kommen als Liste zurück, damit die Person sie bestätigt. `GET /api/me/export` liefert alle eigenen Einträge als CSV.

### Regal- und Plakat-Scan

Die Texterkennung läuft im Browser (Tesseract.js). Das Frontend schickt nur die erkannten Textzeilen an `POST /api/me/scan`. Das Backend sucht dazu passende Filme bei TMDB und gibt Kandidaten mit Trefferwahrscheinlichkeit zurück; eingetragen wird erst nach einem Tipp der Person. Mit Gemini-Schlüssel kann die Zuordnung optional verbessert werden.

### Statistiken, Geschmackslandkarte und Rückblicke

- **Statistiken:** Genres, Bewertungen, Laufzeit und Verlauf pro Person und pro Gruppe. Für Gruppen gilt der Wertungsmodus (siehe unten).
- **Geschmackslandkarte:** `taste-map` liefert pro Genre die Anzahl gesehener Filme, die Durchschnittsbewertung und die Filme selbst mit einem Typ für die Darstellung (z. B. Horror → Spukhaus). Das Frontend zeichnet daraus die animierte Karte mit Klängen.
- **Geschmacks-Match:** Ähnlichkeit der Profile zweier Mitglieder in Prozent (Kosinus-Ähnlichkeit der Gewichte plus Übereinstimmung bei gemeinsam bewerteten Filmen). Das Mitglied mit dem höchsten Wert ist der **Geschmackszwilling**.
- **Rückblicke:** Der Scheduler erstellt am Monats- und Jahresende Rückblicke (meistgesehenes Genre, Lieblingsfilm, Stunden, neue Abzeichen). Das Frontend macht daraus teilbare Karten.

### Was schauen wir als Nächstes?

- **Allein:** Vorschläge passend zum Profil, optional nach Stimmung (`mood=leicht|spannend|gruselig|...`, abgebildet auf Genres und Laufzeit) und gefiltert auf eigene Dienste.
- **Glücksrad:** Das Frontend dreht über eine Kandidatenliste aus Watchlist oder Gruppenfilmen.
- **Gruppen-Match:** Alle Mitglieder swipen live denselben Stapel. Sobald alle einen Film nach rechts gewischt haben, meldet der Server per SSE einen **Match**.

### Gruppenvorschläge für alle

Keine Durchschnittswerte, sondern nur Filme, die **jedes** Mitglied laut Profil wirklich schauen würde:

1. Kandidaten sammeln, die noch niemand in der Gruppe gesehen hat (optional nur auf gemeinsamen Diensten verfügbar).
2. Für jedes Mitglied eine erwartete Wertung berechnen.
3. Einen Film nur behalten, wenn **alle** über einer Schwelle liegen.
4. Nach dem **niedrigsten** Einzelwert sortieren, nicht nach dem Durchschnitt.
5. Wer bei den letzten Filmabenden zurückstecken musste, bekommt beim nächsten Mal mehr Gewicht.

### Großbild-Modus

Ein Laptop oder Fernseher zeigt Gruppen-Match oder Poster-Quiz groß an; alle steuern mit dem eigenen Handy (Prinzip wie bei Kahoot).

1. Der große Bildschirm öffnet einen **Raum** (`POST /api/rooms`) und erhält einen kurzen Code und einen Link für den QR-Code.
2. Handys treten per Code oder QR-Code bei. Gruppenmitglieder sehen den offenen Raum in der App und treten direkt **per Knopf** bei.
3. Eingaben schicken die Handys per REST (`/actions`), den aktuellen Zustand bekommen Bildschirm und Handys per **SSE** (`/stream`).
4. Räume leben nur im Speicher und laufen nach Inaktivität ab.

### Gamification

- **Meilensteine und Abzeichen:** Ein Meilenstein ist eine Regel mit Zielwert, z. B. „100 Filme gesehen“ oder „Level 5 erreicht“. Er wird bei jedem neuen Eintrag geprüft. Mit Namen und Gruppe ist er ein Abzeichen und bringt einmalig 25 XP, versteckte 50; für erreichte Level gibt es nichts. Jeder Meilenstein kann Avatar-Teile freischalten. Verbunden ist bisher keiner, das macht das Team später in der Verwaltung.
- **Meilensteine aus dem Google Sheet:** Titel, Voraussetzung, Hidden und Reihenfolge der Meilensteine legt das Team in einem Google Sheet fest. Der letzte Stand liegt als `src/main/resources/gamification/meilensteine.csv` im Projekt, die Regeln dazu in `meilenstein-regeln.csv`; die Anwendung braucht also weder Internet noch einen Google-Zugang. So kommt ein neuer Stand in die App: im Sheet „Datei → Herunterladen → CSV“ wählen, `meilensteine.csv` ersetzen und die Anwendung neu starten. Titel, Hidden und Reihenfolge lassen sich frei ändern; steht bei Hidden nichts, ist der Meilenstein ausgeschaltet. Eine neue oder geänderte Voraussetzung braucht zuerst eine Zeile in `meilenstein-regeln.csv` (bei eigenen Regeln auch eine in `SpecialRules`); fehlt sie, schlägt `MilestoneSheetTest` fehl und nennt die Voraussetzung.
- **Verwaltung:** Unter `/api/admin` pflegt das Team Meilensteine, Abzeichen und Cosmetics: anlegen, ändern, verbinden, an- und ausschalten, sortieren und Bilder hochladen. Der Zugang kommt aus `ADMIN_EMAIL` und `ADMIN_PASSWORD_HASH`; ohne diese Werte ist die Verwaltung abgeschaltet.
- **Gruppen-Challenges:** Gemeinsame Ziele, z. B. „ein Film je Jahrzehnt“. Der Fortschritt wird aus den Einträgen der Mitglieder berechnet.
- **Poster-Quiz:** Der Server wählt Filme, die die Gruppe kennt, und gibt das Poster schrittweise schärfer frei. Wer zuerst richtig rät, bekommt die meisten Punkte. Läuft in einem Raum, also auch im Großbild-Modus.

### Level, Avatar und Spielfeld

Fortschritt soll sich wie ein Spiel anfühlen, ohne Druck und ohne Käufe.

- **Erfahrungspunkte (XP):** Fast jede Aktion bringt Punkte, z. B. Film eintragen, bewerten, im Onboarding den ersten Avatar erstellen (25 XP) und das Onboarding abschließen, Swipes und Quiz gewinnen, Meilensteine erreichen (25 XP, versteckte 50, für Level keine). Minispiele, Import, Trailer-Feed, Filmabende und Challenges bringen keine Punkte. Jede Gutschrift ist ein Eintrag in `xp_events` mit Quelle; dieselbe Quelle zählt nur einmal. Wer einen Eintrag löscht, verliert dessen Punkte wieder. Tageslimits verhindern Punktesammeln durch Massen-Swipes.
- **Level:** Aus der XP-Summe ergibt sich das Level. Jeder Aufstieg kostet 3 % mehr XP als der vorige; alle 100 Schwellenwerte stehen in [`docs/level.md`](docs/level.md).
- **Spielfeld:** Jedes Level ist ein Feld auf einem Spielbrett, das die Person entlangläuft. Alle 10 Level beginnt eine neue **Welt** (z. B. Kinosaal, Autokino, Filmstudio, Festival). Jedes fünfte Feld ist ein Belohnungsfeld.
- **Timeline-Highlights:** Besondere Momente werden als Markierung an dem Feld gespeichert, auf dem die Person gerade stand, z. B. der erste Film, der 100. Film, ein neues Abzeichen, der erste Filmabend oder ein Rückblick. So zeigt das Spielfeld gleichzeitig die eigene Film-Geschichte.
- **Avatar:** Jede Person stellt sich einen Avatar in 17 Ebenen zusammen, von hinten nach vorne: Hintergrund, Aura, Haare hinten, Körper, Nase, Augen, Mund, Augenbrauen, Frisur, Gesichts-Accessoire, Kleidung, Hand-Item, Schuhe, Kopfbedeckung, Haustier, Rahmen und Status-Bubble. Aura, Rahmen und Status-Bubble haben derzeit keine Teile, Haare hinten und Gegenstände in der Hand sind ausgeschaltet. Der Avatar ist im 2D-Stil gezeichnet (dicke schwarze Linien). Der Körper ist eine einheitliche Figur; Hautfarbe (sechs Stufen), Haarfarbe (neun Farben) und Augenfarbe (neun Farben) wählt man getrennt, und die App färbt Körper, Nase, Hände, Frisur, Augenbrauen und Iris damit ein. Jedes Teil gibt es deshalb nur einmal, nicht je Farbe. Augen und Augenbrauen gibt es in zehn Formen, Münder in neun, Frisuren in zwanzig, Nasen in fünf. Frisuren sind nach Haarlänge sortiert (kurze zuerst) und lassen sich nach Länge (kurz, mittel, lang), Struktur (glatt, wellig, Locken) und Form (offen, hochgesteckt) filtern. Brillen (neun Formen) lassen sich wie Nase und Mund in Größe und Höhe einstellen. Kopfbedeckungen (Basecap, Mütze, Fischerhut, Kopfhörer, Krone) gibt es fertig gefärbt in je fünf Farben, vorerst alle im Starter-Set; ihre Seltenheit reicht von gewöhnlich (Basecap, Fischerhut) über selten (Mütze, Kopfhörer) bis legendär (Krone). Fünf Haustiere stehen ganz vorne, und das Studio mit Raster gibt es als Hintergrund in sechs Farben. Outfits (T-Shirt mit Jeans-Shorts, auch mit Logo, Kleid, Pulli mit Jeans, Anzug, Bienenkostüm) gibt es in mehreren Farben, ebenso Schuhe (Boots, Lederschuhe, Slip-ons; dazu weiße und schwarze Sneaker, schwarze Canvas-Sneaker und Plüschschuhe zum Bienenkostüm); jede Farbe ist ein eigenes Teil und lässt sich einzeln freischalten. Die Kleidung liegt über Frisur und Brille, lange Haare fallen also dahinter, und die Schuhe liegen über der Kleidung. Wie bei Spielfiguren lassen sich Größe, Höhe und Abstand von Augen und Augenbrauen und Größe und Höhe von Nase, Mund und Brille unabhängig voneinander in drei Stufen einstellen. Pflicht sind Hintergrund, Körper, Gesicht, Mund und Kleidung, alles andere ist freiwillig; ohne Frisur hat der Avatar eine Glatze. Jede Person kann bis zu 20 Avatare speichern; der aktive ist ihr Profilbild, und wer einen speichert, macht ihn zum aktiven. Erfahrungspunkte gehören zum Konto, nicht zu einem Avatar. Jeder Avatar hat eine ID, damit spätere Funktionen wie „Dies oder das“ einen davon wählen können. Gespeichert werden nur die Auswahl als JSON und die Farben für Haut, Haare und Augen; gezeichnet und gefärbt wird im Frontend. Erlaubt sind das Starter-Set und freigeschaltete Teile; gesperrte Teile lassen sich nicht speichern.
- **Cosmetics:** Zusätzliche Teile werden später durch Meilensteine (z. B. Level oder Abzeichen) und Challenges freigeschaltet. Das Backend prüft beim Speichern, dass nur freigeschaltete Teile verwendet werden. Ein Starter-Set ist von Anfang an frei; Teile, die noch mit keinem Meilenstein verbunden sind, bleiben gesperrt.
- **Sichtbarkeit:** Avatar und Level sehen auch die Mitglieder der eigenen Gruppen, z. B. in der Mitgliederliste, im Gruppen-Match und im Großbild-Modus. XP-Details und Timeline bleiben privat.

### Filmabende und gemeinsame Termine

- **Filmabende:** Termin, Ort und Film ankündigen; jede Person sagt nur für sich selbst zu oder ab.
- **Kalender verbinden:** Per OAuth mit Google Calendar oder Microsoft Graph (Outlook). Abgefragt wird nur, **wann** jemand belegt ist (Google `freeBusy`, Microsoft `getSchedule`); Titel, Orte und Teilnehmende von Terminen werden nicht gelesen oder gespeichert. Tokens liegen verschlüsselt in der Datenbank und lassen sich jederzeit trennen.
- **Ohne Kalender:** Freie Abende werden manuell eingetragen (`/api/me/availability`).
- **Besten Abend finden:** `free-slots` legt die Verfügbarkeiten aller Mitglieder übereinander und schlägt die Abende vor, an denen alle oder die meisten frei sind.
- **Zurück in den Kalender:** Jeden Filmabend gibt es als `.ics`-Datei; zusätzlich gibt es einen abonnierbaren Kalender-Link mit allen zugesagten Filmabenden.

## Rechtekonzept

- Der Katalog (Suche, Listen, Details, Trailer, Anbieter, Filmreihen) ist öffentlich (`@PermitAll`), damit man die Seite wie bei TMDB oder IMDb auch ohne Konto nutzen kann. Alle Endpunkte mit eigenen Daten oder Gruppen verlangen ein gültiges JWT (`@Authenticated` bzw. `@RolesAllowed`).
- Nutzer sehen und ändern nur ihre eigenen Einträge.
- In Gruppen gibt es die Rollen **Admin** und **Mitglied**. Nur Admins verwalten Mitglieder, nehmen Filmvorschläge an und setzen den Wertungsmodus; das prüft der Group-Service.
- Swipes, Minispiele und das Geschmacksprofil sind privat. Gruppen sehen nur den Geschmacks-Match in Prozent.
- Avatar und Level sind für Mitglieder der eigenen Gruppen sichtbar; Timeline und Erfahrungspunkte bleiben privat.
- Aus verbundenen Kalendern sehen andere Mitglieder nur „frei“ oder „belegt“, nie die Termine selbst.
- Zusagen zu Filmabenden gibt jede Person nur für sich selbst ab.
- Gruppenstatistiken, Challenges, Quiz und Räume sind nur für Mitglieder sichtbar; Gäste können einem Raum per Code beitreten, sehen aber keine Gruppendaten.

## Gruppenstatistiken und Wertungsmodus

Die Einträge jeder Person fließen automatisch in alle Gruppen ein, in denen sie Mitglied ist. Der Admin einer Gruppe legt fest, was gewertet wird:

- **Alle Filme:** alle Einträge aller Mitglieder
- **Nur Gruppenfilme:** nur Einträge zu Filmen, die der Gruppe hinzugefügt wurden

## Tests

- **JUnit 5 mit `@QuarkusTest`:** startet die Anwendung für Integrationstests; REST Assured ruft die Endpunkte auf.
- **Mockito:** Services isoliert testen, in Quarkus-Tests Beans mit `@InjectMock` ersetzen.
- **Testcontainers über Dev Services:** Tests laufen automatisch gegen eine echte PostgreSQL im Container.
- **WireMock:** simuliert TMDB, Google Calendar, Microsoft Graph und Gemini, damit Tests ohne Internet und ohne Schlüssel laufen.
- **Fachlogik:** eigene Unit-Tests für Erfahrungspunkte (keine doppelten Gutschriften), Level-Schwellen, Geschmacksprofil, Gruppenvorschläge, Geschmacks-Match, Elo-Rangliste, freie Termine und CSV-Import mit Beispieldateien.
- **SSE:** Tests für Räume prüfen, dass alle Teilnehmenden denselben Zustand erhalten.
- **JaCoCo:** misst die Testabdeckung (`quarkus-jacoco`).

## Code-Qualität

Checkstyle (`checkstyle.xml`) und EditorConfig (`.editorconfig`) prüfen den Code bei `./mvnw verify` und in jeder Pull-Request-Pipeline. Ein eigener Workflow prüft, dass Pull-Request-Titel Conventional Commits folgen. Die Regeln dahinter erklärt [KONVENTIONEN.md](KONVENTIONEN.md).

## CI/CD

Die GitHub-Actions-Pipeline (`.github/workflows/ci.yml`) läuft bei jedem Push und Pull Request:

1. JDK 21 einrichten, Maven-Cache laden
2. `./mvnw verify` (Checkstyle und Tests mit Dev Services)
3. Abdeckungsbericht mit JaCoCo
4. `./mvnw package`
5. Docker-Image bauen

Alle Workflows haben auf oberster Ebene nur Leserechte (`contents: read`, `pr-title.yml` `pull-requests: read`); ein Job, der mehr braucht, erweitert die Rechte selbst. Fremde Actions sind per Commit-SHA gebunden, die Version steht als Kommentar dahinter (`actions/checkout@<sha> # v7.0.1`). Dependabot (`github-actions`, monatlich) aktualisiert SHA und Kommentar gemeinsam; actionlint kommt als Release-Archiv mit fester Version und SHA-256-Prüfsumme (`sha256sum --check`) und wird von Hand aktualisiert.

## Docker

```bash
./mvnw package
docker build -f src/main/docker/Dockerfile.jvm -t movies-r-us-backend .
docker run --env-file .env -p 8080:8080 movies-r-us-backend
```

`docker-compose.yml` startet PostgreSQL und das Backend gemeinsam. Für die komplette Anwendung kann das Frontend-Image als weiterer Dienst ergänzt werden. Hinter nginx muss für die SSE-Endpunkte das Puffern ausgeschaltet sein (`proxy_buffering off;`).

## Mitarbeit

Alle Regeln zu Benennung, Code-Stil, REST, Datenbank, Tests und Git stehen in **[KONVENTIONEN.md](KONVENTIONEN.md)**. Checkstyle und EditorConfig prüfen sie bei `./mvnw verify` und in der CI. Kurz:

- Branches: `feature/m<nr>-<kurzname>`, `fix/<kurzname>`, `docs/<kurzname>`
- Commits und Pull-Request-Titel im Format Conventional Commits, z. B. `feat(group): Wertungsmodus`
- Änderungen nur per Pull Request mit mindestens einem Review und grüner CI
- Änderungen an der API zuerst in der OpenAPI-Spezifikation sichtbar machen und mit dem Frontend abstimmen
- Umsetzungsreihenfolge und Standardwerte: [CLAUDE.md](CLAUDE.md)

### Arbeiten mit dem Claude-Code-Team

In `.claude/agents/` liegen Rollen für Claude Code, die in beiden Repositories gleich sind. Gestartet wird mit dem Projektkoordinator als einziger Ansprechperson:

```bash
claude --agent projektkoordinator
```

Er verteilt die Arbeit an Software-Architekt, UI/UX-Experte, Backend- und Frontend-Entwicklung, Qualitätssicherung, Code-Review, Sicherheit und Datenschutz, DevOps und CI sowie technische Redaktion und meldet sich bei laufender Arbeit alle 5 Minuten mit einem Bericht. Jedes Feature wird in fünf Arten getestet: UI/UX, Stabilität, Qualität, Logik und Technik.

## Team

Gruppe 8 · Komponentenbasierte Entwicklung, HTW Berlin, Wintersemester 2026/27

- Hoang An Nguyen
- Walter Mtanda
