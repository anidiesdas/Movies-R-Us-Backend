package de.htw.kbe.catalog.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import de.htw.kbe.catalog.dto.MovieFeatures;
import de.htw.kbe.catalog.dto.TmdbMovieDetails;
import de.htw.kbe.catalog.entity.Movie;
import de.htw.kbe.common.config.MoviesRusConfig;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MovieFactsMapperTest {

    private static final long TMDB_ID = 42L;
    private static final int MAX_KEYWORDS = 10;
    private static final int MAX_CAST = 3;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private MovieFactsMapper mapper;

    @BeforeEach
    void setUp() {
        MoviesRusConfig config = mock(MoviesRusConfig.class, RETURNS_DEEP_STUBS);
        when(config.tmdb().defaultRegion()).thenReturn("DE");
        mapper = new MovieFactsMapper(config);
    }

    @Test
    void toFeatures_twelveKeywordsAndFourActors_keepsFirstTenAndThree() throws Exception {
        String keywords = IntStream.rangeClosed(1, 12)
                .mapToObj(i -> "{\"id\": " + i + ", \"name\": \"k" + i + "\"}")
                .collect(Collectors.joining(", "));
        TmdbMovieDetails details = objectMapper.readValue("""
                {"id": 42, "genres": [{"id": 27, "name": "Horror"}],
                 "credits": {
                   "cast": [{"id": 1, "name": "A"}, {"id": 2, "name": "B"}, {"id": 3, "name": "C"},
                            {"id": 4, "name": "D"}],
                   "crew": [{"id": 9, "name": "Regie", "job": "Director"},
                            {"id": 9, "name": "Regie", "job": "Director"},
                            {"id": 8, "name": "Kamera", "job": "Director of Photography"}]},
                 "keywords": {"keywords": [%s]}}""".formatted(keywords), TmdbMovieDetails.class);
        Movie movie = new Movie(TMDB_ID);
        movie.setReleaseDate(LocalDate.of(1989, 7, 1));

        MovieFeatures features = mapper.toFeatures(movie, details, MAX_KEYWORDS, MAX_CAST);

        assertEquals(TMDB_ID, features.tmdbId());
        assertEquals(1989, features.year());
        assertEquals(List.of(new MovieFeatures.Feature(27, "Horror")), features.genres());
        assertEquals(MAX_KEYWORDS, features.keywords().size());
        assertEquals("k10", features.keywords().get(MAX_KEYWORDS - 1).name());
        assertEquals(List.of(1L, 2L, 3L), features.cast().stream().map(MovieFeatures.Feature::id).toList());
        assertEquals(List.of(new MovieFeatures.Feature(9, "Regie")), features.directors());
    }

    @Test
    void toFeatures_withoutCreditsKeywordsAndDate_isEmpty() throws Exception {
        TmdbMovieDetails details = objectMapper.readValue("{\"id\": 42}", TmdbMovieDetails.class);

        MovieFeatures features = mapper.toFeatures(new Movie(TMDB_ID), details, MAX_KEYWORDS, MAX_CAST);

        assertNull(features.year());
        assertTrue(features.genres().isEmpty());
        assertTrue(features.keywords().isEmpty());
        assertTrue(features.directors().isEmpty());
        assertTrue(features.cast().isEmpty());
    }
}
