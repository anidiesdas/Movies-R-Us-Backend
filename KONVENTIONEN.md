# Konventionen – Movies "R" Us Backend

Diese Regeln gelten für jeden Commit. Was ein Werkzeug prüfen kann, prüft es auch. Alle laufen bei `./mvnw verify` und in der CI; ein Pull Request mit Verstößen wird nicht gemergt.

| Datei | Werkzeug | Grundlage | Prüft |
|---|---|---|---|
| `.editorconfig` | EditorConfig-Plugin | – | Einrückung, LF, UTF-8, Leerzeichen am Zeilenende, auch in XML, YAML und Properties |
| `checkstyle.xml` | Checkstyle 10 | Standardpaket **Google Java Style** (`google_checks.xml`), angepasst auf 4 Leerzeichen und 120 Zeichen | Formatierung, Benennung, Importe, Javadoc, Projektregeln aus Abschnitt 2 bis 4 |
| `pmd-ruleset.xml` | PMD 7 | Standardpaket **quickstart** | typische Fehler, unnötiger Code, leere `catch`-Blöcke, doppelter Code (CPD ab 100 Tokens) |
| `spotbugs-exclude.xml` | SpotBugs | Standardregeln, Stufe Medium | mögliche Fehler im fertigen Bytecode, z. B. Nullzeiger, falscher Vergleich |
| `ArchitectureTest.java` | ArchUnit | – | Schichten aus Abschnitt 2: Resource → Service → Repository, `common` ohne Fachmodule, Clients nur aus Services; jeder Endpunkt mit `@PermitAll`, `@Authenticated`, `@RolesAllowed` oder `@DenyAll` |
| `pom.xml` (JaCoCo) | JaCoCo | – | mindestens 70 % Zeilenabdeckung; Entities und DTOs zählen nicht |
| `.markdownlint-cli2.jsonc` | markdownlint (CI) | Standardpaket, ohne Zeilenlänge und Tabellenstil | Markdown-Dateien |
| `src/main/docker/Dockerfile.jvm` | hadolint (CI) | Standardregeln | Best Practices für Docker-Images |
| `.github/workflows/*.yml` | actionlint (CI) | Standardregeln | Fehler in GitHub-Workflows |
| `.github/dependabot.yml` | Dependabot | – | wöchentliche Updates für Maven, monatlich für Actions und Docker |
| `.github/workflows/pr-title.yml` | GitHub | Conventional Commits | Titel des Pull Requests, der beim Squash zur Commit-Nachricht wird |
| `.github/pull_request_template.md` | GitHub | – | Checkliste der Definition of Done |

Jede Abweichung von einem Standardpaket ist in der Datei mit „Änderung“ kommentiert.

## 1. Sprache

| Was | Sprache |
|---|---|
| Klassen, Methoden, Variablen, Pakete, Tabellen, Spalten, JSON-Felder | Englisch |
| Kommentare und Javadoc | Deutsch |
| Fehlermeldungen an Nutzer (`message` im Fehler-JSON) | Deutsch |
| Log-Meldungen | Englisch |
| Commit-Beschreibungen, Pull Requests, Dokumentation | Deutsch |

Fachbegriffe werden einheitlich übersetzt:

| Deutsch | Englisch im Code |
|---|---|
| Eintrag (Film in der eigenen Liste) | `Entry` |
| Gruppe, Mitglied, Admin | `Group`, `Member`, `ADMIN` |
| Gruppenfilm | `GroupMovie` |
| Wertungsmodus | `ScoringMode` |
| Filmabend, Zusage | `Event`, `Rsvp` |
| Verfügbarkeit | `Availability` |
| Geschmacksprofil | `TasteProfile` |
| Geschmackslandkarte | `TasteMap` |
| Geschmacks-Match | `TasteMatch` |
| Gruppenvorschläge für alle | `GroupSuggestion` |
| Raum (Großbild-Modus) | `Room` |
| Erfahrungspunkte, Level | `Xp`, `Level` |
| Spielfeld, Welt, Feld | `Board`, `World`, `Tile` |
| Highlight der Timeline | `TimelineHighlight` |
| Abzeichen | `Badge` |
| Rückblick | `Recap` |

## 2. Pakete und Schichten

- Basis-Paket `de.htw.kbe`, je Fachmodul ein Unterpaket: `auth`, `user`, `catalog`, `entry`, `group`, `stats`, `discovery`, `gamification`, `event`, `ai`, `notification`, dazu `common`.
- Innerhalb eines Moduls gibt es ein Unterpaket je Schicht: `resource` (REST-Endpunkte), `service` (Fachlogik), `repository` (Panache), `entity` (JPA-Entities), `dto` (Records für REST und externe APIs) und bei Bedarf `client` (REST-Clients für externe Dienste). Beispiel: `de.htw.kbe.catalog.service.CatalogService`.
- Abhängigkeiten nur in diese Richtung: `Resource` → `Service` → `Repository` → `Entity`.
- Eine `Resource` enthält keine Fachlogik und greift nie auf ein `Repository` zu.
- Ein Modul ruft ein anderes nur über dessen `Service` auf oder reagiert auf dessen CDI-Events. Nie fremde Repositories, Entities oder Tabellen verwenden.
- `common` darf von allen Modulen benutzt werden, benutzt selbst aber kein Fachmodul.

## 3. Benennung

| Element | Regel | Beispiel |
|---|---|---|
| Klassen | `UpperCamelCase`, Substantiv | `EntryService` |
| REST-Endpunkte | `<Thema>Resource` | `EntryResource` |
| Fachlogik | `<Thema>Service` | `EntryService` |
| Datenzugriff | `<Entity>Repository` | `EntryRepository` |
| Entities | Einzahl ohne Zusatz | `Entry` |
| DTOs | `<Thema><Zweck>Request` / `<Thema>Response` | `EntryCreateRequest`, `EntryResponse` |
| CDI-Events | Vergangenheitsform + `Event` | `EntryCreatedEvent` |
| Ausnahmen | `<Grund>Exception` | `EntryNotFoundException` |
| Methoden | `lowerCamelCase`, Verb zuerst | `findByUser`, `addToWatchlist` |
| Konstanten | `UPPER_SNAKE_CASE` | `MAX_SWIPES_PER_DAY` |
| Enums | Typ `UpperCamelCase`, Werte `UPPER_SNAKE_CASE` | `EntryStatus.WATCHLIST` |
| Booleans | `is`, `has`, `can` | `isLocked` |
| Tabellen | `snake_case`, Mehrzahl | `group_members` |
| Spalten | `snake_case`, Fremdschlüssel `<tabelle_einzahl>_id` | `user_id`, `created_at` |
| Konfiguration | `moviesrus.<modul>.<name>` in kebab-case | `moviesrus.discovery.onboarding-cards` |

## 4. Code-Stil

Checkstyle prüft das meiste davon. Grundlage ist der Google Java Style; die wichtigsten Regeln daraus:

- Importe ohne Leerzeilen dazwischen, statische Importe zuerst, sonst alphabetisch.
- Abkürzungen in Namen wie Wörter schreiben: `TmdbClient`, `JwtService`, `CsvImporter`, nicht `TMDBClient`.
- Überladene Methoden stehen direkt nacheinander; eine Anweisung und eine Variable pro Zeile.
- `switch` immer mit `default`; Fall-Through nur mit Kommentar.

Dazu kommen unsere Regeln:

- 4 Leerzeichen Einrückung, keine Tabs, höchstens 120 Zeichen pro Zeile, Zeilenende LF, Datei endet mit Zeilenumbruch.
- Keine Wildcard-Importe, keine ungenutzten Importe.
- Geschweifte Klammern immer, auch bei einzeiligen `if`.
- Felder `private`; Abhängigkeiten per Konstruktor-Injektion in `final`-Feldern, nicht per Feld-Injektion. Ausnahme: Panache-Entities mit öffentlichen Feldern.
- DTOs sind `record`s und haben Bean-Validation-Annotationen (`@NotBlank`, `@Size`, `@Min` …).
- Entities verlassen nie das Modul über REST: Resources geben immer DTOs zurück.
- `Optional` nur als Rückgabewert, nie als Parameter oder Feld.
- Keine `System.out`; Logging über `org.jboss.logging.Logger`. Nie Passwörter, Tokens, API-Schlüssel oder E-Mail-Adressen loggen.
- Zeit immer als `Instant` (Zeitpunkt) bzw. `LocalDate` (Datum), Zeitzone `Europe/Berlin` nur bei der Anzeige und bei Planungen.
- Magische Zahlen gehören in Konstanten oder in `application.properties` (`@ConfigMapping`).
- Einstellungen unter `moviesrus.*` nur über die injizierte `MoviesRusConfig` lesen, nie mit `@ConfigProperty` in einzelnen Klassen und nie als feste URL im Code. Neue Werte bekommen eine Methode in `MoviesRusConfig` und einen Eintrag in `application.properties` und `.env.example`.
- Javadoc für jede öffentliche Methode eines `Service` und für jede `Resource`-Klasse; die OpenAPI-Beschreibung kommt aus `@Operation` und `@Tag`.

## 5. REST-API

- Präfix `/api`. Pfade in `kebab-case` und im Plural: `/api/groups/{id}/match-sessions`.
- Eigene Daten unter `/api/me/...`, Gruppendaten unter `/api/groups/{id}/...`.
- JSON-Felder in `camelCase`, Datumswerte als ISO 8601 (`2026-12-17`, `2026-12-17T19:30:00Z`).
- Listen mit Paging: `?page=0&size=20`, Antwort `{ "items": [...], "page": 0, "size": 20, "total": 134 }`.
- Statuscodes: `200` lesen und ändern, `201` angelegt (mit `Location`-Header), `204` gelöscht, `400` ungültige Eingabe, `401` nicht angemeldet, `403` keine Berechtigung, `404` nicht gefunden, `409` Konflikt (z. B. Film schon in der Liste), `429` zu viele Anfragen, `501` noch nicht umgesetzt.
- Jeder Fehler hat dasselbe Format (`common.ErrorResponse`):

```json
{
  "status": 409,
  "error": "CONFLICT",
  "message": "Dieser Film ist bereits in deiner Liste.",
  "path": "/api/me/entries",
  "fields": []
}
```

- Jede Resource hat `@Tag` (Modulname) und jede Methode `@Operation(summary = ...)`, damit Swagger UI vollständig ist.
- Die README-Tabelle „REST-API“ und die OpenAPI-Spezifikation stimmen immer überein.

## 6. Datenbank und Flyway

- Skripte heißen `V<n>__<beschreibung_in_snake_case>.sql`, fortlaufend nummeriert, nie nachträglich ändern.
- Jede Tabelle hat `id bigint generated always as identity primary key` und `created_at timestamptz not null default now()`; veränderliche Tabellen zusätzlich `updated_at`.
- Fremdschlüssel immer mit `references` und passender `on delete`-Regel; Indizes auf allen Fremdschlüsseln.
- Eindeutigkeit über `unique`-Constraints in der Datenbank, nicht nur im Code.
- Aufzählungen als `text` mit `check`-Constraint, z. B. `check (status in ('WATCHED','WATCHLIST','DROPPED'))`.
- JSON-Daten als `jsonb`.

## 7. Tests

- Jede `Service`-Methode mit Fachlogik hat Unit-Tests; jeder Endpunkt hat mindestens einen `@QuarkusTest` für den Erfolgsfall, `401` und den wichtigsten Fehlerfall.
- Testklassen heißen wie die getestete Klasse plus `Test` (`EntryServiceTest`), Integrationstests im Paket-Build plus `IT`.
- Testmethoden beschreiben Fall und Erwartung: `addToWatchlist_whenAlreadyWatched_returnsConflict`.
- Aufbau jeder Testmethode: Vorbereitung, Ausführung, Prüfung, durch Leerzeilen getrennt.
- Externe Dienste nur über WireMock; Tests brauchen weder Internet noch echte Schlüssel.
- Testdaten in `src/test/resources/<modul>/`.
- Die Zeilenabdeckung liegt bei mindestens 70 % (ohne Entities und DTOs); darunter scheitert `./mvnw verify`. Einfache Unit-Tests ohne `@QuarkusTest` zählen mit.

## 8. Git und Zusammenarbeit

- `main` ist geschützt und immer lauffähig. Direkte Pushes auf `main` sind nicht erlaubt.
- **Pull Requests kommen immer als Paket.** Ein Pull Request bündelt genau ein zusammenhängendes Thema, z. B. einen Meilenstein oder ein Feature, mit Code, Tests und Doku. Keine Sammel-PRs mit fremden Themen und keine halben Features.
- **Der Branch heißt genau nach dem, was das Paket umsetzt:** `<art>/<inhalt>` in kebab-case. Art ist `feature`, `fix`, `docs`, `build`, `ci` oder `refactor`; bei Meilensteinen steht die Nummer vorne, z. B. `feature/m3-watchlist-und-gesehen`, `fix/doppelter-eintrag-409`, `docs/readme-und-claude-md`. Ändert sich der Inhalt während der Arbeit, wird der Branch vor dem Pull Request umbenannt (`git branch -m <neu>`, neu pushen, alten Remote-Branch löschen). Allgemeine oder automatisch erzeugte Namen wie `dev`, `update` oder `claude/…` sind nicht erlaubt.
- Commits nach [Conventional Commits](https://www.conventionalcommits.org/de/): `<typ>(<modul>): <Beschreibung auf Deutsch>`; Typen `feat`, `fix`, `refactor`, `test`, `docs`, `build`, `ci`, `chore`. Beispiel: `feat(entry): Film zur Watchlist hinzufügen`.
- Ein Commit macht genau eine Sache und baut für sich.
- Jeder Pull Request nutzt die Vorlage (`.github/pull_request_template.md`), braucht mindestens ein Review und eine grüne CI.
- Gemergt wird per „Squash and merge“; der Titel des Pull Requests wird zur Commit-Nachricht und folgt daher auch Conventional Commits.
- Versionen nach Semantic Versioning; Releases als Git-Tag `v<major>.<minor>.<patch>`.

## 9. Definition of Done

Eine Aufgabe ist fertig, wenn:

1. der Code diese Konventionen einhält und `./mvnw verify` lokal und in der CI grün ist,
2. Tests für Erfolgsfall und wichtige Fehlerfälle existieren,
3. neue Endpunkte in Swagger UI mit Beschreibung erscheinen und in der README-Tabelle stehen,
4. Schemaänderungen als neues Flyway-Skript vorliegen,
5. die Checkliste „Stand“ in der `CLAUDE.md` aktualisiert ist,
6. ein Review erfolgt ist.
