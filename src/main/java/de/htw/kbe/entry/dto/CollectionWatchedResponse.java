package de.htw.kbe.entry.dto;

import java.util.List;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Ergebnis von „Filmreihe als gesehen markieren“.
 *
 * @param collectionId TMDB-ID der Filmreihe
 * @param name         Name der Filmreihe
 * @param created      neu angelegte Einträge
 * @param updated      Einträge, die von der Watchlist oder „abgebrochen“ auf gesehen wechselten
 * @param unchanged    Teile, die schon als gesehen eingetragen waren
 * @param skipped      Teile, die noch nicht erschienen sind oder kein Datum haben
 * @param entries      Einträge aller erschienenen Teile, in der Reihenfolge der Filmreihe
 */
@Schema(description = "Filmreihe als gesehen markiert", example = """
        {"collectionId": 10, "name": "Star Wars Collection", "created": 1, "updated": 1, "unchanged": 0,
         "skipped": 1, "entries": []}""")
public record CollectionWatchedResponse(
        long collectionId,
        String name,
        int created,
        int updated,
        int unchanged,
        int skipped,
        List<EntryResponse> entries) {
}
