# Backlog

Ideen, die entschieden, aber noch nicht gebaut sind. Reihenfolge und Meilensteine stehen in der [`CLAUDE.md`](../CLAUDE.md), die Standardwerte (Zahlen, Stufen, Grenzen) dort unter „Standardwerte“. Was fertig ist, wird hier entfernt.

## Design

### Avatar-Editor kompakter

**Idee:** Auf Wunsch des Teams soll der Avatar-Editor deutlich kompakter werden. Heute muss man zu viel scrollen, und der Platz wird schlecht genutzt.

- **Weniger scrollen:** Vorschau, Ebenen und Auswahl passen am Desktop möglichst auf einen Bildschirm, am Handy mit deutlich weniger Scrollen als heute
- **Filter besser platzieren:** Die Filter (Alle · Freigeschaltet · Gesperrt, Frisur-Filter) wirken unschön platziert; sie sollen sich ruhig und platzsparend einfügen, z. B. in einer Zeile mit der Überschrift oder als einklappbare Leiste
- **Schmalere Regler:** Die Schieberegler für Augen, Augenbrauen, Nase, Mund und Brille nehmen zu viel Platz ein; sie sollen enger stehen, z. B. zwei nebeneinander oder in einer kompakten Gruppe
- **Keine Lücken:** Abstände überall prüfen und vereinheitlichen, besonders zwischen Vorschau und „Avatar speichern“ und zwischen den Abschnitten der Auswahl
- **Breite am Desktop nutzen:** Am Desktop soll der horizontale Platz besser genutzt werden, z. B. Vorschau links, Ebenen als senkrechte Leiste, Auswahl mit mehr Kacheln je Reihe rechts

**Fertig, wenn:** Am Desktop (1280 × 800) Vorschau, Speichern-Knopf und die erste Reihe der Auswahl ohne Scrollen sichtbar sind, am Handy (390 × 844) die Vorschau und die Ebenen-Leiste auf den ersten Bildschirm passen und es keine leeren Flächen ohne Zweck mehr gibt. Bedienung mit Tastatur, `prefers-reduced-motion`, WCAG AA und beide Sprachen bleiben wie bisher.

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
