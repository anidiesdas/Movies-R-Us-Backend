# Feature-Backlog

Dieses Backlog ist die gemeinsame Arbeitsgrundlage für Backend und Frontend. Es listet **alle** Features: fertige, angefangene, offene und reine Ideen. Ein Feature gilt erst als abgeschlossen, wenn es in allen fünf Testarten geprüft ist (UI/UX, Stabilität, Qualität, Logik, Technik) und die Robustheitstests besteht. Deshalb stehen auch fertige Features in der Umsetzungsreihenfolge.

Stand: 26.12.2026. Quellen: `CLAUDE.md` und `README.md` beider Repositories, `docs/` beider Repositories, `src/router/sitemap.ts`, alle Seiten mit `PagePlaceholder`, die offenen Fragen (`docs/offene-fragen.md` auf `docs/offene-fragen-fuer-ani`) und alle Remote-Branches.

## Lesehilfe

**Stand:**

| Stand | Bedeutung |
|---|---|
| fertig | In Backend und Frontend gebaut, soweit das Feature beide braucht. Kann noch auf einer Linie oder in einem Einzelbranch liegen statt in `main`. |
| teilweise | Ein Teil ist gebaut, z. B. nur das Backend oder nur ein Platzhalter. |
| offen | Steht in Meilensteinen, README oder `CLAUDE.md`, ist aber noch nicht begonnen. |
| nur Idee | Steht nur als Hinweis („folgt später“), in einer offenen Frage oder als Wunsch, ohne festgelegtes Verhalten. |

**Wo es liegt:**

| Kürzel | Branch |
|---|---|
| `main` | in `main` gemergt |
| Avatar-Linie | `feature/avatar-frisuren-brillen-hand-items-schuhe` in beiden Repositories; enthält `feature/admin-verwaltung`, `feature/avatar-2d-mit-farben`, `feature/profilseite-freunde-kommentare`, im Backend `feature/m6-geschmacksprofil-aus-filmliste`, im Frontend `feature/navbar-mit-suche`, `feature/koerper-mit-schatten` und `feature/frisuren-neu-bob-afro-mittellang-dreadlocks-wellen` |
| Meilenstein-Linie | Backend `feature/m8-meilenstein-spider-man`, Frontend `feature/m8-icon-matrix-reihe`; enthält `feature/bewertung-mit-punkten`, `feature/m8-meilensteine-aus-google-sheet`, `refactor/cosmetics-ohne-meilensteine`, `feature/m8-meilenstein-icons`, `feature/m8-abzeichen-anpinnen` und `feature/m8-meilensteine-fuer-level` |
| Zusammenführung | `build/zusammenfuehrung-der-entwicklungslinien` (führt beide Linien zusammen, läuft) |

Spalte **M** ist der Meilenstein aus `CLAUDE.md`; „–“ heißt: außerhalb der Meilensteine entstanden. Spalte **Platzhalter** nennt Medien, die fehlen und vorläufig ersetzt werden (Web Audio API, CC0-Pakete, eigene SVG); die Liste dazu entsteht in `docs/platzhalter.md` des Frontends.

## Konto

| ID | Feature | M | Stand | Wo | Was fehlt | Abhängig von | Platzhalter |
|---|---|---|---|---|---|---|---|
| BL-001 | Registrieren, Login, Refresh, Logout, Sperre nach 5 Fehlversuchen | 2 | fertig | `main` | Testarten; Meilenstein 2 erst abhaken, wenn jeder Fall einen Test hat | – | – |
| BL-002 | Sitzungen härten: Refresh und Sperre atomar, JWT gelöschter Konten überall `401`, Passwortlänge, Cache-Obergrenze | 2 | teilweise | `fix/anmeldung-und-sitzungen-haerten` (Backend) | Review, Einbau in die Zusammenführung | BL-103 | – |
| BL-003 | Refresh-Token zwischen Tabs abstimmen, Weiterleitung absichern | 2 | teilweise | `fix/sitzung-zwischen-tabs-und-weiterleitung` (Frontend) | Review, Einbau | BL-103 | – |
| BL-004 | Profil: Land, eigene Streamingdienste, Registrierungszeitpunkt | 2 | fertig | `main` | Testarten | – | – |
| BL-005 | Eindeutige @-Nutzernamen mit Prüfung beim Tippen | 2 | fertig | `main` | Testarten | – | – |
| BL-006 | Bio im Profil (höchstens 300 Zeichen) | – | fertig | Avatar-Linie | Testarten | BL-103 | – |
| BL-007 | Passwort ändern, überall abmelden, Konto mit allen Daten löschen (Privatsphäre-Seite) | 2 | fertig | `main` | Testarten; Löschen muss jede neue Tabelle mit erfassen | – | – |
| BL-008 | App-Einstellungen: Sprache und Design | – | fertig | `main` | Testarten | – | – |
| BL-009 | Registrierung bei vergebener E-Mail ohne Hinweis auf ein bestehendes Konto | 2 | nur Idee | – | Entscheidung von Ani (offene Frage 7); vorläufig bleibt das jetzige Verhalten | – | – |

## Katalog

| ID | Feature | M | Stand | Wo | Was fehlt | Abhängig von | Platzhalter |
|---|---|---|---|---|---|---|---|
| BL-010 | TMDB-Client mit Zwischenspeicher, v3- und v4-Zugang, `503` bei Ausfall | 3 | fertig | `main` | Testarten | – | – |
| BL-011 | Filmsuche, Startseiten-Listen, Filmdetails, Filmreihen | 3 | fertig | `main` | Testarten | – | – |
| BL-012 | Stöbern ohne Anmeldung | – | fertig | `main` | Testarten | – | – |
| BL-013 | Suche nach Personen und Nutzern in Reitern | – | fertig | `main` | Testarten | – | – |
| BL-014 | Kopfzeile mit Suchfeld wie bei Steam | – | fertig | Avatar-Linie (Frontend) | Testarten | BL-103 | – |
| BL-015 | Filmdetails mit Posterfarben | 3 | fertig | `main` | Testarten (Kontrast in beiden Designs) | – | – |
| BL-016 | Trailer über `youtube-nocookie.com`, erst nach Klick | 3 | fertig | `main` | Testarten | – | – |
| BL-017 | Streaming-Anbieter mit Länderauswahl und JustWatch-Hinweis | 3 | fertig | `main` | Testarten | – | – |
| BL-018 | Personenseite (Schauspiel, Regie, bekannte Filme) | – | nur Idee | – | Verhalten festlegen; laut Frontend-`CLAUDE.md` „gibt es noch nicht“ | – | – |

## Filmliste

| ID | Feature | M | Stand | Wo | Was fehlt | Abhängig von | Platzhalter |
|---|---|---|---|---|---|---|---|
| BL-019 | Watchlist, gesehen, abgebrochen; ändern, löschen; alle Grenzfälle aus Meilenstein 3 | 3 | fertig | `main` | Testarten, Robustheitstests | – | – |
| BL-020 | Gesehen nur mit Datum, eigenes Datumsfeld | 3 | fertig | `main` | Testarten | – | – |
| BL-021 | Nochmal gesehen mit `rewatchCount` und 2 XP | 3 | fertig | `main` | Testarten | – | – |
| BL-022 | XP für Einträge (gesehen 10, bewertet 5), Abzug beim Löschen | 3 | fertig | `main` | Testarten | – | – |
| BL-023 | Bewertung mit 0 bis 10 Punkten statt Sternen | – | teilweise | Meilenstein-Linie | Entscheidung von Ani (offene Frage 2); vorläufig bleiben Sterne | BL-103 | – |
| BL-024 | Reiter „Unbewertet“ in „Meine Filme“ mit schnellem Bewerten | – | teilweise | `feature/unbewertet-in-meine-filme` (Frontend) | Review, Einbau | BL-103 | – |

## Eigene Listen

| ID | Feature | M | Stand | Wo | Was fehlt | Abhängig von | Platzhalter |
|---|---|---|---|---|---|---|---|
| BL-025 | Eigene Listen anlegen, umbenennen, löschen, Filme hinzufügen und entfernen | – | offen | geplant: `feature/eigene-listen` | alles; Grenzen vorläufig 50 Listen, 500 Filme je Liste, Name 1–60 Zeichen (offene Frage 5) | BL-103, BL-106 | – |
| BL-026 | Pop-up „Zu einer Liste hinzufügen“ nach dem Speichern als gesehen, überspringbar | – | offen | – | alles (offene Frage 3) | BL-025 | – |
| BL-027 | Sichtbarkeit je Liste: privat, Freunde, öffentlich | – | offen | – | alles (offene Frage 4) | BL-025, BL-037 | – |
| BL-028 | Sichtbare Listen auf der Profilseite | – | nur Idee | – | Verhalten festlegen | BL-027, BL-036 | – |

## Import und Export

| ID | Feature | M | Stand | Wo | Was fehlt | Abhängig von | Platzhalter |
|---|---|---|---|---|---|---|---|
| BL-029 | CSV-Import Letterboxd (`diary`, `ratings`, `watchlist`) | 4 | offen | Seite `/import` als Platzhalter | Backend und Frontend | BL-103, BL-106 | Beispieldateien in `src/test/resources/entry/` |
| BL-030 | CSV-Import IMDb (`ratings`, Watchlist) über `/find/{imdb_id}` | 4 | offen | – | Backend und Frontend | BL-029 | Beispieldatei |
| BL-031 | CSV-Import Netflix, Serien überspringen | 4 | offen | – | Backend und Frontend | BL-029 | Beispieldatei |
| BL-032 | Unsichere Treffer (unter 80 %) bestätigen; doppelter Import ohne Duplikate | 4 | offen | – | Backend und Frontend; E2E mit Letterboxd-Datei | BL-029 | – |
| BL-033 | Import abschließen: 50 XP je Quelle, Meilenstein „Liste importiert“ | 4 | offen | – | Gutschrift und Regel `LIST_IMPORTED` | BL-029, BL-103 | – |
| BL-034 | Export als CSV | 4 | offen | – | Backend und Frontend | BL-103 | – |
| BL-035 | Import aus TMDB | 4 | nur Idee | Text im Platzhalter `/import` | Backend-Doku nennt TMDB nicht; Verhalten festlegen oder Text anpassen | BL-029 | – |

## Sozial und Profil

| ID | Feature | M | Stand | Wo | Was fehlt | Abhängig von | Platzhalter |
|---|---|---|---|---|---|---|---|
| BL-036 | Profilseite wie bei Steam (`/users/:username`) | – | fertig | Avatar-Linie | Testarten; Befund: zeigt anderen die genauen XP (siehe BL-039) | BL-103 | – |
| BL-037 | Freundschaften: anfragen, annehmen, beenden | – | fertig | Avatar-Linie | Testarten | BL-103 | – |
| BL-038 | Kommentare auf Profilen | – | fertig | Avatar-Linie | Testarten, Robustheitstests (XSS, Länge) | BL-103 | – |
| BL-039 | Sichtbarkeit des Profils: Level ja, genaue XP nein; weitere Einstellungen | – | offen | – | vorläufige Entscheidung (offene Frage 8) umsetzen; Einstellungen „folgen später“ | BL-036 | – |
| BL-040 | Link zum eigenen Profil teilen | – | fertig | `main` | Testarten | – | – |

## Gruppen

| ID | Feature | M | Stand | Wo | Was fehlt | Abhängig von | Platzhalter |
|---|---|---|---|---|---|---|---|
| BL-041 | Gruppen gründen, per Code beitreten, austreten, Admin-Nachfolge | 5 | fertig | `main` | Testarten | – | – |
| BL-042 | Einladung teilen, Einladungslink `/groups?join=CODE` | 5 | fertig | `main` | Testarten | – | – |
| BL-043 | Gruppenfilme hinzufügen und entfernen (Admin) | 5 | fertig | `main` | Testarten | – | – |
| BL-044 | Mitglied entfernen; Bestätigen-Knopf mit „Entfernen“ beschriften | 5 | teilweise | `main`; `fix/bestaetigen-knopf-mitglied-entfernen` (Frontend) | Review und Einbau des Fixes | – | – |
| BL-045 | Neuer Einladungscode, wenn ein Mitglied entfernt wird | 5 | offen | – | alles (offene Frage 6, vorläufig: ja, mit Hinweis für Admins) | BL-044 | – |
| BL-046 | Wertungsmodus setzen (Admin) | 5 | teilweise | `main` | Auswirkung erst mit Gruppenstatistiken (BL-051) prüfbar | BL-051 | – |
| BL-047 | Filmvorschläge der Mitglieder, Admin nimmt an oder lehnt ab | 5 | offen | Endpunkte antworten `501` | Backend und Frontend | BL-103 | – |
| BL-048 | Rollen anderer ändern (Mitglied zum Admin und zurück) | 5 | offen | – | Endpunkt, Oberfläche, README-Tabelle | BL-103 | – |

## Statistiken

| ID | Feature | M | Stand | Wo | Was fehlt | Abhängig von | Platzhalter |
|---|---|---|---|---|---|---|---|
| BL-049 | Eigene Statistiken `/api/me/stats`: Genres, Bewertungen, Laufzeit, Verlauf | 5 | offen | Seite `/stats` als Platzhalter | Backend; Frontend wie stats.fm mit Zeitraum (gesamt, 6 Monate, 4 Wochen) und Kategorien (Filme, Filmreihen, Personen, Genres); Chart.js fehlt noch | BL-103, BL-106 | – |
| BL-050 | Zahlen in „Meine Filme“ aus dem Backend statt im Store gerechnet | 5 | teilweise | `main` (Store rechnet selbst) | auf `/api/me/stats` umstellen | BL-049 | – |
| BL-051 | Gruppenstatistiken nach Wertungsmodus | 5 | offen | – | Backend und Frontend | BL-049 | – |
| BL-052 | Geschmacks-Match und Geschmackszwilling | 9 | offen | – | Backend und Frontend; Meilenstein „90 % Geschmacks-Match“ | BL-056, BL-058 | – |
| BL-053 | Geschmackslandkarte für Person und Gruppe, Ton standardmäßig aus, klassische Statistik daneben | 9 | offen | – | Backend `taste-map`; Frontend mit PixiJS und Howler.js (fehlen noch) | BL-049 | Gebäude und Figuren je Genre (eigene SVG), Klänge je Gebiet (CC0 oder Web Audio API) |
| BL-054 | Rückblicke Monat und Jahr per Scheduler (1. um 03:00, `Europe/Berlin`) | 9 | offen | – | Backend mit Tabelle `recaps`; Highlight in der Timeline | BL-049, BL-074 | – |
| BL-055 | Rückblick als Story: Übergänge, Ton, interaktive Fragen, Karte 1080 × 1920 zum Teilen | 9 | offen | Seite `/recap/:period` als Platzhalter | Frontend mit Canvas und Web Share API, Download als PNG | BL-054 | Klänge und Übergangsmusik (Web Audio API) |

## Entdecken

| ID | Feature | M | Stand | Wo | Was fehlt | Abhängig von | Platzhalter |
|---|---|---|---|---|---|---|---|
| BL-056 | Geschmacksprofil aus der Filmliste (`/api/me/taste-profile`) | 6 | teilweise | Backend: Avatar-Linie; Frontend: `feature/m6-geschmacksprofil-aus-filmliste` (nicht auf der Linie) | Frontend einbauen; Swipes, Duelle und Trailer-Signale fließen noch nicht ein | BL-103 | – |
| BL-057 | Onboarding-Checkliste: Avatar, dann Import oder Swipe; 50 XP und Meilenstein beim Abschluss | 6 | teilweise | Seite `/onboarding` als Platzhalter, Avatar-Schritt fertig | Checkliste, Abschluss, XP, Regel `ONBOARDING_FINISHED`, Timeline-Highlight | BL-058, BL-029 | – |
| BL-058 | Onboarding-Swipe: 30 Karten, etwa 5 Filmreihen, Kandidaten aus `popular` und `top_rated` | 6 | offen | Seite `/onboarding/swipe` als Platzhalter | Backend (`swipes`, Karten-Auswahl), Frontend mit vier Gesten, Tasten und Knöpfen | BL-056 | – |
| BL-059 | Swipes ins Geschmacksprofil, 1 XP je Swipe (höchstens 50 am Tag) | 6 | offen | – | Gewichte laut Standardwerten, Halbwertszeit; Meilenstein „100 Filme geswipt“ | BL-058 | – |
| BL-060 | Entdecken mit Stimmungs-Picker und Vorschlägen, Filter auf eigene Dienste | 6 | offen | Seite `/discover` als Platzhalter | `/api/discovery/suggestions?mood=` und Oberfläche | BL-056 | – |
| BL-061 | Glücksrad über Watchlist oder Gruppenfilme | 6 | offen | – | Frontend | BL-060 | Klang beim Drehen (Web Audio API) |
| BL-062 | „Dies oder das“ (früher Duelle) mit Elo (Start 1500, K 32), persönliche Rangliste, ohne XP; dazu die Tierlist (siehe „Minispiele“ unten) | 6 | offen | Seiten `/this-or-that` und `/tier-list` als Platzhalter | Backend und Frontend; Signal ins Profil; Meilenstein „50 Duelle“ umbenennen | BL-056 | – |
| BL-063 | Scan per Texterkennung im Browser, Zuordnung über `/api/me/scan` | 6 | offen | Seite `/scan` als Platzhalter | Backend und Frontend (Tesseract.js fehlt noch); Meilenstein „Film gescannt“ | BL-103 | Beispielfotos für Tests (selbst erstellt) |
| BL-064 | Trailer-Feed mit Signalen (angesehen, übersprungen, gemerkt), 2 XP fürs Merken | 7 | offen | Seite `/trailers` als Platzhalter | Backend und Frontend; Meilenstein „25 Trailer gemerkt“ | BL-056 | – |
| BL-065 | Gruppenvorschläge für alle: Schwelle 0,6, sortiert nach dem niedrigsten Wert | 7 | offen | – | Backend und Frontend | BL-056 | – |
| BL-066 | Fairness-Bonus aus den letzten drei Filmabenden | 7 | offen | – | Backend | BL-065, BL-079 | – |
| BL-067 | Gruppen-Match live per SSE (Stapel aus 20 Vorschlägen) | 7 | offen | – | Backend und Frontend; Test mit zwei Browser-Kontexten; Meilenstein „erster Match“ | BL-065 | Klang beim Match (Web Audio API) |

## Gamification

| ID | Feature | M | Stand | Wo | Was fehlt | Abhängig von | Platzhalter |
|---|---|---|---|---|---|---|---|
| BL-068 | XP und Level (`50 × n × (n − 1)`), XP-Toast | 2 | fertig | `main` | Testarten | – | – |
| BL-069 | Fortschrittsseite: Level, Balken, Felder der aktuellen Welt | 8 | fertig | `main` | Testarten | – | – |
| BL-070 | Abzeichen mit Fortschritt | 8 | fertig | beide Linien | Testarten | BL-103 | – |
| BL-071 | Meilensteine aus dem Google Sheet, Level-Meilensteine, Spider-Man | 8 | fertig | Meilenstein-Linie | Testarten, Grenzfälle je Regel mit genauen Zahlen | BL-103 | – |
| BL-072 | Icons der Meilensteine, in der Verwaltung austauschbar | 8 | fertig | Meilenstein-Linie | Testarten | BL-103 | – |
| BL-073 | Bis zu drei Abzeichen im Profil anpinnen | 8 | fertig | Meilenstein-Linie | Testarten | BL-103 | – |
| BL-074 | Timeline-Highlights (`/api/me/timeline`) | 8 | offen | – | Tabelle, Endpunkt, Anzeige auf dem Spielfeld | BL-103 | – |
| BL-075 | Spielfeld mit zehn Welten, Belohnungsfeld alle 5 Level, Avatar läuft zum neuen Feld | 8 | teilweise | `main` zeigt die Felder der aktuellen Welt | ganzes Brett, Weltwechsel, Animation | BL-074 | Grafiken der zehn Welten (eigene SVG) |
| BL-076 | Versteckte Erfolge | 8 | teilweise | Meilenstein-Linie (Spalte Hidden im Sheet) | Anzeige prüfen; Frontend der Avatar-Linie sagt noch „kommen später“ | BL-103 | – |
| BL-077 | Noch nicht erreichbare Meilensteine anschließen: Onboarding, Liste importiert, Film gescannt, 100 Swipes, 50 Duelle, 25 Trailer, erster Match, 90 % Geschmacks-Match, Challenge, erster Filmabend, 10 Filmabende, erster Quizsieg, perfektes Quiz | 8 | offen | Meilenstein-Linie (stehen mit `available = false` bzw. ohne Regel) | je Regel mit ihrem Feature | jeweiliges Feature | – |
| BL-078 | Cosmetics wieder mit Meilensteinen und Level-Belohnungen verbinden | 8 | nur Idee | Verbindungen per `V18` gelöst | macht das Team in der Verwaltung; prüfen, dass gesperrte Teile nicht speicherbar sind | BL-103 | – |
| BL-079 | Gruppen-Challenges aus Vorlagen, Fortschritt, 100 XP | 8 | offen | – | Backend und Frontend; Meilenstein „Challenge geschafft“ | BL-051 | – |
| BL-080 | Verwaltung für Meilensteine, Abzeichen und Cosmetics (`/admin`) | 8 | fertig | beide Linien | Testarten, Robustheitstests (Upload, Rechte) | BL-103 | – |

## Avatar

| ID | Feature | M | Stand | Wo | Was fehlt | Abhängig von | Platzhalter |
|---|---|---|---|---|---|---|---|
| BL-081 | Avatar-Editor, 25 XP für den ersten Avatar | 2 | fertig | `main` | Testarten | – | – |
| BL-082 | Avatar im 2D-Stil in 17 Ebenen: Haut-, Haar- und Augenfarbe, Augen, Brauen, Nasen, Münder mit Reglern, Figur mit Schatten | 8 | fertig | Avatar-Linie | Testarten | BL-103 | – |
| BL-083 | Frisuren (20, mit Filtern), Outfits, Schuhe, Kopfbedeckungen, Brillen, Hand-Items, Hintergründe, gespeicherte Outfits | 8 | fertig | Avatar-Linie | Testarten | BL-103 | – |
| BL-084 | Ebene Gesichtsdetails (Sommersprossen, rosige Wangen, Falten, Wangen mit Sommersprossen, Pflaster und Leberfleck), über allem außer der Kopfbedeckung | 8 | offen | Bilder liegen beim Team bereit | Ebene, Migration, Editor | BL-103 | – |
| BL-085 | Neue Accessoires von Ani | 8 | nur Idee | – | Lieferung abwarten, dann einbauen | BL-103 | vorläufig vorhandene Teile |
| BL-086 | Aura, Begleiter, Rahmen und Status-Bubble mit eigenen Grafiken; Hintergründe ohne geschützte Logos | 8 | teilweise | Platzhalter-Teile vorhanden | Grafiken; zwei Hintergründe warten auf Versionen ohne Logo (offene Frage 10) | BL-103 | eigene SVG |
| BL-087 | Avatar und Level anderer Personen in Mitgliederliste, Gruppen-Match und Raum | 8 | teilweise | Profilseite zeigt den Avatar (Avatar-Linie) | Mitgliederliste zeigt noch Initialen | BL-103 | – |

## Räume (Großbild-Modus)

| ID | Feature | M | Stand | Wo | Was fehlt | Abhängig von | Platzhalter |
|---|---|---|---|---|---|---|---|
| BL-088 | Raum öffnen und beitreten: Code, QR-Code, Knopf; SSE; Ablauf nach 30 Minuten; höchstens 20 Personen | 7 | offen | Seiten `/screen/:code` und `/join/:code` als Platzhalter (Beispielcode `KINO42`) | Backend im Speicher, Frontend; Paket `qrcode` fehlt noch | BL-103 | – |
| BL-089 | Fernbedienung am Handy, Gäste mit Anzeigenamen, Neuverbindung nach 1, 2, 5, dann alle 10 Sekunden | 7 | offen | – | Frontend | BL-088 | – |
| BL-090 | Live-Abstimmung im Raum („schauen“ oder „lieber nicht“) und Gruppen-Match auf dem großen Bildschirm | 7 | offen | – | Backend und Frontend | BL-088, BL-067 | Klänge (Web Audio API) |
| BL-091 | Poster-Quiz: 10 Runden, 6 Schärfestufen, vier Titel zur Wahl, Punkte, XP für Platz 1 bis 3 | 8 | offen | – | Backend (`quiz_results`), Frontend; E2E mit einem Bildschirm und zwei Handys; Meilensteine Quizsieg und perfektes Quiz | BL-088 | Countdown- und Ergebnisklänge (Web Audio API) |

## Filmabende und Termine

| ID | Feature | M | Stand | Wo | Was fehlt | Abhängig von | Platzhalter |
|---|---|---|---|---|---|---|---|
| BL-092 | Filmabende ankündigen, zu- und absagen | 10 | offen | – | Backend und Frontend | BL-103 | – |
| BL-093 | Filmabend als `.ics`, abonnierbarer Kalender-Link | 10 | offen | – | Backend und Frontend | BL-092 | – |
| BL-094 | Freie Abende manuell im Wochenraster (3 Wochen, 18–24 Uhr) | 10 | offen | – | Backend und Frontend | BL-092 | – |
| BL-095 | Google- und Microsoft-Kalender (nur frei oder belegt, Tokens verschlüsselt) | 10 | offen | – | Backend mit OAuth, Frontend; Tests mit WireMock | BL-094 | Ohne OAuth-Apps nur manuelle Eingabe |
| BL-096 | Besten Abend vorschlagen (`free-slots`, nächste 21 Tage) | 10 | offen | – | Backend und Frontend | BL-094 | – |
| BL-097 | Filmabend: 30 XP, Meilensteine, Timeline-Highlight „erster Filmabend“ | 10 | offen | – | Gutschrift nach dem Termin, Regeln | BL-092, BL-074 | – |

## Optional

| ID | Feature | M | Stand | Wo | Was fehlt | Abhängig von | Platzhalter |
|---|---|---|---|---|---|---|---|
| BL-098 | KI-Wünsche als Freitext (Gemini), abschaltbar | 11 | offen | – | Backend und Frontend; ohne Schlüssel unsichtbar | BL-060 | Antworten per WireMock |
| BL-099 | KI-Begründung zu Vorschlägen | 11 | offen | – | Backend und Frontend | BL-098 | Antworten per WireMock |
| BL-100 | Scan-Zuordnung mit Gemini verbessern | 11 | nur Idee | – | Verhalten festlegen | BL-063, BL-098 | – |
| BL-101 | In-App-Benachrichtigungen per SSE | 11 | offen | – | Backend und Frontend; abschaltbar | BL-103 | Hinweiston (Web Audio API) |
| BL-102 | Web Push | 11 | offen | – | Backend und Frontend | BL-101 | – |

## Querschnitt

| ID | Feature | M | Stand | Wo | Was fehlt | Abhängig von | Platzhalter |
|---|---|---|---|---|---|---|---|
| BL-103 | Zusammenführung der Avatar- und der Meilenstein-Linie | – | teilweise | Zusammenführung | beide Linien nutzen `V16`–`V20` doppelt; Avatar-Linie behält `V9`–`V20`, die Meilenstein-Linie bekommt die nächsten Nummern (offene Frage 1) | – | – |
| BL-104 | Konventionen, Grundgerüst, Linter und Zusatzprüfungen (SpotBugs, ArchUnit, JaCoCo, markdownlint) | 0 | fertig | `main` | laufend bei jeder Änderung | – | – |
| BL-105 | CI härten: Workflow-Rechte, Actions pinnen, Checkout ohne Zugangsdaten | 0 | teilweise | `ci/workflow-rechte-und-actions-pinnen` (beide) | Review, Einbau | – | – |
| BL-106 | Alle Endpunkte der README als Resource mit `501` und Beispiel-DTOs; Mock-Handler im Frontend für alle | 1 | teilweise | `main` und Linien: `auth`, `user`, `catalog`, `entry`, `group`, `gamification`, `social`, Geschmacksprofil | Resources für Import, Export, Scan, Statistiken, Entdecken, Räume, Challenges, Quiz, Filmabende, KI, Benachrichtigungen; danach Typen neu erzeugen | BL-103 | – |
| BL-107 | Gerüst mit Seitenplan, alle Routen erreichbar, Platzhalter-Seiten | 1 | fertig | `main` | bei jeder neuen Seite `sitemap.ts` und `docs/seitenplan.md` nachziehen | – | – |
| BL-108 | Deutsch und Englisch, Datumsformat je Sprache | – | fertig | `main` | Testarten für jede neue Seite | – | – |
| BL-109 | Dunkles Design als Standard, helles Design in Off-White | – | fertig | Avatar-Linie (Frontend) | Testarten | BL-103 | – |
| BL-110 | Fluides Layout vom Handy bis zum Fernseher | – | teilweise | `feature/fluides-layout-alle-bildschirme` (Frontend) | Review, Einbau | BL-103 | – |
| BL-111 | Barrierefreiheit: Fokus, weniger Bewegung, kaputte Bilder, Labels | – | fertig | `main` | Prüfung bei jeder neuen Seite | – | – |
| BL-112 | PWA installierbar | – | teilweise | `main` (`vite-plugin-pwa` eingerichtet) | Installation und Verhalten ohne Netz prüfen | – | – |
| BL-113 | Sicherheits-Header und Content-Security-Policy im nginx | – | teilweise | `fix/sicherheits-header-nginx` (Frontend) | Review, Einbau | – | – |
| BL-114 | Neues Logo mit Fledermaus als Maskottchen | – | teilweise | `claude/keen-bohr-14u9az` (Frontend) | Branchname verstößt gegen `KONVENTIONEN.md`; `CLAUDE.md` nennt noch den Wolf; Entscheidung von Ani | – | – |
| BL-115 | Design-Durchgang mit Impeccable | – | teilweise | Kritik läuft; Umsetzung geplant in `fix/design-durchgang-impeccable` | Befunde umsetzen und erneut prüfen | BL-103 | – |
| BL-116 | Testmatrix mit fünf Testarten und Lückentests | – | teilweise | `build/teststrategie-und-testluecken` (pausiert) | fertigstellen, je Feature eine Zeile | BL-103 | – |
| BL-117 | Robustheits- und Stresstests für alle Features: ungültige Syntax, Grenzwerte, XSS, Rechte, Gleichzeitigkeit, Last; im Browser und auf dem Server | – | teilweise | Rolle `robustheitstests` in `build/projektteam-agenten` | rückwirkend für alle fertigen Features, danach je neuem Feature | – | – |
| BL-118 | Liste der Platzhalter-Medien `docs/platzhalter.md` | – | offen | – | Liste anlegen und mit jedem Feature pflegen | – | – |

## Umsetzungsreihenfolge

Die Reihenfolge folgt den Abhängigkeiten. Fertige Features stehen in Schritt 2, weil sie noch die fünf Testarten und die Robustheitstests brauchen. Befunde aus jeder Prüfung gehen vor das nächste Feature.

| Nr. | ID | Feature | Warum hier |
|---|---|---|---|
| 1 | BL-103 | Zusammenführung der Linien | Basis für fast alles; Migrationsnummern klären |
| 2 | BL-002 | Sitzungen härten (Backend) | Sicherheitsfix, fertig gebaut |
| 3 | BL-003 | Sitzung zwischen Tabs (Frontend) | Sicherheitsfix, fertig gebaut |
| 4 | BL-113 | Sicherheits-Header im nginx | Sicherheitsfix, fertig gebaut |
| 5 | BL-105 | CI härten | schützt alle weiteren Pull Requests |
| 6 | BL-044 | Bestätigen-Knopf beim Entfernen | kleiner Fix, fertig gebaut |
| 7 | BL-116 | Testmatrix | Grundlage für die Prüfung aller Features |
| 8 | BL-117 | Robustheitstests rückwirkend | fertige Features absichern |
| 9 | BL-118 | Platzhalter-Liste | nötig, bevor Features mit Klängen und Grafiken starten |
| 10 | BL-106 | Alle Endpunkte mit `501`, alle Mocks | Vertrag für alle folgenden Features |
| 11 | BL-039 | Profil ohne genaue XP für andere | Befund an einem fertigen Feature |
| 12 | BL-056 | Geschmacksprofil im Frontend einbauen | Backend fertig; Basis für Entdecken |
| 13 | BL-110 | Fluides Layout einbauen | fertig gebaut, betrifft jede Seite |
| 14 | BL-024 | Reiter „Unbewertet“ einbauen | fertig gebaut |
| 15 | BL-115 | Impeccable-Durchgang | Design vor neuen Seiten vereinheitlichen |
| 16 | BL-001, BL-004, BL-005, BL-006, BL-007, BL-008, BL-010, BL-011, BL-012, BL-013, BL-014, BL-015, BL-016, BL-017, BL-019, BL-020, BL-021, BL-022, BL-036, BL-037, BL-038, BL-040, BL-041, BL-042, BL-043, BL-068, BL-069, BL-070, BL-071, BL-072, BL-073, BL-080, BL-081, BL-082, BL-083, BL-104, BL-107, BL-108, BL-109, BL-111 | Abnahme aller fertigen Features in fünf Testarten | Befunde vor neuen Features |
| 17 | BL-025, BL-026, BL-027 | Eigene Listen mit Pop-up und Sichtbarkeit | Plan läuft, braucht nur Filmliste und Freunde |
| 18 | BL-029 … BL-034 | Import und Export (Meilenstein 4) | braucht nur die Filmliste |
| 19 | BL-049, BL-050, BL-051, BL-046 | Statistiken und Gruppenstatistiken (Meilenstein 5) | Basis für Rückblicke, Landkarte, Challenges |
| 20 | BL-045, BL-047, BL-048 | Einladungscode neu, Filmvorschläge, Rollen ändern | schließen Meilenstein 5 ab |
| 21 | BL-058, BL-059, BL-057 | Onboarding-Swipe, Swipes, Checkliste | Meilenstein 6; braucht Geschmacksprofil und Import |
| 22 | BL-060, BL-061 | Vorschläge mit Stimmung, Glücksrad | Meilenstein 6 |
| 23 | BL-062 | „Dies oder das“ und Tierlist | Meilenstein 6 |
| 24 | BL-063 | Scan | Meilenstein 6 |
| 25 | BL-084, BL-086, BL-087 | Gesichtsdetails, Grafiken, Avatare anderer | Avatar vervollständigen |
| 26 | BL-064 | Trailer-Feed | Meilenstein 7 |
| 27 | BL-065, BL-067 | Gruppenvorschläge, Gruppen-Match | Meilenstein 7 |
| 28 | BL-088, BL-089, BL-090 | Räume, Fernbedienung, Live-Abstimmung | Meilenstein 7; braucht Gruppen-Match |
| 29 | BL-074, BL-075, BL-076 | Timeline, Spielfeld, versteckte Erfolge | Meilenstein 8 |
| 30 | BL-079 | Challenges | Meilenstein 8; braucht Gruppenstatistiken |
| 31 | BL-091 | Poster-Quiz | Meilenstein 8; braucht Räume |
| 32 | BL-052, BL-053 | Geschmacks-Match, Geschmackslandkarte | Meilenstein 9 |
| 33 | BL-054, BL-055 | Rückblicke mit Story | Meilenstein 9; braucht Statistiken und Timeline |
| 34 | BL-092 … BL-097 | Filmabende und Termine | Meilenstein 10 |
| 35 | BL-066 | Fairness-Bonus | braucht Filmabende |
| 36 | BL-077, BL-078 | Restliche Meilensteine und Cosmetics verbinden | erst, wenn alle Regeln ein Feature haben |
| 37 | BL-098, BL-099, BL-101, BL-102 | KI und Benachrichtigungen | optional, Meilenstein 11 |
| 38 | BL-085 | Neue Accessoires von Ani | sobald geliefert, jederzeit einschiebbar |
| 39 | BL-009, BL-018, BL-023, BL-028, BL-035, BL-100, BL-112, BL-114 | Ideen und offene Entscheidungen | am Ende mit Ani klären, vorläufig wie der PO entscheidet |

## Ausführliche Beschreibungen

Einzelne Features sind hier genauer beschrieben, als die Tabellen es erlauben.

### Minispiele

Extras zum Spaß, erreichbar über „Meine Filme“. Sie bringen keine XP und ersetzen nicht die Bewertung mit 0 bis 10 Punkten. Beide Seiten gibt es im Frontend schon als Platzhalter. Geplant für Meilenstein 6.

#### Dies oder das

**Idee:** Die App zeigt zwei zufällige Filme, die man gesehen hat, und man tippt den besseren an. Aus vielen Entscheidungen entsteht eine persönliche Rangliste. Man spielt allein, niemand tritt gegen eine andere Person an (deshalb nicht mehr „Duell“).

- Nur eigene gesehene Filme, nie zweimal hintereinander dasselbe Paar
- „Überspringen“, wenn man sich nicht entscheiden kann oder will
- Die Rangliste (Elo) ist im Profil sichtbar, aber nur für einen selbst
- Die Wahl fließt leicht ins Geschmacksprofil ein
- Unter zwei gesehenen Filmen: Hinweis mit Link zur Suche statt eines leeren Spiels
- Bedienbar per Tippen, Tastatur (Pfeil links und rechts) und Screenreader

**Technik:** Tabellen `movie_comparisons` und `movie_ranks`; `GET` und `POST /api/me/comparisons`, Rangliste mit eigenem Endpunkt; Seite `/this-or-that`.

**Fertig, wenn:** Paare wirklich zufällig kommen, die Rangliste nach jeder Wahl stimmt, ein doppelter Klick nur einmal zählt und keine XP gutgeschrieben werden.

#### Tierlist

**Idee:** Wer lieber selbst sortiert, baut eine Tierlist wie bei einem Tierlist-Maker: Filme in die Stufen S, A, B, C und D ziehen.

- Mehrere Listen mit eigenem Titel, z. B. „Horrorfilme“ oder „Marvel“
- Namen der Stufen änderbar; jeder Film höchstens einmal je Liste
- Nur eigene gesehene Filme; wird ein Film aus „Meine Filme“ gelöscht, verschwindet er auch aus den Listen
- Ziehen mit Maus und Finger, dazu Knöpfe als Alternative für die Tastatur
- Ändert weder die Rangliste noch das Geschmacksprofil
- Später denkbar: als Bild teilen

**Technik:** Tabelle `tier_lists` (JSON: Stufe → Filme in Reihenfolge); `GET`, `POST /api/me/tier-lists` und `GET`, `PUT`, `DELETE /api/me/tier-lists/{id}`; Seite `/tier-list`.

**Fertig, wenn:** Reihenfolge und Stufen nach dem Neuladen gleich bleiben, alles ohne Ziehen bedienbar ist und fremde Listen `404` ergeben.

### Design

#### Avatar-Editor kompakter

**Idee:** Auf Wunsch des Teams soll der Avatar-Editor deutlich kompakter werden. Heute muss man zu viel scrollen, und der Platz wird schlecht genutzt.

- **Weniger scrollen:** Vorschau, Ebenen und Auswahl passen am Desktop möglichst auf einen Bildschirm, am Handy mit deutlich weniger Scrollen als heute
- **Filter besser platzieren:** Die Filter (Alle · Freigeschaltet · Gesperrt, Frisur-Filter) wirken unschön platziert; sie sollen sich ruhig und platzsparend einfügen, z. B. in einer Zeile mit der Überschrift oder als einklappbare Leiste
- **Schmalere Regler:** Die Schieberegler für Augen, Augenbrauen, Nase, Mund und Brille nehmen zu viel Platz ein; sie sollen enger stehen, z. B. zwei nebeneinander oder in einer kompakten Gruppe
- **Keine Lücken:** Abstände überall prüfen und vereinheitlichen, besonders zwischen Vorschau und „Avatar speichern“ und zwischen den Abschnitten der Auswahl
- **Breite am Desktop nutzen:** Am Desktop soll der horizontale Platz besser genutzt werden, z. B. Vorschau links, Ebenen als senkrechte Leiste, Auswahl mit mehr Kacheln je Reihe rechts

**Fertig, wenn:** Am Desktop (1280 × 800) Vorschau, Speichern-Knopf und die erste Reihe der Auswahl ohne Scrollen sichtbar sind, am Handy (390 × 844) die Vorschau und die Ebenen-Leiste auf den ersten Bildschirm passen und es keine leeren Flächen ohne Zweck mehr gibt. Bedienung mit Tastatur, `prefers-reduced-motion`, WCAG AA und beide Sprachen bleiben wie bisher.

### Weitere Designs neben Hell und Dunkel

Auftrag an die Rolle `ui-ux-experte`, danach Bau durch `frontend-entwickler`. Heute gibt es Hell, Dunkel und „wie das System“; im Profilmenü stehen sie als kompakte Umschaltleiste mit Sonne, Mond und Bildschirm.

- **Idee:** einige weitere Designs zur Wahl, zum Beispiel ein Kino-Design (tiefes Rot, Samt), ein hoher Kontrast und ein Design in Pastell. Welche es werden, wie sie heißen und wie sie aussehen, entwirft die UI/UX-Rolle selbst, passend zur Design-Richtung „modern und lebendig“.
- **Technik:** jedes Design ist ein eigener Satz Design-Tokens unter `:root[data-theme='…']` in `tokens.css`; der Store `settings` merkt sich die Wahl wie bisher auf dem Gerät. Posterfarben in Filmdetails und beim Swipen bleiben unabhängig davon.
- **Bedienung:** Im Profilmenü bleiben nur Hell, Dunkel und System, damit es kompakt bleibt; alle Designs wählt man in den App-Einstellungen, mit kleiner Vorschau je Design.
- **Fertig, wenn:** jedes Design auf allen Seiten WCAG AA erreicht (Text, Fokus, Ränder von Eingabefeldern mindestens 3:1), das gewählte Design vor dem ersten Zeichnen gesetzt ist (kein Aufblitzen) und die Content-Security-Policy unverändert gilt.

### Serien

Heute verfolgt die App nur Filme. Serien kommen dazu, getrennt von den Filmen.

- **Einträge:** eine Serie als gesehen, angefangen oder auf der Watchlist, mit Staffeln und Folgen; TMDB liefert Serien, Staffeln und Folgen (`/tv/{id}`, `/tv/{id}/season/{n}`).
- **Statistik getrennt:** eigene Zahlen für Filme und für Serien, dazu wie viele Serien und wie viele Folgen man gesehen hat.
- **Watchlist als Kreisdiagramm:** Anteil von Filmen und Serien auf der Watchlist, mit Zahl und Anteil als Textalternative.
- **Offen:** ob Serien XP, Abzeichen und Geschmacksprofil beeinflussen und wie der Netflix-Import Serienzeilen dann behandelt (heute übersprungen).
- **Fertig, wenn:** Film- und Serienzahlen nie vermischt werden, jede Zahl mit einer Beispielliste genau stimmt und Suche und Detailseite Serien zeigen.

### Filmstatistik im Spielstil

Auftrag an die Rolle `ui-ux-experte`, danach Bau durch `frontend-entwickler`. Ersetzt in „Meine Filme“ die bisherige Übersicht aus Zahlen mit Balken „von – bis“.

**Idee:** Die Übersicht wirkt wie die Profilseite eines Spiele-Trackers: eine große Kennzahl, daneben eine Verteilung, darunter wenige starke Werte und eine Liste der letzten „Runden“. Ein Screenshot eines Spiele-Trackers diente nur als Anregung für Aufbau und Möglichkeiten; sein Aussehen wird **nicht** übernommen. Gestaltung, Namen und Darstellung entwirft die UI/UX-Rolle selbst, passend zur Design-Richtung „modern und lebendig“ und zu den Design-Tokens.

- **Verteilung gesehen und Watchlist:** zum Beispiel als Ring oder geteilter Balken. Ein Film, der gesehen ist und zusätzlich auf einer Watchlist steht (etwa in einer eigenen Liste), zählt **nur als gesehen**, nie doppelt.
- **Hauptzahl:** die Anzahl gesehener Filme (an der Stelle, an der ein Spiele-Tracker „Siege“ zeigt). Niederlagen, Kills, Tode und Ähnliches gibt es nicht.
- **Durchschnittsbewertung** aus 0 bis 10 Punkten, nur über bewertete Filme; ohne Bewertung steht „–“ statt 0.
- **Volltreffer:** wie viele Filme 10 von 10 Punkten bekommen haben (an der Stelle, an der ein Spiele-Tracker „Headshots“ zeigt). Den Namen legt die UI/UX-Rolle fest; er muss zu Filmen passen und auf Deutsch und Englisch funktionieren.
- **Zuletzt gesehen** (statt „Recent Matches“): die letzten gesehenen Filme mit Poster, Genre, Laufzeit und Bewertung, neueste zuerst nach `watchedOn`. Jede Zeile ist ein Link zur Detailseite des Films (`/movie/:tmdbId`).
- Leere Zustände: ohne gesehene Filme ein Hinweis mit Link zur Suche statt Nullen.
- Barrierefreiheit: Diagramme haben eine Textalternative (Zahl und Anteil), Kontrast mindestens WCAG AA, Bewegung nur über `transform` und `opacity` und mit `prefers-reduced-motion`.

**Technik:** Vorerst rechnet der Store `entries` die Werte aus der geladenen Filmliste aus (wie bisher die Zahlen in „Meine Filme“); Genre und Laufzeit kommen aus dem Katalog. Sobald es Statistik-Endpunkte gibt (Meilenstein 5), liefert das Backend die Werte.

**Fertig, wenn:** jede Zahl mit einer Beispiel-Filmliste genau stimmt (auch ein Film, der gesehen und auf einer Watchlist ist, zählt einmal), alle Zeilen unter „Zuletzt gesehen“ zur richtigen Detailseite führen und die Ansicht vom Handy bis zum Fernseher in beiden Designs und beiden Sprachen funktioniert.
