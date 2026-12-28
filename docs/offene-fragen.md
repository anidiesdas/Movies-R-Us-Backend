# Offene Fragen an Ani

Fragen, die das Team nicht selbst entscheiden kann. Bis Ani antwortet, gilt die **vorläufige Entscheidung des Product Owners**; sie ist so umgesetzt, dass die App vollständig läuft. Geklärt wird gesammelt, sobald alle Features umgesetzt und getestet sind.

Neue Fragen kommen unten dazu. Beantwortete Fragen wandern mit Antwort und Datum nach „Geklärt“.

## Offen

| # | Frage | Vorläufige Entscheidung (PO) | Betrifft |
|---|---|---|---|
| 9 | „Schuhe 1 löschen“ und „Lederschuhe durch Bild 3 ersetzen“ | Schuhe 1 = Laufschuhe (ausgeschaltet, Träger bekommen weiße Sneaker); Lederschuhe = bisherige Platzhalter, jetzt mit Bild in Braun und Schwarz. | Backend, Frontend |
| 10 | Hintergründe mit Jurassic-Park- und Batman-Logo | Nicht eingebaut (keine geschützten Inhalte). Einbau, sobald Versionen ohne Logo kommen. | Frontend |

### 20. Spotlight auf der Startseite automatisch wechseln?

- **Vorläufig entschieden:** Das Spotlight wechselt alle 7 Sekunden. Es gibt einen sichtbaren Knopf zum Anhalten. Bei Fokus, Hover und „weniger Bewegung“ steht es still (WCAG 2.2.2).
- **Alternative:** Es wechselt nur von Hand.

### 29. Swipe hoch und runter

- **Vorläufig entschieden:** hoch (auf die Watchlist) `+0,5` wie die Watchlist, runter (kein Interesse) `−0,3` wie bisher.
- **Zu klären:** ob das so passt.

### 30. Mindestalter bei der Registrierung

- **Vorläufig entschieden:** mindestens 16 Jahre, weil Art. 8 DSGVO für Kinder unter 16 die Einwilligung der Eltern verlangt. Jüngere bekommen „Du musst mindestens 16 Jahre alt sein.“ Der Wert steht in `moviesrus.auth.min-age` und gilt auch beim Ändern des Geburtsdatums (Branches `feature/vorname-nachname-und-geburtsdatum` und im Frontend `feature/mein-profil-mit-reitern`).
- **Alternative:** 13 Jahre wie in Ländern, die Art. 8 abgesenkt haben (Deutschland hat das nicht), oder gar keine Grenze.

### 31. Privatsphäre und App-Einstellungen als Reiter in „Profil bearbeiten“

- **Vorläufig entschieden:** Weil das Profilmenü nur noch „Profil bearbeiten“ zeigt, stehen Privatsphäre (Sitzungen, Konto löschen) und App-Einstellungen als Reiter neben „Stammdaten“ unter `/profile/edit`. Design und Sprache lassen sich zusätzlich direkt im Profilmenü umschalten.
- **Alternative:** eigene Seite „Einstellungen“ über ein Zahnrad im Kopf von „Mein Profil“.

## Geklärt

| # | Frage | Antwort | Datum |
|---|---|---|---|
| 11 | Logo mit Fledermaus? | Ja. Logo und Maskottchen mit Fledermaus sind über Frontend #33 in `main`. | 27.12.2026 |
| 1 | Reihenfolge der beiden Entwicklungslinien | Erledigt: Beide Linien sind über Backend #35 und #36 und Frontend #34 und #35 in `main`. | 27.12.2026 |
| – | Fairness-Bonus für Gruppenvorschläge? | Entfällt. | 27.12.2026 |
| – | XP für Swipes? | 1 XP je 5 Swipes, höchstens 10 XP am Tag (so schon in `CLAUDE.md`). | 27.12.2026 |
| 2 | Sterne oder Punkte? | Punkte von 0 bis 10 (Backend #35, Frontend #34). | 27.12.2026 |
| 3 | Pop-up nach „gesehen“? | Ja, aber zum **Entfernen**: Steht der Film auf Watchlists, fragt ein Pop-up wie bei Spotify „Aus allen Listen entfernen“ oder zeigt die Listen mit Häkchen, wo er drin ist, zum Abwählen. | 27.12.2026 |
| 4 | Wer sieht eigene Listen? | Standard öffentlich. „+“ legt sofort „Meine Liste #1“ an (die nächste freie Nummer); Name und Sichtbarkeit ändert man später. | 27.12.2026 |
| 5 | Grenzen für Listen | ok: 50 Listen, 500 Filme, Name 1–60 Zeichen. | 27.12.2026 |
| 6 | Einladungscode nach dem Entfernen | Der Code bleibt, aber die entfernte Person kann damit nicht mehr beitreten; zurück kommt sie nur über eine Einladung eines Admins. | 27.12.2026 |
| 7 | Registrierung mit vergebener E-Mail | Hinweis, dass es zu dieser E-Mail schon ein Konto gibt, ohne Nutzernamen, mit der Bitte, sich anzumelden. | 27.12.2026 |
| 8 | Level und XP auf dem Profil | ok: Level ja, genaue XP nein. | 27.12.2026 |
| 12 | Import aus TMDB? | Imports für alle gängigen Tracking-Seiten, die einen Export anbieten. | 27.12.2026 |
| 13 | Personenseite | Ja, `/person/:id`. | 27.12.2026 |
| 14 | Ebene Gesichtsdetails | Über allem außer der Kopfbedeckung, aber auch unter der Kleidung. | 27.12.2026 |
| 15 | Kopfbedeckungen | Alle Cosmetics vorerst ins Starter-Set; Meilensteine ordnet man in der Verwaltung zu. | 27.12.2026 |
| 16 | Hintergründe als Hommage | Bleiben. | 27.12.2026 |
| 18 | Anfragebegrenzung `429` | ok: keine. | 27.12.2026 |
| 19 | Weiß oder Off-White | ok: Weiß. | 27.12.2026 |
| 21 | Poster auf der Anmeldeseite | ok. | 27.12.2026 |
| 22 | Sofort überall abgemeldet | ok: andere Tabs sofort, Zugriffstoken bis 60 Minuten. | 27.12.2026 |
| 23 | HSTS | ok: in nginx. | 27.12.2026 |
| 24 | Passwörter über 72 Byte | `400` mit „Das Passwort ist zu lang.“ | 27.12.2026 |
| 26 | Gedrückter Knopf im dunklen Design | ok: heller. | 27.12.2026 |
| 27 | Ansage beim Seitenwechsel | ok: „<Titel> – Seite geöffnet“. | 27.12.2026 |
| 17, 25, 28 | Gewichte im Geschmacksprofil | Merkmale starten bei 0 (neutral). Jeder gesehene Film `+1`, dazu die Bewertung ab 8 `+3`, 6–7,5 `+1`, 4,5–5,5 `0`, 2,5–4 `−1`, bis 2 `−3`; Watchlist `+0,5`, fällt weg, wenn der Film die Watchlist verlässt; abgebrochen `−2`; je erneutes Sehen `+0,75` ohne Obergrenze. Swipe rechts `+1`, links `−1`, nur bis der Film mit Bewertung in der Liste steht. Die Gewichte zählen relativ zueinander. | 27.12.2026 |
| – | Verfall im Geschmacksprofil | Nur für „Dein Geschmack gerade“, schwächer: Halbwertszeit 365 statt 180 Tage. Zeiträume (Woche, Monat, 6 Wochen, 3 und 6 Monate, Jahr, Lifetime) und Rückblicke zählen alles gleich. | 27.12.2026 |
