# Offene Fragen an Ani

Fragen, die das Team nicht selbst entscheiden kann. Bis Ani antwortet, gilt die **vorläufige Entscheidung des Product Owners**; sie ist so umgesetzt, dass die App vollständig läuft. Geklärt wird gesammelt, sobald alle Features umgesetzt und getestet sind.

Neue Fragen kommen unten dazu. Beantwortete Fragen wandern mit Antwort und Datum nach „Geklärt“.

| # | Frage | Vorläufige Entscheidung (PO) | Betrifft |
|---|---|---|---|
| 1 | In welcher Reihenfolge sollen die beiden Entwicklungslinien (Avatar/Profil/Geschmacksprofil und Meilensteine/Abzeichen) nach `main`? | Beide Linien werden in `build/zusammenfuehrung-der-entwicklungslinien` zusammengeführt. Die Avatar-Linie behält V9–V20, die Migrationen der Meilenstein-Linie bekommen die nächsten freien Nummern. Neue Features bauen auf dieser Basis auf. | Backend, Frontend |
| 2 | Bewertung mit Sternen (0,5–5) oder mit Punkten (`feature/bewertung-mit-punkten`)? | Sterne bleiben der Standard laut `CLAUDE.md`; der Punkte-Branch wird nicht übernommen, bis Ani entscheidet. | Backend, Frontend |
| 3 | Soll beim Markieren als gesehen ein Pop-up für eigene Listen erscheinen? | Ja, als freiwilliger Schritt nach dem Speichern („Zu einer Liste hinzufügen“), jederzeit überspringbar. | Frontend |
| 4 | Wer sieht eigene Listen? | Standard privat; pro Liste umschaltbar auf „Freunde“ oder „öffentlich“. | Backend, Frontend |
| 5 | Grenzen für eigene Listen? | Höchstens 50 Listen je Person, 500 Filme je Liste, Name 1–60 Zeichen (als `moviesrus.lists.*` konfigurierbar). | Backend |
| 6 | Bekommt die Gruppe einen neuen Einladungscode, wenn ein Mitglied entfernt wird? | Ja, automatisch, damit die entfernte Person nicht mit dem alten Code zurückkommt. Admins sehen einen Hinweis. | Backend, Frontend |
| 7 | Soll die Registrierung bei vergebener E-Mail mit `409` antworten (verrät, dass das Konto existiert)? | `409` bleibt für den Nutzernamen; bei der E-Mail bleibt das jetzige Verhalten, bis Ani entscheidet. | Backend |
| 8 | Sollen andere auf dem Profil Level und XP sehen? | Level ja, genaue XP nein. | Backend, Frontend |
| 9 | „Schuhe 1 löschen“ und „Lederschuhe durch Bild 3 ersetzen“ | Schuhe 1 = Laufschuhe (ausgeschaltet, Träger bekommen weiße Sneaker); Lederschuhe = bisherige Platzhalter, jetzt mit Bild in Braun und Schwarz. | Backend, Frontend |
| 10 | Hintergründe mit Jurassic-Park- und Batman-Logo | Nicht eingebaut (keine geschützten Inhalte). Einbau, sobald Versionen ohne Logo kommen. | Frontend |
| 11 | Neues Logo mit Fledermaus (liegt nur auf `claude/keen-bohr-14u9az`, `CLAUDE.md` nennt den Wolf) übernehmen? | Nicht übernommen; es gilt weiter das Logo mit dem Wolf. Übernahme in einem eigenen Branch, sobald Ani es bestätigt. | Frontend |
| 12 | Soll man Filme auch aus TMDB (Konto-Export) importieren können? Der Platzhalter `/import` nennt TMDB, die Backend-Doku nicht. | Nein; Meilenstein 4 baut Letterboxd, IMDb und Netflix. Der Hinweis auf TMDB fällt aus dem Platzhalter. | Backend, Frontend |
| 13 | Eigene Seite für Personen (Schauspiel, Regie) aus der Suche? | Ja, einfache Seite `/person/:id` mit Foto, Bereich und bekannten Filmen aus TMDB, öffentlich wie der Katalog. | Backend, Frontend |
| 14 | Wo liegt die neue Ebene Gesichtsdetails? Die Vorschau zeigt sie unter Augen, Nase und Mund. | Wie gewünscht: über allem außer der Kopfbedeckung. | Frontend |

### 15. Kopfbedeckungen gesperrt oder im Starter-Set?

- **Frage:** Basecap, Fischerhut, Kopfhörer und Krone waren als Level-Belohnungen geplant. Seit V18 gibt es keine Level-Belohnungen mehr, Cosmetics schalten nur noch Meilensteine frei.
- **Vorläufig entschieden:** Sie sind `MILESTONE` ohne Meilenstein, also gesperrt. Im Editor sind sie sichtbar, lassen sich aber nicht wählen. Verbinden kann sie das Team in der Verwaltung mit einem Meilenstein.
- **Alternative:** vorläufig ins Starter-Set.

### 16. Hintergründe mit erkennbaren Filmszenen

- **Frage:** Drei Avatar-Hintergründe des Teams erinnern deutlich an bekannte Filme, zeigen aber keine Logos:
  - Wüste mit Sandcrawler (Star Wars)
  - Rathausplatz mit Uhrturm (Zurück in die Zukunft)
  - Serverraum mit Code-Regen (Matrix)
- **Vorläufig entschieden:** Sie bleiben als Hommage im Projekt, weil Ani die Bilder für das Studienprojekt geliefert hat.
- **Zu klären:** Ob der Sandcrawler als Figur aus Star Wars ersetzt werden soll, bevor die App öffentlich wird.

### 17. Gewichte im Geschmacksprofil ohne Vorgabe

- **Frage:** Wie stark zählen Signale, für die das Team noch keinen Wert festgelegt hat?
- **Vorläufig entschieden** (alles in `moviesrus.taste.*` und leicht änderbar):

  | Signal | Wert |
  |---|---|
  | Gesehen ohne Bewertung | `+0,3` |
  | Je erneutes Sehen | `+0,25`, höchstens viermal |
  | Watchlist | `+0,5` |
  | Abgebrochen (`DROPPED`) | `−0,5` |

  Eine Bewertung zählt wie in der CLAUDE.md festgelegt `(Punkte − 5) / 5`: 5 Punkte sind neutral, 10 Punkte `+1`, 0 Punkte `−1`.

### 18. Anfragebegrenzung (`429`) für Login, Registrierung und Suche?

- **Vorläufig entschieden:** keine. Gegen das Raten von Passwörtern schützt die Sperre nach 5 Fehlversuchen, und die Fehlversuche werden jetzt atomar gezählt.
- **Alternative:** eine Grenze je IP, z. B. 20 Anfragen pro Minute, mit `429` und `Retry-After`.

### 19. Helles Design in Weiß oder Off-White?

- **Vorläufig entschieden:** Weiß wie bisher, so wie es in der `CLAUDE.md` steht („hell passend zum Logo auf Weiß“).
- **Alternative:** ein leichtes Off-White. Die Design-Richtung der UI/UX-Rolle schlägt das vor, damit Poster und Karten mehr Tiefe bekommen.

### 20. Spotlight auf der Startseite automatisch wechseln?

- **Vorläufig entschieden:** Das Spotlight wechselt alle 7 Sekunden. Es gibt einen sichtbaren Knopf zum Anhalten. Bei Fokus, Hover und „weniger Bewegung“ steht es still (WCAG 2.2.2).
- **Alternative:** Es wechselt nur von Hand.

### 21. Trend-Poster schon auf der Anmeldeseite?

- **Vorläufig entschieden:** Ja. Der Katalog ist ohnehin öffentlich. Die Anmeldeseite zeigt eine Poster-Wand aus `GET /api/movies/trending`. Fällt der Katalog aus, bleibt der ruhige Hintergrund.
- **Alternative:** Die Anmeldeseite lädt nichts, bevor man angemeldet ist.

### 22. Sofort überall abgemeldet?

- **Frage:** Sollen andere Tabs und noch gültige Zugriffstokens beim Abmelden oder nach einem Passwortwechsel sofort enden?
- **Vorläufig entschieden:**
  - Im selben Browser melden sich andere Tabs sofort mit ab (`storage`-Ereignis).
  - Ein schon ausgegebenes Zugriffstoken gilt im Backend bis zu 60 Minuten weiter. Refresh-Tokens werden sofort widerrufen.
- **Alternative:** Das Backend prüft `iat` gegen einen Zeitstempel „Sitzungen beendet am“. Dann enden auch fremde Geräte sofort, dafür kommt bei jeder Anfrage ein Datenbankzugriff dazu.

### 23. HSTS in nginx oder im TLS-Proxy?

- **Vorläufig entschieden:** nginx setzt `Strict-Transport-Security: max-age=31536000; includeSubDomains` selbst. Über HTTP ignorieren Browser den Header.
- **Alternative:** Nur der TLS-Proxy des Betriebs setzt den Header, sobald das Deployment feststeht.

### 24. Passwörter über 72 Byte

- **Frage:** BCrypt liest nur die ersten 72 Byte eines Passworts. Ein Passwort aus 50 „ä“ hat 100 Byte; damit kommt man auch mit jedem anderen Passwort hinein, dessen erste 72 Byte gleich sind.
- **Vorläufig entschieden:** Passwörter dürfen höchstens 72 Byte in UTF-8 haben, sonst antwortet das Backend mit `400` und „Das Passwort ist zu lang.“ Bestehende Hashes bleiben gültig.
  - Der Test dafür ist vorbereitet. Gebaut wird es zusammen mit dem Robustheits-Branch nach dem Reset.
- **Alternative:** Das Passwort vor BCrypt mit SHA-256 hashen. Dann zählen alle Zeichen bis 128, aber dafür müssten sich alle bestehenden Konten neu anmelden bzw. braucht es eine Migration.

### 25. Geschmacksprofil, wenn alle Bewertungen neutral sind

- **Vorläufig entschieden:** Bei nur neutralen Bewertungen (alle 5 Punkte) steht ein eigener Text: „Deine Bewertungen sind bisher alle neutral. Vergib auch mal mehr oder weniger Punkte, dann wird dein Profil schärfer.“
- Im Posterstapel stehen nur Filme mit positiver Wertung.
- **Alternative:** Neutrale Bewertungen zählen leicht positiv, wie „gesehen ohne Bewertung“ (+0,3).

### 26. Gedrückter Knopf im dunklen Design

- **Vorläufig entschieden:** Bei „weniger Bewegung“ wird ein gedrückter Knopf im dunklen Design 10 % heller statt dunkler. Dunkler wäre dort kaum zu sehen. Im hellen Design wird er dunkler.
- **Alternative:** in beiden Designs dunkler.

### 27. Ansage beim Seitenwechsel

- **Vorläufig entschieden:** Screenreader hören nach jedem Seitenwechsel „<Titel> – Seite geöffnet“, englisch „<Titel> – page opened“.
- **Alternative:** nur der Titel.

## Geklärt

| # | Frage | Antwort | Datum |
|---|---|---|---|
| 2 | Sterne oder Punkte? | Punkte von 0 bis 10 statt Sternen. So steht es in den Pull Requests „Avatar in 2D, Verwaltung und Meilensteine“ (Backend #35, Frontend #34); vorhandene Bewertungen werden umgerechnet. | 27.12.2026 |
| 11 | Logo mit Fledermaus? | Ja. Logo und Maskottchen mit Fledermaus sind über Frontend #33 in `main`. | 27.12.2026 |
