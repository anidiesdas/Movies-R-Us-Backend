# Movies "R" Us – Backend

REST-API für den persönlichen Filmtracker mit Gruppen und Gruppenstatistiken, gebaut mit **Quarkus**. Das Backend ist in fachliche Module aufgeteilt, verwaltet Nutzer, Einträge und Gruppen, berechnet Statistiken und bindet externe Dienste (TMDB, optional Gemini) an.

> Das Frontend liegt in einem eigenen Repository: **movies-r-us-frontend**. Die OpenAPI-Spezifikation dieses Backends ist der gemeinsame Vertrag zwischen beiden Repositories.

## Module

| Modul | Aufgabe |
|---|---|
| `auth` | Registrierung, Login, JWT-Ausgabe, Passwort-Hashing mit BCrypt |
| `user` | Profil und Einstellungen |
| `movie` | Filmsuche und Filmdetails über die TMDB-API (REST Client), mit Zwischenspeicher |
| `entry` | Persönlicher Tracker: Status, Bewertung, Datum, Tags |
| `group` | Gruppen, Einladungen, Rollen, Gruppenfilme, Wertungsmodus |
| `stats` | Persönliche Statistiken und Gruppenstatistiken |
| `ai` (optional) | Geschmacksprofil und Filmvorschläge über die Gemini API |
| `event` (optional) | Filmabende |
| `notification` (optional) | Server-Sent Events und Web Push |

## Technologien

| Bereich | Technologie |
|---|---|
| Sprache und Framework | Java 21, Quarkus 3 |
| REST | Quarkus REST mit Jackson |
| Persistenz | Hibernate ORM mit Panache, PostgreSQL |
| Migrationen | Flyway (`quarkus-flyway`) |
| Sicherheit | SmallRye JWT, BCrypt |
| Validierung | Hibernate Validator (Bean Validation) |
| Externe APIs | Quarkus REST Client (TMDB, Gemini) |
| API-Dokumentation | SmallRye OpenAPI, Swagger UI |
| Betrieb | SmallRye Health |
| Build | Gradle (Wrapper im Repository) |
| Tests | JUnit 5, `@QuarkusTest`, REST Assured, Mockito, Testcontainers (Dev Services), WireMock, JaCoCo |
| Code-Qualität | Checkstyle |
| Auslieferung | Docker, Docker Compose, GitHub Actions |

## Voraussetzungen

- JDK 21
- Docker: Quarkus startet damit im Dev-Modus und in Tests automatisch eine PostgreSQL (Dev Services)
- Ein TMDB-API-Schlüssel (kostenlos)
- Optional: ein Gemini-API-Schlüssel aus Google AI Studio (kostenloses Kontingent)
- Optional: die Quarkus CLI

## Schnellstart

```bash
git clone https://github.com/<organisation>/movies-r-us-backend.git
cd movies-r-us-backend
cp .env.example .env          # Schlüssel eintragen
./gradlew quarkusDev
```

Die API läuft danach unter `http://localhost:8080`. Im Dev-Modus gilt:

- **Live Reload:** Codeänderungen sind beim nächsten Aufruf aktiv, ohne Neustart.
- **Dev Services:** Ist keine Datenbank konfiguriert, startet Quarkus selbst eine PostgreSQL in Docker.
- **Flyway** spielt beim Start alle Migrationen ein.
- **Dev UI** unter `http://localhost:8080/q/dev-ui`.
- Mit `r` in der Konsole laufen die Tests kontinuierlich mit (Continuous Testing).

Alles zusammen im Container starten:

```bash
./gradlew build
docker compose up --build
```

## Konfiguration

Die Werte stehen in `src/main/resources/application.properties` und werden über Umgebungsvariablen überschrieben (lokal über `.env`, in der CI über GitHub Secrets). Für Dev und Test gibt es eigene Profile (`%dev.`, `%test.`).

| Variable | Beispiel | Beschreibung |
|---|---|---|
| `QUARKUS_DATASOURCE_JDBC_URL` | `jdbc:postgresql://db:5432/moviesrus` | JDBC-URL (im Dev-Modus nicht nötig) |
| `QUARKUS_DATASOURCE_USERNAME` | `moviesrus` | Datenbanknutzer |
| `QUARKUS_DATASOURCE_PASSWORD` | – | Datenbankpasswort |
| `SMALLRYE_JWT_SIGN_KEY_LOCATION` | `keys/private.pem` | Privater Schlüssel zum Signieren der Tokens |
| `MP_JWT_VERIFY_PUBLICKEY_LOCATION` | `keys/public.pem` | Öffentlicher Schlüssel zum Prüfen der Tokens |
| `MP_JWT_VERIFY_ISSUER` | `movies-r-us` | Aussteller der Tokens |
| `TMDB_API_KEY` | – | Schlüssel für die TMDB-API |
| `GEMINI_API_KEY` | – | Optional; ohne Schlüssel ist das KI-Modul deaktiviert |
| `QUARKUS_HTTP_CORS_ORIGINS` | `http://localhost:5173` | Erlaubte Herkunft des Frontends |

Schlüsselpaar für JWT erzeugen:

```bash
mkdir -p keys
openssl genrsa -out keys/private.pem 2048
openssl rsa -in keys/private.pem -pubout -out keys/public.pem
```

`.env` und `keys/` stehen in `.gitignore`. Schlüssel und Passwörter werden **nie** committet; `.env.example` enthält nur Platzhalter.

## Gradle-Befehle

| Befehl | Zweck |
|---|---|
| `./gradlew quarkusDev` | Dev-Modus mit Live Reload und Dev Services |
| `./gradlew test` | Alle Tests ausführen |
| `./gradlew check` | Tests und Checkstyle |
| `./gradlew build` | Anwendung bauen nach `build/quarkus-app` |
| `./gradlew build -Dquarkus.native.enabled=true` | Optional: natives Image mit GraalVM |

## Projektstruktur

```text
src/main/java/de/htw/moviesrus/
├── auth/            Resource, Service, Token-Erzeugung
├── user/
├── movie/           TMDB-REST-Client und Caching
├── entry/
├── group/           Gruppen, Mitgliedschaften, Gruppenfilme, Wertungsmodus
├── stats/
├── ai/              optional, Gemini-REST-Client
├── event/           optional
├── notification/    optional
└── common/          Fehlerbehandlung (ExceptionMapper), Konfiguration
src/main/resources/
├── application.properties
└── db/migration/    Flyway-Skripte
src/main/docker/     Dockerfiles (von Quarkus erzeugt)
src/test/java/...    Tests je Modul
```

Jedes Modul ist gleich aufgebaut: `Resource` (REST-Endpunkte), `Service` (Fachlogik, CDI-Bean), `Repository` (Panache), `Entity` und DTOs. Module sprechen nur über ihre Services miteinander, nicht über fremde Repositories.

## Datenbank und Flyway

Das Schema wird ausschließlich über Flyway-Migrationen verwaltet. Hibernate erzeugt kein Schema selbst; `quarkus.flyway.migrate-at-start=true` spielt die Skripte beim Start ein.

```text
src/main/resources/db/migration/
├── V1__nutzer.sql
├── V2__filmeintraege.sql
└── V3__gruppen_und_wertungsmodus.sql
```

Regeln:

- Eine Schemaänderung ist immer ein **neues** Skript mit der nächsten Versionsnummer.
- Bereits eingespielte Skripte werden nie nachträglich geändert.
- Migrationen laufen beim Start automatisch, auch in der CI und in den Tests mit Dev Services.

## REST-API

Die Dokumentation erzeugt SmallRye OpenAPI automatisch aus den Resources:

- Swagger UI: `http://localhost:8080/q/swagger-ui`
- OpenAPI-Spezifikation: `http://localhost:8080/q/openapi`
- Health-Check: `http://localhost:8080/q/health`

Wichtige Endpunkte (geplant):

| Methode | Pfad | Zweck |
|---|---|---|
| `POST` | `/api/auth/register` | Konto anlegen |
| `POST` | `/api/auth/login` | Anmelden, JWT erhalten |
| `GET` | `/api/movies/search?q=` | Filme suchen (TMDB) |
| `GET` | `/api/entries` | Eigene Einträge |
| `POST` | `/api/entries` | Film eintragen |
| `PUT` | `/api/entries/{id}` | Status, Bewertung, Datum oder Tags ändern |
| `DELETE` | `/api/entries/{id}` | Eintrag löschen |
| `GET` | `/api/stats/me` | Persönliche Statistiken |
| `POST` | `/api/groups` | Gruppe anlegen |
| `POST` | `/api/groups/{id}/invites` | Mitglied einladen |
| `PUT` | `/api/groups/{id}/settings` | Wertungsmodus setzen (nur Admin) |
| `POST` | `/api/groups/{id}/movies` | Gruppenfilm hinzufügen |
| `GET` | `/api/groups/{id}/stats` | Gruppenstatistiken |

Fehler werden über `ExceptionMapper` einheitlich als JSON zurückgegeben (Status, Meldung, betroffene Felder).

## Rechtekonzept

- Alle Endpunkte außer Registrierung und Login verlangen ein gültiges JWT (`@Authenticated` bzw. `@RolesAllowed`).
- Nutzer sehen und ändern nur ihre eigenen Einträge.
- In Gruppen gibt es die Rollen **Admin** und **Mitglied**. Nur Admins verwalten Mitglieder und setzen den Wertungsmodus; das prüft der Group-Service.

## Gruppenstatistiken und Wertungsmodus

Die Einträge jeder Person fließen automatisch in alle Gruppen ein, in denen sie Mitglied ist. Der Admin einer Gruppe legt fest, was gewertet wird:

- **Alle Filme:** alle Einträge aller Mitglieder
- **Nur Gruppenfilme:** nur Einträge zu Filmen, die der Gruppe hinzugefügt wurden

## Tests

- **JUnit 5 mit `@QuarkusTest`:** startet die Anwendung für Integrationstests; REST Assured ruft die Endpunkte auf.
- **Mockito:** Services isoliert testen, in Quarkus-Tests Beans mit `@InjectMock` ersetzen.
- **Testcontainers über Dev Services:** Tests laufen automatisch gegen eine echte PostgreSQL im Container.
- **WireMock:** simuliert TMDB und Gemini, damit Tests ohne Internet und ohne Schlüssel laufen.
- **JaCoCo:** misst die Testabdeckung (`quarkus-jacoco`).

## Code-Qualität

Checkstyle prüft den Code bei `./gradlew check` und in jeder Pull-Request-Pipeline.

## CI/CD

Die GitHub-Actions-Pipeline (`.github/workflows/ci.yml`) läuft bei jedem Push und Pull Request:

1. JDK 21 einrichten, Gradle-Cache laden
2. `./gradlew check` (Checkstyle und Tests mit Dev Services)
3. Abdeckungsbericht mit JaCoCo
4. `./gradlew build`
5. Docker-Image bauen

## Docker

```bash
./gradlew build
docker build -f src/main/docker/Dockerfile.jvm -t movies-r-us-backend .
docker run --env-file .env -p 8080:8080 movies-r-us-backend
```

`docker-compose.yml` startet PostgreSQL und das Backend gemeinsam. Für die komplette Anwendung kann das Frontend-Image als weiterer Dienst ergänzt werden.

## Mitarbeit

- Branches: `feature/<kurzname>`, `fix/<kurzname>`
- Commits im Format Conventional Commits, z. B. `feat(group): Wertungsmodus`
- Änderungen nur per Pull Request mit mindestens einem Review
- Änderungen an der API zuerst in der OpenAPI-Spezifikation sichtbar machen und mit dem Frontend abstimmen

## Team

Gruppe 8 · Komponentenbasierte Entwicklung, HTW Berlin, Wintersemester 2026/27

- Hoang An Nguyen
- Walter Mtanda
