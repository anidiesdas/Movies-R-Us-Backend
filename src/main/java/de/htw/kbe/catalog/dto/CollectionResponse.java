package de.htw.kbe.catalog.dto;

import java.util.List;

/**
 * Eine Filmreihe mit allen Teilen, nach Erscheinungsdatum sortiert.
 *
 * @param id          ID der Filmreihe
 * @param name        Name
 * @param overview    Beschreibung
 * @param posterUrl   volle URL des Posters oder {@code null}
 * @param backdropUrl volle URL des Hintergrundbilds oder {@code null}
 * @param parts       alle Filme der Reihe
 */
public record CollectionResponse(
        long id,
        String name,
        String overview,
        String posterUrl,
        String backdropUrl,
        List<MovieSummaryResponse> parts) {
}
