# Movies "R" Us – Backend

REST-API für den persönlichen Filmtracker mit Gruppen und Gruppenstatistiken. Das Backend ist in fachliche Module aufgeteilt, verwaltet Nutzer, Einträge und Gruppen, berechnet Statistiken und bindet externe Dienste (TMDB, optional Gemini) an.

> Das Frontend liegt in einem eigenen Repository: **movies-r-us-frontend**. Die OpenAPI-Spezifikation dieses Backends ist der gemeinsame Vertrag zwischen beiden Repositories.

## Module

| Modul | Aufgabe |
|---|---|
| `auth` | Registrierung, Login, JWT-Ausgabe, Passwort-Hashing mit BCrypt |
| `user` | Profil und Einstellungen |
| `movie` | Filmsuche und Filmdetails über die TMDB-API, mit Zwischenspeicher |
| `entry` | Persönlicher Tracker: Status, Bewertung, Datum, Tags |
| `group` | Gruppen, Einladungen, Rollen, Gruppenfilme, Wertungsmodus |
| `stats` | Persönliche Statistiken und Gruppenstatistiken |
| `ai` (optional) | Geschmacksprofil und Filmvorschläge über die Gemini API |
| `event` (optional) | Filmabende |
| `notification` (optional) | Server-Sent Events und Web Push |

## Technologien

| Bereich | Technologie |
|---|---|
| Sprache und Framework | Java 21, Spring Boot 3 |
| Persistenz | Spring Data JPA, PostgreSQL |
| Migrationen | Flyway |
| Sicherheit | Spring Security, JWT, BCrypt |
| Validierung | Bean Validation |
| API-Dokumentation | OpenAPI, Swagger UI (springdoc) |
| Build | Gradle (Wrapper im Repository) |
| Tests | JUnit 5, Mockito, Testcontainers, WireMock, JaCoCo |
| Code-Qualität | Checkstyle |
| Auslieferung | Docker, Docker Compose, GitHub Actions |

## Voraussetzungen

- JDK 21
- Docker (für PostgreSQL und für Testcontainers)
- Ein TMDB-API-Schlüssel (kostenlos)
- Optional: ein Gemini-API-Schlüssel aus Google AI Studio (kostenloses Kontingent)

## Schnellstart

```bash
git clone https://github.com/<organisation>/movies-r-us-backend.git
cd movies-r-us-backend
cp .env.example .env          # Schlüssel und Passwörter eintragen
docker compose up -d db       # PostgreSQL starten
./gradlew bootRun
```

Die API läuft danach unter `http://localhost:8080`. Beim Start spielt Flyway alle Datenbank-Migrationen automatisch ein.

Alles zusammen im Container starten:

```bash
docker compose up --build
```

## Konfiguration

Die Werte werden über Umgebungsvariablen gesetzt (lokal über `.env`, in der CI über GitHub Secrets).

| Variable | Beispiel | Beschreibung |
|---|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/moviesrus` | JDBC-URL der Datenbank |
| `DB_USER` | `moviesrus` | Datenbanknutzer |
| `DB_PASSWORD` | – | Datenbankpasswort |
| `JWT_SECRET` | – | Geheimer Schlüssel zum Signieren der Tokens (mindestens 256 Bit) |
| `JWT_EXPIRATION` | `PT2H` | Gültigkeit eines Tokens |
| `TMDB_API_KEY` | – | Schlüssel für die TMDB-API |
| `GEMINI_API_KEY` | – | Optional; ohne Schlüssel ist das KI-Modul deaktiviert |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:5173` | Erlaubte Herkunft des Frontends |

`.env` steht in `.gitignore`. Schlüssel und Passwörter werden **nie** committet; `.env.example` enthält nur Platzhalter.

## Gradle-Befehle

| Befehl | Zweck |
|---|---|
| `./gradlew bootRun` | Anwendung starten |
| `./gradlew test` | Alle Tests ausführen |
| `./gradlew check` | Tests und Checkstyle |
| `./gradlew jacocoTestReport` | Abdeckungsbericht unter `build/reports/jacoco` |
| `./gradlew bootJar` | Ausführbare JAR-Datei unter `build/libs` |

## Projektstruktur

```text
src/main/java/de/htw/moviesrus/
├── auth/            Controller, Service, JWT-Filter
├── user/
├── movie/           TMDB-Client und Caching
├── entry/
├── group/           Gruppen, Mitgliedschaften, Gruppenfilme, Wertungsmodus
├── stats/
├── ai/              optional
├── event/           optional
├── notification/    optional
└── common/          Fehlerbehandlung, Konfiguration, Security
src/main/resources/
├── application.yml
└── db/migration/    Flyway-Skripte
src/test/java/...    Tests je Modul
```

Jedes Modul ist gleich aufgebaut: `Controller` (REST), `Service` (Fachlogik), `Repository` (JPA), `Entity` und DTOs. Module sprechen nur über ihre Services miteinander, nicht über fremde Repositories.

## Datenbank und Flyway

Das Schema wird ausschließlich über Flyway-Migrationen verwaltet (`spring.jpa.hibernate.ddl-auto=validate`).

```text
src/main/resources/db/migration/
├── V1__nutzer.sql
├── V2__filmeintraege.sql
└── V3__gruppen_und_wertungsmodus.sql
```

Regeln:

- Eine Schemaänderung ist immer ein **neues** Skript mit der nächsten Versionsnummer.
- Bereits eingespielte Skripte werden nie nachträglich geändert.
- Migrationen laufen beim Start automatisch, auch in der CI und in den Testcontainers-Tests.

## REST-API

Die vollständige Dokumentation erzeugt springdoc automatisch:

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI-JSON: `http://localhost:8080/v3/api-docs`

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

Fehler werden einheitlich als JSON nach RFC 9457 (Problem Details) zurückgegeben.

## Rechtekonzept

- Alle Endpunkte außer Registrierung und Login verlangen ein gültiges JWT.
- Nutzer sehen und ändern nur ihre eigenen Einträge.
- In Gruppen gibt es die Rollen **Admin** und **Mitglied**. Nur Admins verwalten Mitglieder und setzen den Wertungsmodus.

## Gruppenstatistiken und Wertungsmodus

Die Einträge jeder Person fließen automatisch in alle Gruppen ein, in denen sie Mitglied ist. Der Admin einer Gruppe legt fest, was gewertet wird:

- **Alle Filme:** alle Einträge aller Mitglieder
- **Nur Gruppenfilme:** nur Einträge zu Filmen, die der Gruppe hinzugefügt wurden

## Tests

- **JUnit 5 und Mockito:** Services und Fachlogik isoliert.
- **Testcontainers:** Repository- und Integrationstests gegen eine echte PostgreSQL im Container.
- **WireMock:** simuliert TMDB und Gemini, damit Tests ohne Internet und ohne Schlüssel laufen.
- **JaCoCo:** misst die Testabdeckung.

## Code-Qualität

Checkstyle prüft den Code bei `./gradlew check` und in jeder Pull-Request-Pipeline.

## CI/CD

Die GitHub-Actions-Pipeline (`.github/workflows/ci.yml`) läuft bei jedem Push und Pull Request:

1. JDK 21 einrichten, Gradle-Cache laden
2. `./gradlew check` (Checkstyle und Tests, inklusive Testcontainers)
3. `./gradlew jacocoTestReport`
4. `./gradlew bootJar`
5. Docker-Image bauen

## Docker

```bash
docker build -t movies-r-us-backend .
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
