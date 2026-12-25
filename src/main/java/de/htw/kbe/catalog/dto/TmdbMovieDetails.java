package de.htw.kbe.catalog.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * Details eines Films von TMDB ({@code /movie/{id}}) mit den angehängten Daten
 * {@code credits}, {@code videos}, {@code release_dates} und {@code keywords}.
 *
 * <p>Die verschachtelten Records bilden nur die Teile ab, die die App braucht.
 *
 * @param id               TMDB-ID
 * @param title            Titel in der angefragten Sprache
 * @param originalTitle    Originaltitel
 * @param originalLanguage Originalsprache als ISO-639-1-Code
 * @param overview         Beschreibung
 * @param tagline          Werbezeile
 * @param releaseDate      Erscheinungsdatum im Format {@code yyyy-MM-dd}, kann leer sein
 * @param runtime          Laufzeit in Minuten
 * @param posterPath       Pfad zum Poster, ohne Basis-URL
 * @param backdropPath     Pfad zum Hintergrundbild, ohne Basis-URL
 * @param voteAverage      Durchschnittsbewertung bei TMDB
 * @param voteCount        Anzahl der Bewertungen
 * @param imdbId           IMDb-ID, z. B. {@code tt0816692}
 * @param genres           Genres des Films
 * @param collection       Filmreihe, falls der Film zu einer gehört
 * @param productionCountries Produktionsländer
 * @param credits          Besetzung und Stab
 * @param videos           Trailer und andere Videos
 * @param releaseDates     Veröffentlichungen je Land mit Altersfreigabe
 * @param keywords         Stichwörter
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record TmdbMovieDetails(
        long id,
        String title,
        @JsonProperty("original_title") String originalTitle,
        @JsonProperty("original_language") String originalLanguage,
        String overview,
        String tagline,
        @JsonProperty("release_date") String releaseDate,
        Integer runtime,
        @JsonProperty("poster_path") String posterPath,
        @JsonProperty("backdrop_path") String backdropPath,
        @JsonProperty("vote_average") Double voteAverage,
        @JsonProperty("vote_count") Integer voteCount,
        @JsonProperty("imdb_id") String imdbId,
        List<TmdbGenre> genres,
        @JsonProperty("belongs_to_collection") Collection collection,
        @JsonProperty("production_countries") List<Country> productionCountries,
        Credits credits,
        Videos videos,
        @JsonProperty("release_dates") ReleaseDates releaseDates,
        Keywords keywords) {

    /**
     * Verweis auf eine Filmreihe.
     *
     * @param id           ID der Filmreihe
     * @param name         Name
     * @param posterPath   Pfad zum Poster
     * @param backdropPath Pfad zum Hintergrundbild
     */
    public record Collection(
            long id,
            String name,
            @JsonProperty("poster_path") String posterPath,
            @JsonProperty("backdrop_path") String backdropPath) {
    }

    /**
     * Ein Produktionsland.
     *
     * @param code ISO-3166-1-Code, z. B. {@code DE}
     */
    public record Country(@JsonProperty("iso_3166_1") String code) {
    }

    /**
     * Besetzung und Stab.
     *
     * @param cast Besetzung, sortiert nach Bedeutung
     * @param crew Stab
     */
    public record Credits(List<CastMember> cast, List<CrewMember> crew) {
    }

    /**
     * Eine Person der Besetzung.
     *
     * @param id          TMDB-ID der Person
     * @param name        Name
     * @param character   gespielte Rolle
     * @param profilePath Pfad zum Foto
     * @param order       Reihenfolge im Abspann
     */
    public record CastMember(
            long id,
            String name,
            String character,
            @JsonProperty("profile_path") String profilePath,
            int order) {
    }

    /**
     * Eine Person des Stabs.
     *
     * @param id          TMDB-ID der Person
     * @param name        Name
     * @param job         Aufgabe, z. B. {@code Director}
     * @param gender      Geschlecht laut TMDB (1 Frau, 2 Mann, 3 nicht-binär, 0 unbekannt)
     * @param profilePath Pfad zum Foto
     */
    public record CrewMember(
            long id,
            String name,
            String job,
            Integer gender,
            @JsonProperty("profile_path") String profilePath) {
    }

    /**
     * Liste der Videos.
     *
     * @param results Videos
     */
    public record Videos(List<Video> results) {
    }

    /**
     * Ein Video, z. B. ein Trailer auf YouTube.
     *
     * @param key      Schlüssel bei der Plattform, z. B. YouTube-ID
     * @param name     Titel
     * @param site     Plattform, z. B. {@code YouTube}
     * @param type     Art, z. B. {@code Trailer} oder {@code Teaser}
     * @param language Sprache als ISO-639-1-Code
     * @param official ob das Video offiziell ist
     */
    public record Video(
            String key,
            String name,
            String site,
            String type,
            @JsonProperty("iso_639_1") String language,
            boolean official) {
    }

    /**
     * Veröffentlichungen je Land.
     *
     * @param results ein Eintrag je Land
     */
    public record ReleaseDates(List<CountryReleases> results) {
    }

    /**
     * Veröffentlichungen in einem Land.
     *
     * @param country      Land als ISO-3166-1-Code
     * @param releaseDates einzelne Veröffentlichungen
     */
    public record CountryReleases(
            @JsonProperty("iso_3166_1") String country,
            @JsonProperty("release_dates") List<Release> releaseDates) {
    }

    /**
     * Eine Veröffentlichung.
     *
     * @param certification Altersfreigabe, z. B. {@code 12}, kann leer sein
     * @param type          Art der Veröffentlichung (1 Premiere, 2 und 3 Kino … 6 Fernsehen)
     * @param releaseDate   Zeitpunkt im Format {@code 2014-11-06T00:00:00.000Z}
     */
    public record Release(String certification, int type, @JsonProperty("release_date") String releaseDate) {
    }

    /**
     * Liste der Stichwörter.
     *
     * @param keywords Stichwörter
     */
    public record Keywords(List<Keyword> keywords) {
    }

    /**
     * Ein Stichwort.
     *
     * @param id   TMDB-ID
     * @param name Name
     */
    public record Keyword(long id, String name) {
    }
}
