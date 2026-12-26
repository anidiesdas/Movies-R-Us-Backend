package de.htw.kbe.social.dto;

import de.htw.kbe.catalog.dto.MovieSummaryResponse;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Ein zuletzt gesehener Film.
 *
 * @param movie        Kurzform des Films; {@code null}, wenn TMDB gerade nicht erreichbar ist
 * @param tmdbId       TMDB-ID des Films
 * @param rating       Sterne oder {@code null}
 * @param watchedOn    Tag des letzten Sehens oder {@code null}
 * @param rewatchCount wie oft erneut gesehen
 */
public record ProfileActivity(MovieSummaryResponse movie, long tmdbId, BigDecimal rating, LocalDate watchedOn,
        int rewatchCount) {
}
