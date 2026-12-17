package de.htw.kbe.catalog.dto;

import java.time.LocalDate;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Kurzform eines Films. Ein Typ für Suche, Startseiten-Listen, Filmreihen und Gruppenfilme.
 *
 * @param tmdbId        TMDB-ID
 * @param title         Titel auf Deutsch, sonst Originaltitel
 * @param originalTitle Originaltitel
 * @param year          Erscheinungsjahr, falls bekannt
 * @param releaseDate   Erscheinungsdatum, falls bekannt
 * @param overview      Beschreibung, kann leer sein
 * @param posterUrl     volle URL des Posters oder {@code null}
 * @param backdropUrl   volle URL des Hintergrundbilds oder {@code null}
 * @param voteAverage   Durchschnittsbewertung bei TMDB (0–10) oder {@code null}
 */
@Schema(description = "Kurzform eines Films", example = """
        {"tmdbId": 157336, "title": "Interstellar", "originalTitle": "Interstellar", "year": 2014,
         "releaseDate": "2014-11-05", "overview": "Die Menschheit steht kurz davor …",
         "posterUrl": "https://image.tmdb.org/t/p/w500/poster.jpg",
         "backdropUrl": "https://image.tmdb.org/t/p/w1280/backdrop.jpg", "voteAverage": 8.4}""")
public record MovieSummaryResponse(
        long tmdbId,
        String title,
        String originalTitle,
        Integer year,
        LocalDate releaseDate,
        String overview,
        String posterUrl,
        String backdropUrl,
        Double voteAverage) {
}
