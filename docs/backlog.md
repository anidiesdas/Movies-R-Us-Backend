# Backlog

Ideen, die entschieden, aber noch nicht gebaut sind. Reihenfolge und Meilensteine stehen in der [`CLAUDE.md`](../CLAUDE.md), die Standardwerte (Zahlen, Stufen, Grenzen) dort unter „Standardwerte“. Was fertig ist, wird hier entfernt.

## Minispiele

Extras zum Spaß, erreichbar über „Meine Filme“. Sie bringen keine XP und ersetzen nicht die Bewertung mit 0 bis 10 Punkten. Beide Seiten gibt es im Frontend schon als Platzhalter. Geplant für Meilenstein 6.

### Dies oder das

**Idee:** Die App zeigt zwei zufällige Filme, die man gesehen hat, und man tippt den besseren an. Aus vielen Entscheidungen entsteht eine persönliche Rangliste. Man spielt allein, niemand tritt gegen eine andere Person an (deshalb nicht mehr „Duell“).

- Nur eigene gesehene Filme, nie zweimal hintereinander dasselbe Paar
- „Überspringen“, wenn man sich nicht entscheiden kann oder will
- Die Rangliste (Elo) ist im Profil sichtbar, aber nur für einen selbst
- Die Wahl fließt leicht ins Geschmacksprofil ein
- Unter zwei gesehenen Filmen: Hinweis mit Link zur Suche statt eines leeren Spiels
- Bedienbar per Tippen, Tastatur (Pfeil links und rechts) und Screenreader

**Technik:** Tabellen `movie_comparisons` und `movie_ranks`; `GET` und `POST /api/me/comparisons`, Rangliste mit eigenem Endpunkt; Seite `/this-or-that`.

**Fertig, wenn:** Paare wirklich zufällig kommen, die Rangliste nach jeder Wahl stimmt, ein doppelter Klick nur einmal zählt und keine XP gutgeschrieben werden.

### Tierlist

**Idee:** Wer lieber selbst sortiert, baut eine Tierlist wie bei einem Tierlist-Maker: Filme in die Stufen S, A, B, C und D ziehen.

- Mehrere Listen mit eigenem Titel, z. B. „Horrorfilme“ oder „Marvel“
- Namen der Stufen änderbar; jeder Film höchstens einmal je Liste
- Nur eigene gesehene Filme; wird ein Film aus „Meine Filme“ gelöscht, verschwindet er auch aus den Listen
- Ziehen mit Maus und Finger, dazu Knöpfe als Alternative für die Tastatur
- Ändert weder die Rangliste noch das Geschmacksprofil
- Später denkbar: als Bild teilen

**Technik:** Tabelle `tier_lists` (JSON: Stufe → Filme in Reihenfolge); `GET`, `POST /api/me/tier-lists` und `GET`, `PUT`, `DELETE /api/me/tier-lists/{id}`; Seite `/tier-list`.

**Fertig, wenn:** Reihenfolge und Stufen nach dem Neuladen gleich bleiben, alles ohne Ziehen bedienbar ist und fremde Listen `404` ergeben.

## Filmstatistik im Spielstil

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
