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

## Weitere Designs neben Hell und Dunkel

Auftrag an die Rolle `ui-ux-experte`, danach Bau durch `frontend-entwickler`. Heute gibt es Hell, Dunkel und „wie das System“; im Profilmenü stehen sie als kompakte Umschaltleiste mit Sonne, Mond und Bildschirm.

- **Idee:** einige weitere Designs zur Wahl, zum Beispiel ein Kino-Design (tiefes Rot, Samt), ein hoher Kontrast und ein Design in Pastell. Welche es werden, wie sie heißen und wie sie aussehen, entwirft die UI/UX-Rolle selbst, passend zur Design-Richtung „modern und lebendig“.
- **Technik:** jedes Design ist ein eigener Satz Design-Tokens unter `:root[data-theme='…']` in `tokens.css`; der Store `settings` merkt sich die Wahl wie bisher auf dem Gerät. Posterfarben in Filmdetails und beim Swipen bleiben unabhängig davon.
- **Bedienung:** Im Profilmenü bleiben nur Hell, Dunkel und System, damit es kompakt bleibt; alle Designs wählt man in den App-Einstellungen, mit kleiner Vorschau je Design.
- **Fertig, wenn:** jedes Design auf allen Seiten WCAG AA erreicht (Text, Fokus, Ränder von Eingabefeldern mindestens 3:1), das gewählte Design vor dem ersten Zeichnen gesetzt ist (kein Aufblitzen) und die Content-Security-Policy unverändert gilt.

## Serien

Heute verfolgt die App nur Filme. Serien kommen dazu, getrennt von den Filmen.

- **Einträge:** eine Serie als gesehen, angefangen oder auf der Watchlist, mit Staffeln und Folgen; TMDB liefert Serien, Staffeln und Folgen (`/tv/{id}`, `/tv/{id}/season/{n}`).
- **Statistik getrennt:** eigene Zahlen für Filme und für Serien, dazu wie viele Serien und wie viele Folgen man gesehen hat.
- **Watchlist als Kreisdiagramm:** Anteil von Filmen und Serien auf der Watchlist, mit Zahl und Anteil als Textalternative.
- **Offen:** ob Serien XP, Abzeichen und Geschmacksprofil beeinflussen und wie der Netflix-Import Serienzeilen dann behandelt (heute übersprungen).
- **Fertig, wenn:** Film- und Serienzahlen nie vermischt werden, jede Zahl mit einer Beispielliste genau stimmt und Suche und Detailseite Serien zeigen.
