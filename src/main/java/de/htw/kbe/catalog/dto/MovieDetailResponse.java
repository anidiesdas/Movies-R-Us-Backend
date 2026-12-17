package de.htw.kbe.catalog.dto;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Alle Details eines Films für die Detailansicht, mit Besetzung, Trailern und Filmreihe.
 *
 * @param tmdbId           TMDB-ID
 * @param title            Titel auf Deutsch, sonst Originaltitel
 * @param originalTitle    Originaltitel
 * @param year             Erscheinungsjahr, falls bekannt
 * @param releaseDate      Erscheinungsdatum, falls bekannt
 * @param runtime          Laufzeit in Minuten oder {@code null}
 * @param tagline          Werbezeile oder {@code null}
 * @param overview         Beschreibung oder {@code null}
 * @param posterUrl        volle URL des Posters oder {@code null}
 * @param backdropUrl      volle URL des Hintergrundbilds oder {@code null}
 * @param voteAverage      Durchschnittsbewertung bei TMDB (0–10) oder {@code null}
 * @param voteCount        Anzahl der Bewertungen bei TMDB
 * @param ageRating        Altersfreigabe im Standardland, z. B. {@code 12}, oder {@code null}
 * @param originalLanguage Originalsprache als ISO-639-1-Code
 * @param imdbId           IMDb-ID oder {@code null}
 * @param genres           Genres
 * @param directors        Regie
 * @param cast             wichtigste Besetzung, höchstens 12 Personen
 * @param videos           Trailer und Teaser auf YouTube, der beste zuerst
 * @param collection       Filmreihe oder {@code null}
 * @param fetchedAt        wann die Daten von TMDB geladen wurden
 * @param stale            {@code true}, wenn TMDB nicht erreichbar war und ein älterer Stand geliefert wird
 */
@Schema(description = "Details eines Films")
public record MovieDetailResponse(
        long tmdbId,
        String title,
        String originalTitle,
        Integer year,
        LocalDate releaseDate,
        Integer runtime,
        String tagline,
        String overview,
        String posterUrl,
        String backdropUrl,
        Double voteAverage,
        int voteCount,
        String ageRating,
        String originalLanguage,
        String imdbId,
        List<GenreRef> genres,
        List<Person> directors,
        List<Person> cast,
        List<Video> videos,
        CollectionRef collection,
        Instant fetchedAt,
        boolean stale) {

    /**
     * Ein Genre.
     *
     * @param id   Genre-ID bei TMDB
     * @param name Name auf Deutsch
     */
    public record GenreRef(int id, String name) {
    }

    /**
     * Eine Person aus Besetzung oder Stab.
     *
     * @param id         TMDB-ID der Person
     * @param name       Name
     * @param role       gespielte Rolle bzw. Aufgabe
     * @param profileUrl volle URL des Fotos oder {@code null}
     */
    public record Person(long id, String name, String role, String profileUrl) {
    }

    /**
     * Ein Video auf YouTube.
     *
     * @param key      YouTube-ID für den Player auf {@code youtube-nocookie.com}
     * @param name     Titel
     * @param type     Art, z. B. {@code Trailer}
     * @param language Sprache als ISO-639-1-Code
     * @param official ob das Video offiziell ist
     */
    public record Video(String key, String name, String type, String language, boolean official) {
    }

    /**
     * Verweis auf eine Filmreihe.
     *
     * @param id        ID der Filmreihe
     * @param name      Name
     * @param posterUrl volle URL des Posters oder {@code null}
     */
    public record CollectionRef(long id, String name, String posterUrl) {
    }
}
