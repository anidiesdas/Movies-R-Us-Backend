# Teststrategie

## Robustheit

Jede Eingabe von außen muss sauber abgewiesen werden: mit dem richtigen Statuscode und dem Fehlerformat (`status`, `error`, `message`, `path`, `fields`), nie mit `500`, einer leeren Antwort oder falsch gespeicherten Daten.

### Wie geprüft wird

- **Dauerhaft in `./mvnw verify`:** Vier Tests in `src/test/java/de/htw/kbe/common/` lesen `/q/openapi` und erfassen so auch neue Endpunkte ohne Anpassung.
  - `RequestBodyRobustnessTest`: kaputtes JSON, leerer Body, `null`, Array, Text oder Zahl statt Objekt, tief verschachtelt; je Feld falscher Typ, unbekannter oder als Zahl geschickter Aufzählungswert, Kommazahl für ganze Zahlen, Zahl für Wahrheitswerte, Datum im falschen Format. Erwartet: `400` im Fehlerformat, bei Feldern mit dem Feld in `fields`.
  - `RequestParameterRobustnessTest`: Query-Parameter, die keine Zahl oder kein Aufzählungswert sind, Seiten `-1`, `0`, `101`, `2147483647`, IDs über `Long`, Null-Byte in Pfad und Text, SQL und Platzhalter in der Nutzersuche.
  - `ConcurrencyRobustnessTest` (dazu `ConcurrentRequestsTest`): zehn gleiche Anfragen gleichzeitig. Genau eine gewinnt, die anderen bekommen `409` oder `404`; XP zählen genau einmal.
  - `AuthenticationRobustnessTest`: jeder geschützte Endpunkt ohne Token, mit Müll, mit geänderter Nutzlast und mit `alg: none` ergibt `401`; Nutzer-Tokens in der Verwaltung `403`; das Verwaltungs-Token unter `/api/me` `401`.
- **Live-Lauf vor größeren Pull Requests:** Ein Skript der Rolle `robustheitstests` ruft alle Endpunkte von `./mvnw quarkus:dev` (eigener Port, TMDB über einen lokalen Ersatz) mit rund 1500 ungültigen Varianten auf und meldet jede Antwort `>= 500`, jede Fehlerantwort ohne Fehlerformat und jede angenommene ungültige Eingabe.

### Stand (main `d026efd` plus `test/robustheit-backend`)

Live-Lauf am 27.12.2026: 58 Endpunkte, 1513 Anfragen, keine Antwort `>= 500` außer dem gewollten `503`, wenn TMDB nicht antwortet, und `501` für noch nicht umgesetzte Gruppenvorschläge (am 26.12. noch 28 Antworten `>= 500`).

Legende: „ok“ = sauber abgewiesen; „ok (behoben)“ = Fehlerformat und Feld erst mit diesem Branch (vorher `400` ohne Fehlerformat); „–“ = nicht anwendbar; Nummern verweisen auf die offenen Punkte unten.

| Endpunkt | Syntax und Typen | Grenzen und Unicode | Gefährliche Eingaben | Rechte | Gleichzeitig | Test |
|---|---|---|---|---|---|---|
| `POST /api/admin/auth/login` | ok (behoben) | ok | ok | öffentlich | – | RequestBody |
| `GET /api/admin/cosmetics` | – | – | – | ok | – | Authentication |
| `POST /api/admin/cosmetics` | ok (behoben) | ok | ok | ok | – | RequestBody, Authentication |
| `PUT /api/admin/cosmetics/order` | ok (behoben) | ok | – | ok | – | RequestBody, Authentication |
| `PUT /api/admin/cosmetics/{key}` | ok (behoben) | ok | ok | ok | – | RequestBody, Authentication |
| `PUT /api/admin/cosmetics/{key}/image` | – | ok | ok (413) | ok | – | Authentication |
| `DELETE /api/admin/cosmetics/{key}/image` | – | ok | ok | ok | – | Authentication |
| `GET /api/admin/milestones` | – | – | – | ok | – | Authentication |
| `POST /api/admin/milestones` | ok (behoben) | ok | ok | ok | ok | RequestBody, Authentication, Concurrency |
| `PUT /api/admin/milestones/order` | ok (behoben) | ok | – | ok | – | RequestBody, Authentication |
| `PUT /api/admin/milestones/{key}` | ok (behoben) | ok | ok | ok | – | RequestBody, Authentication |
| `DELETE /api/admin/milestones/{key}` | – | ok | ok | ok | – | Authentication |
| `PUT /api/admin/milestones/{key}/image` | – | ok | ok (413) | ok | – | Authentication |
| `DELETE /api/admin/milestones/{key}/image` | – | ok | ok | ok | – | Authentication |
| `POST /api/auth/login` | ok (behoben) | ok | ok | öffentlich | – | RequestBody |
| `POST /api/auth/logout` | ok (behoben) | ok | ok | öffentlich | – | RequestBody |
| `POST /api/auth/refresh` | ok (behoben) | ok | ok | öffentlich; paralleles Refresh offen (#7) | ok | RequestBody, Concurrency |
| `POST /api/auth/register` | ok (behoben) | ok | ok | öffentlich; Passwort > 72 Byte offen (#8) | ok | RequestBody, Concurrency |
| `GET /api/collections/{id}` | ok (behoben) | ok | – | öffentlich | – | – |
| `GET /api/cosmetics` | – | – | – | ok | – | Authentication |
| `GET /api/cosmetics/{key}/image` | ok (behoben) | ok | ok | öffentlich (gewollt, OpenAPI nennt Security) | – | Authentication, RequestParameter |
| `GET /api/groups` | – | – | – | ok, gelöschtes Konto offen (#6) | – | Authentication |
| `POST /api/groups` | ok (behoben) | ok | ok | ok, gelöschtes Konto offen (#6) | – | RequestBody, Authentication |
| `POST /api/groups/join` | ok (behoben) | ok | ok | ok, gelöschtes Konto offen (#6) | ok | RequestBody, Authentication, Concurrency |
| `GET /api/groups/{id}` | ok (behoben) | ok | – | ok, gelöschtes Konto offen (#6) | – | Authentication |
| `DELETE /api/groups/{id}/members/{userId}` | – | ok | – | ok, gelöschtes Konto offen (#6) | ok | Authentication, Concurrency |
| `GET /api/groups/{id}/movies` | ok (behoben) | ok | – | ok, gelöschtes Konto offen (#6) | – | Authentication |
| `POST /api/groups/{id}/movies` | ok (behoben) | ok | – | ok, gelöschtes Konto offen (#6) | ok | RequestBody, Authentication, Concurrency |
| `DELETE /api/groups/{id}/movies/{tmdbId}` | – | ok | – | ok, gelöschtes Konto offen (#6) | – | Authentication |
| `POST /api/groups/{id}/proposals` | 501 (noch nicht umgesetzt) | ok | – | ok, gelöschtes Konto offen (#6) | – | Authentication |
| `PUT /api/groups/{id}/proposals/{proposalId}` | 501 (noch nicht umgesetzt) | ok | – | ok, gelöschtes Konto offen (#6) | – | Authentication |
| `PUT /api/groups/{id}/settings` | ok (behoben) | ok | – | ok, gelöschtes Konto offen (#6) | – | RequestBody, Authentication |
| `PUT /api/me` | ok (behoben) | ok | ok | ok, gelöschtes Konto offen (#6) | – | RequestBody, Authentication |
| `GET /api/me` | – | – | – | ok, gelöschtes Konto offen (#6) | – | Authentication |
| `DELETE /api/me` | ok (behoben) | ok | ok | ok, gelöschtes Konto offen (#6) | – | RequestBody, Authentication |
| `PUT /api/me/avatar` | ok (behoben) | ok | ok | ok, gelöschtes Konto offen (#6) | ok | RequestBody, Authentication, Concurrency |
| `GET /api/me/avatar` | – | – | – | ok, gelöschtes Konto offen (#6) | – | Authentication |
| `GET /api/me/badges` | – | – | – | ok, gelöschtes Konto offen (#6) | – | Authentication |
| `PUT /api/me/badges/pins` | ok (behoben) | ok | – | ok, gelöschtes Konto offen (#6) | ok | RequestBody, Authentication, Concurrency |
| `GET /api/me/entries` | ok (behoben) | ok | ok | ok, gelöschtes Konto offen (#6) | – | Authentication, RequestParameter |
| `POST /api/me/entries` | ok (behoben) | ok | – | ok, gelöschtes Konto offen (#6) | ok | RequestBody, Authentication, Concurrency, RequestParameter |
| `PUT /api/me/entries/{id}` | ok (behoben) | ok | – | ok, gelöschtes Konto offen (#6) | – | RequestBody, Authentication |
| `GET /api/me/entries/{id}` | ok (behoben) | ok | – | ok, gelöschtes Konto offen (#6) | – | Authentication |
| `DELETE /api/me/entries/{id}` | – | ok | – | ok, gelöschtes Konto offen (#6) | ok | Authentication, Concurrency |
| `POST /api/me/entries/{id}/rewatch` | ok (behoben) | ok | – | ok, gelöschtes Konto offen (#6) | ok | RequestBody, Authentication, Concurrency |
| `PUT /api/me/password` | ok (behoben) | ok | ok | ok, gelöschtes Konto offen (#6) | – | RequestBody, Authentication |
| `GET /api/me/progress` | – | – | – | ok, gelöschtes Konto offen (#6) | – | Authentication |
| `GET /api/milestones/{key}/image` | ok (behoben) | ok | ok | öffentlich (gewollt, OpenAPI nennt Security) | – | RequestParameter |
| `GET /api/movies/lists/{list}` | ok (behoben) | ok | ok | öffentlich | – | – |
| `GET /api/movies/search` | ok (behoben) | ok | ok | öffentlich | – | RequestParameter |
| `GET /api/movies/{tmdbId}` | ok (behoben) | ok | – | öffentlich | ok | Concurrency |
| `GET /api/movies/{tmdbId}/providers` | ok (behoben) | ok | ok | öffentlich | – | – |
| `GET /api/movies/{tmdbId}/videos` | ok (behoben) | ok | – | öffentlich | – | – |
| `GET /api/people/search` | ok (behoben) | ok | ok | öffentlich | – | – |
| `GET /api/providers` | ok (behoben) | ok | ok | öffentlich | – | – |
| `GET /api/status` | – | – | – | öffentlich | – | – |
| `GET /api/users/search` | ok (behoben) | ok | ok | ok | – | Authentication |
| `GET /api/users/username-available` | ok (behoben) | ok | ok | öffentlich | – | – |

### Offen

| # | Befund | Stand |
|---|---|---|
| 6 | Konto gelöscht, JWT noch gültig: Schreiben ergibt `409`, Lesen `200` mit leeren Daten statt `401` | gebaut in `fix/anmeldung-und-sitzungen-haerten`, nicht gemergt |
| 7 | Dasselbe Refresh-Token zehnmal gleichzeitig ergibt zehn Sitzungen | gebaut in `fix/anmeldung-und-sitzungen-haerten`, nicht gemergt |
| 8 | BCrypt liest nur die ersten 72 Byte; ein Passwort aus 50 „ä“ lässt sich mit jedem Passwort mit denselben ersten 72 Byte anmelden | Produktfrage (Grenze in Byte oder Vor-Hash); Test `login_withPasswordDifferingAfter72Bytes_isRejected` ist bis dahin `@Disabled` |

### Bewusst so

- Pfade und Query mit mehr als 4096 Zeichen lehnt Vert.x mit `414` ab, Bodys über 10 MB mit `413`; beides ohne Fehlerformat, weil die Anfrage JAX-RS nie erreicht.
- Nicht-numerische IDs in Pfaden mit `\d+` passen auf keinen Endpunkt (`404`); IDs über `Long` sind `400`.
- Ein Datum als `[]` liest Jackson als `null`, eine Zahl als Tage seit 1970; Text in Zahlenfeldern (`"4.5"`) wird umgewandelt.
- Bilder von Cosmetics und Meilensteinen sind öffentlich, damit `<img>` sie ohne Token lädt.
- Fünf falsche Anmeldungen sperren auch die Verwaltung 15 Minuten.
