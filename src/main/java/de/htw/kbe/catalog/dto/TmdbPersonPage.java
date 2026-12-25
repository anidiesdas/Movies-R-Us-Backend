package de.htw.kbe.catalog.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * Eine Seite mit Personen von TMDB aus {@code /search/person}.
 *
 * @param page         aktuelle Seite, beginnt bei 1
 * @param results      Personen dieser Seite
 * @param totalPages   Anzahl der Seiten
 * @param totalResults Anzahl aller Treffer
 */
public record TmdbPersonPage(
        int page,
        List<Person> results,
        @JsonProperty("total_pages") int totalPages,
        @JsonProperty("total_results") int totalResults) {

    /**
     * Eine Person, z. B. aus Schauspiel oder Regie.
     *
     * @param id                 TMDB-ID der Person
     * @param name               Name
     * @param knownForDepartment Bereich, z. B. {@code Acting} oder {@code Directing}
     * @param profilePath        Pfad des Fotos oder {@code null}
     * @param popularity         Beliebtheit bei TMDB
     * @param knownFor           bekannte Werke, Filme und Serien gemischt
     */
    public record Person(
            long id,
            String name,
            @JsonProperty("known_for_department") String knownForDepartment,
            @JsonProperty("profile_path") String profilePath,
            double popularity,
            @JsonProperty("known_for") List<KnownFor> knownFor) {
    }

    /**
     * Ein bekanntes Werk einer Person.
     *
     * @param id        TMDB-ID
     * @param mediaType {@code movie} oder {@code tv}
     * @param title     Titel bei Filmen
     * @param name      Name bei Serien
     */
    public record KnownFor(
            long id,
            @JsonProperty("media_type") String mediaType,
            String title,
            String name) {
    }
}
