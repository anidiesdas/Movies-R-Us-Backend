# Architektur – Paket „Konten, Katalog, Gruppen und Datenbank“

Dieses Dokument beschreibt die Struktur, die mit dem ersten Funktionspaket entsteht. Es gilt für
Backend und Frontend. Was hier nicht steht, regeln `CLAUDE.md`, `KONVENTIONEN.md` und `README.md`.

## Umfang des Pakets

| Funktion | Backend | Frontend |
|---|---|---|
| Konto anlegen, anmelden, abmelden, Token erneuern | `auth` | `LoginView`, Store `auth` |
| Profil lesen und ändern, Passwort ändern, Konto löschen | `user` | `ProfileView` |
| Filmsuche, Startseiten-Listen, Filmdetails, Filmreihe, Trailer, Anbieter | `catalog` (TMDB) | `HomeView`, `MovieDetailView` |
| Gruppen gründen, beitreten, Mitglieder, Wertungsmodus, Gruppenfilme | `group` | `GroupsView`, `GroupDetailView` |
| Datenbank-Schema | Flyway `V1`–`V3` | – |

Bewusst **nicht** in diesem Paket: Einträge in der eigenen Filmliste (Tabelle `entries` wird schon
angelegt, die Endpunkte folgen in Meilenstein 3), Filmvorschläge in Gruppen (`501`), alles ab
Meilenstein 4.

## Schichten im Backend

```text
Resource  ──►  Service  ──►  Repository  ──►  Entity
   │              │
   ▼              ▼
  DTO          Client (TMDB)
```

- **Resource:** nur HTTP. Liest Pfad, Query und Body, ruft genau einen Service auf, gibt DTOs zurück.
- **Service:** Fachlogik, Transaktionen, Rechteprüfung (z. B. „nur Admin“), Umwandlung Entity → DTO.
- **Repository:** Panache, nur Abfragen der eigenen Tabellen.
- **Client:** REST-Client für TMDB, nur aus Services aufgerufen.
- Module sprechen nur über Services und CDI-Events miteinander. ArchUnit prüft zusätzlich, dass kein
  Modul Entities oder Repositories eines anderen Moduls verwendet.

### Zuständigkeit für Konten

Die Tabelle `users` gehört dem Modul `user`. Damit `auth` keine fremde Entity braucht, prüft
`UserService` E-Mail, Passwort und Sperre selbst und gibt nur ein DTO zurück. `auth` kümmert sich um
Tokens (JWT, Refresh-Token) und ruft für Registrierung und Login den `UserService` auf.

```text
POST /api/auth/login
  AuthResource ─► AuthService ─► UserService.authenticate(email, passwort)   (Sperre, BCrypt)
                             └─► TokenService.issue(userId)                 (JWT + Refresh-Token)
```

Konto löschen: `UserService` feuert `UserDeletionRequestedEvent` (synchron, gleiche Transaktion).
`group` reagiert darauf: Ist die Person letzte Admin, wird das älteste Mitglied Admin; ist sie das
letzte Mitglied, wird die Gruppe gelöscht. Danach löscht `user` die Zeile; alle anderen Daten
verschwinden per `on delete cascade`.

### Querschnitt in `common`

| Klasse | Aufgabe |
|---|---|
| `ErrorResponse`, `ExceptionMappers` | einheitliches Fehlerformat, jetzt auch für `401`, `403` und TMDB-Ausfälle |
| `ApiException` + Unterklassen | `NotFoundException`-Ersatz `ResourceNotFoundException` (`404`), `ConflictException` (`409`), `ForbiddenActionException` (`403`), `ExternalServiceException` (`503`) |
| `security.CurrentUser` | liest die Nutzer-ID aus dem JWT (`sub`) |
| `dto.PageResponse<T>` | Seiten nach `KONVENTIONEN.md` (`items`, `page`, `size`, `total`) |

## DTOs: wenige, wiederverwendbare Typen

Ziel: kein eigenes DTO je Endpunkt. Antworten werden über **Komposition** und **verschachtelte
Records** gebaut; ein Typ wird überall verwendet, wo dieselbe Sache gezeigt wird.

| Modul | Requests | Responses |
|---|---|---|
| `auth` | `AuthRegisterRequest`, `AuthLoginRequest`, `AuthRefreshRequest` (auch für Logout) | `AuthTokenResponse` (enthält `UserResponse`) |
| `user` | `UserUpdateRequest`, `UserPasswordRequest`, `UserDeleteRequest` | `UserResponse` |
| `catalog` | – | `MovieSummaryResponse` (Suche, Listen, Filmreihen, Gruppenfilme), `MovieDetailResponse` mit verschachtelten `Genre`, `Person`, `Video`, `CollectionRef`, `CollectionResponse`, `ProvidersResponse` mit verschachteltem `Provider` |
| `group` | `GroupCreateRequest`, `GroupJoinRequest`, `GroupSettingsRequest`, `GroupMovieRequest` | `GroupResponse` mit verschachteltem `Member`, `GroupMovieResponse` (enthält `MovieSummaryResponse`) |
| `common` | – | `PageResponse<T>`, `ErrorResponse`, `StatusResponse` |

TMDB-Antworten bleiben als eigene `Tmdb…`-Records im Paket `catalog.dto` und verlassen das Modul
nie. Ein `MovieMapper` übersetzt sie in die eigenen DTOs (volle Bild-URLs, Jahr, Fallback auf den
Originaltitel).

## REST-Endpunkte dieses Pakets

| Methode | Pfad | Zugriff | Antwort |
|---|---|---|---|
| `POST` | `/api/auth/register` | öffentlich | `201` `AuthTokenResponse` |
| `POST` | `/api/auth/login` | öffentlich | `200` `AuthTokenResponse` |
| `POST` | `/api/auth/refresh` | öffentlich (Refresh-Token) | `200` `AuthTokenResponse` |
| `POST` | `/api/auth/logout?all=` | öffentlich (Refresh-Token) | `204` |
| `GET`, `PUT` | `/api/me` | angemeldet | `UserResponse` |
| `PUT` | `/api/me/password` | angemeldet | `204` |
| `DELETE` | `/api/me` | angemeldet, Passwort im Body | `204` |
| `GET` | `/api/movies/search?q=&page=` | angemeldet | `PageResponse<MovieSummaryResponse>` |
| `GET` | `/api/movies/lists/{list}` | angemeldet | `List<MovieSummaryResponse>`; `trending`, `popular`, `top-rated`, `upcoming`, `now-playing` |
| `GET` | `/api/movies/{tmdbId}` | angemeldet | `MovieDetailResponse` |
| `GET` | `/api/movies/{tmdbId}/videos` | angemeldet | `List<MovieDetailResponse.Video>` |
| `GET` | `/api/movies/{tmdbId}/providers?country=` | angemeldet | `ProvidersResponse` |
| `GET` | `/api/providers?country=` | angemeldet | alle Streamingdienste eines Landes (für das Profil) |
| `GET` | `/api/collections/{id}` | angemeldet | `CollectionResponse` |
| `GET`, `POST` | `/api/groups` | angemeldet | eigene Gruppen; Gruppe anlegen (`201`) |
| `GET` | `/api/groups/{id}` | Mitglied | `GroupResponse` |
| `POST` | `/api/groups/join` | angemeldet | `200` `GroupResponse` |
| `DELETE` | `/api/groups/{id}/members/{userId}` | Admin oder man selbst | `204` |
| `PUT` | `/api/groups/{id}/settings` | Admin | `GroupResponse` |
| `GET`, `POST` | `/api/groups/{id}/movies` | Mitglied lesen, Admin hinzufügen | `GroupMovieResponse` |

Neu gegenüber der README-Tabelle: `GET /api/groups`, `GET /api/groups/{id}`,
`GET /api/movies/lists/{list}`, `GET /api/providers`. Sie werden in die Tabelle aufgenommen.

## Datenbank

| Skript | Tabellen |
|---|---|
| `V1__konten.sql` | `users`, `refresh_tokens` |
| `V2__katalog_und_eintraege.sql` | `movies` (Zwischenspeicher mit `payload jsonb`), `genres`, `movie_genres`, `keywords`, `movie_keywords`, `entries` |
| `V3__gruppen.sql` | `groups`, `group_members`, `group_movies`, `group_movie_proposals` |

- Filme werden **nicht** über Fremdschlüssel an `movies` gebunden (`entries.tmdb_id`,
  `group_movies.tmdb_id`): Der Zwischenspeicher darf geleert werden, ohne Nutzerdaten zu verlieren.
- `movies.payload` hält die Roh-Antwort von TMDB (Details, Besetzung, Videos, Altersfreigabe). So
  kann bei einem TMDB-Ausfall der letzte Stand weiter angezeigt werden. Die wichtigsten Felder liegen
  zusätzlich als Spalten vor, Genres und Stichwörter normalisiert (für Statistiken und Profil später).
- Alle Fremdschlüssel auf `users` mit `on delete cascade`, damit „Konto löschen“ alles entfernt.

## Sicherheit

- Passwort: BCrypt Kostenfaktor 12, 10–128 Zeichen; E-Mail klein geschrieben, eindeutig.
- JWT RS256, 60 Minuten, `sub` = Nutzer-ID, Gruppe `user`. Keine E-Mail im Token.
- Refresh-Token: 32 zufällige Bytes (Base64URL), gespeichert nur als SHA-256-Hash, 14 Tage, wird bei
  jeder Erneuerung ersetzt. Wird ein bereits ersetztes Token erneut benutzt, werden alle Tokens der
  Person widerrufen (Diebstahl-Erkennung). Passwort ändern widerruft ebenfalls alle Tokens.
- Sperre nach 5 Fehlversuchen für 15 Minuten; immer dieselbe Meldung „E-Mail oder Passwort falsch.“
- Fremde Gruppen antworten mit `404`, Admin-Aktionen ohne Recht mit `403`.
- In Dev und Test erzeugt Quarkus das Schlüsselpaar selbst; in Produktion kommen die Schlüssel aus
  `keys/` (siehe README).

## TMDB-Anbindung

- Ein REST-Client (`TmdbClient`), ein Filter für die Anmeldung: Ein v4-Token (JWT) geht als
  Bearer-Header, ein v3-Schlüssel als Query-Parameter `api_key`. So funktioniert jeder vorhandene
  Schlüssel in `TMDB_API_TOKEN`.
- Sprache `de-DE`, `include_adult=false`, Videos auf Deutsch und Englisch.
- Zwischenspeicher: Details 7 Tage in der Datenbank; Suche und Listen 1 Stunde, Anbieter 24 Stunden
  mit Quarkus Cache.
- Fehler: TMDB `404` → `404` „Film nicht gefunden.“; Zeitüberschreitung, Netzfehler oder `5xx`/`401`
  von TMDB → `503`. Liegt der Film im Zwischenspeicher, wird er trotzdem geliefert.
- Suchbegriffe unter 2 Zeichen liefern eine leere Seite ohne Aufruf bei TMDB.

## Frontend

```text
View  ──►  Komponenten (Props/Events)
  │
  ▼
Pinia-Store  ──►  api/<modul>.ts  ──►  ApiClient (Axios, injiziert)
```

| Ordner | Inhalt in diesem Paket |
|---|---|
| `api/` | `client.ts` (Token anhängen, bei `401` einmal erneuern und wiederholen), `auth.ts`, `user.ts`, `catalog.ts`, `group.ts`, `schema.d.ts` (aus `/q/openapi` erzeugt), `types.ts` (Kurznamen) |
| `stores/` | `auth` (Sitzung, Profil), `catalog` (Startseiten-Listen, Suche, Details), `groups` |
| `composables/` | `useDebouncedRef`, `useFormErrors` (Feldfehler aus `ErrorResponse`) |
| `components/` | `AppHeader`, `AppTabBar` (mobil), `MovieCard`, `MovieRow`, `MovieSearch`, `ProviderList`, `TrailerPlayer`, `GroupCard`, `MemberList`, `UserAvatar`, `FormField`, `ConfirmDialog` |
| `views/` | `HomeView`, `LoginView`, `MovieDetailView`, `ProfileView`, `GroupsView`, `GroupDetailView` |
| `router/` | Routen nach `CLAUDE.md`, Guard: ohne Sitzung zu `/login?redirect=…` |

- **Tokens:** Zugriffstoken nur im Speicher, Refresh-Token in `localStorage`. Beim Start erneuert die
  App einmal still die Sitzung. Abwägung: ein `httpOnly`-Cookie wäre sicherer gegen XSS, braucht aber
  CSRF-Schutz und gleiche Domain; das ist für später vorgemerkt.
- **Typen:** `npm run api:types` erzeugt `src/api/schema.d.ts` aus der OpenAPI-Spezifikation des
  Backends. Damit bricht der Typcheck, wenn Backend und Frontend auseinanderlaufen.
- **Mocks:** Für jeden Endpunkt dieses Pakets gibt es einen MSW-Handler (`VITE_USE_MOCKS=true`).

## Ergebnis des Architektur-Reviews

Vor dem Programmieren hat ein Senior Software Architect den Entwurf geprüft. Diese Punkte wurden danach geändert:

| Befund | Umsetzung |
|---|---|
| Entities hießen `…Entity`, Zeitstempel teils `LocalDateTime` | Entities ohne Suffix (`Movie`, `User`), alle Zeitpunkte als `Instant` / `timestamptz` |
| Services gaben Entities an andere Module | Services geben nur DTOs zurück; ArchUnit-Regel `servicesDoNotReturnEntities` |
| Kein Schutz gegen Zugriff auf fremde Repositories | ArchUnit-Regel `modulesDoNotUseForeignEntitiesOrRepositories` je Modul |
| Genres wurden bei jedem Laden doppelt angelegt | Upsert über `tmdb_id` in `CatalogService` |
| Fehlversuche beim Login wurden mit der Transaktion zurückgerollt | `@Transactional(dontRollbackOn = UnauthenticatedException.class)`; unbekannte E-Mail rechnet einen BCrypt-Vergleich gegen einen Dummy-Hash (gleiche Antwortzeit) |
| Gestohlene Refresh-Tokens wären unbemerkt geblieben | Rotation mit `replaced_by_id`; wird ein bereits ersetztes Token nach mehr als 30 Sekunden erneut benutzt, werden alle Sitzungen der Person beendet |
| Konto löschen hätte Gruppenfilme mitgelöscht | `added_by` / `proposed_by` mit `on delete set null` |
| `401`/`403` von Quarkus kamen nicht im einheitlichen Fehlerformat | eigene `ExceptionMapper` für `UnauthorizedException` und `ForbiddenException`, `quarkus.http.auth.proactive=false` |
| `201` ohne Adresse | `Location`-Header bei Registrierung, Gruppe anlegen und Gruppenfilm hinzufügen |
| Fehler von TMDB aus einer `@Transactional`-Methode hätten die Transaktion des Aufrufers verdorben | `dontRollbackOn` für `ExternalServiceException` und `ResourceNotFoundException` |
| Frontend: mehrere gleichzeitige `401` hätten mehrfach erneuert | Erneuerung im API-Client nur einmal gleichzeitig (single flight), nie für `/api/auth/*` |
