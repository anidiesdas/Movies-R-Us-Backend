package de.htw.kbe.catalog.dto;

import java.util.List;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Kurzform einer Person aus Film und Fernsehen, z. B. für die Suche.
 *
 * @param tmdbId     TMDB-ID der Person
 * @param name       Name
 * @param department Bereich, z. B. {@code Acting} oder {@code Directing}; kann {@code null} sein
 * @param profileUrl volle URL des Fotos oder {@code null}
 * @param knownFor   bis zu drei bekannte Filme (nur Filme, keine Serien)
 */
@Schema(description = "Kurzform einer Person", example = """
        {"tmdbId": 525, "name": "Christopher Nolan", "department": "Directing",
         "profileUrl": "https://image.tmdb.org/t/p/w185/nolan.jpg",
         "knownFor": [{"tmdbId": 157336, "title": "Interstellar"}]}""")
public record PersonSummaryResponse(
        long tmdbId,
        String name,
        String department,
        String profileUrl,
        List<KnownFor> knownFor) {

    /**
     * Ein bekannter Film einer Person.
     *
     * @param tmdbId TMDB-ID des Films
     * @param title  Titel
     */
    public record KnownFor(long tmdbId, String title) {
    }
}
