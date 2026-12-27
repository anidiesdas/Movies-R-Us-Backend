package de.htw.kbe.catalog.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import de.htw.kbe.catalog.dto.MovieDetailResponse;
import de.htw.kbe.catalog.dto.TmdbMovieDetails;
import de.htw.kbe.catalog.entity.Movie;
import de.htw.kbe.catalog.repository.GenreRepository;
import de.htw.kbe.catalog.repository.KeywordRepository;
import de.htw.kbe.catalog.repository.MovieRepository;
import de.htw.kbe.common.ExternalServiceException;
import de.htw.kbe.common.InvalidInputException;
import de.htw.kbe.common.config.MoviesRusConfig;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CatalogServiceTest {

    private static final Instant NOW = Instant.parse("2026-12-17T12:00:00Z");
    private static final long TMDB_ID = 27_205L;
    private static final String TITLE = "Inception";

    private final ObjectMapper objectMapper = new ObjectMapper();
    private TmdbGateway tmdb;
    private MovieRepository movies;
    private CatalogService service;

    @BeforeEach
    void setUp() {
        tmdb = mock(TmdbGateway.class);
        movies = mock(MovieRepository.class);
        MoviesRusConfig config = mock(MoviesRusConfig.class, RETURNS_DEEP_STUBS);
        when(config.tmdb().detailsMaxAgeDays()).thenReturn(7);
        when(config.tmdb().defaultRegion()).thenReturn("DE");
        when(config.tmdb().imageBaseUrl()).thenReturn("https://image.tmdb.org/t/p");
        service = new CatalogService(tmdb, new MovieMapper(config), new MovieFactsMapper(config), movies,
                mock(GenreRepository.class), mock(KeywordRepository.class), objectMapper,
                Clock.fixed(NOW, ZoneOffset.UTC), config);
    }

    @Test
    void getMovie_withFreshCache_doesNotCallTmdb() throws Exception {
        when(movies.findByTmdbId(TMDB_ID)).thenReturn(Optional.of(cached(Duration.ofDays(1))));

        MovieDetailResponse result = service.getMovie(TMDB_ID);

        assertEquals(TITLE, result.title());
        assertFalse(result.stale());
        verify(tmdb, never()).movie(anyLong());
    }

    @Test
    void getMovie_withOldCacheAndTmdbDown_returnsStaleCopy() throws Exception {
        when(movies.findByTmdbId(TMDB_ID)).thenReturn(Optional.of(cached(Duration.ofDays(30))));
        when(tmdb.movie(TMDB_ID)).thenThrow(new ExternalServiceException("weg", new IllegalStateException()));

        MovieDetailResponse result = service.getMovie(TMDB_ID);

        assertTrue(result.stale());
        assertEquals(TITLE, result.title());
    }

    @Test
    void getMovie_withoutCacheAndTmdbDown_fails() {
        when(movies.findByTmdbId(TMDB_ID)).thenReturn(Optional.empty());
        when(tmdb.movie(TMDB_ID)).thenThrow(new ExternalServiceException("weg", new IllegalStateException()));

        assertThrows(ExternalServiceException.class, () -> service.getMovie(TMDB_ID));
    }

    @Test
    void getMovie_withoutGermanTitle_fallsBackToOriginalTitle() {
        when(movies.findByTmdbId(TMDB_ID)).thenReturn(Optional.empty());
        when(tmdb.movie(TMDB_ID)).thenReturn(details(null));
        Movie created = new Movie(TMDB_ID);
        created.setFetchedAt(Instant.EPOCH);
        when(movies.lockOrCreate(TMDB_ID)).thenReturn(created);

        MovieDetailResponse result = service.getMovie(TMDB_ID);

        assertEquals(TITLE, result.title());
        assertEquals(null, result.posterUrl());
        assertEquals(null, result.runtime());
    }

    @Test
    void search_withBlankQuery_returnsEmptyPageWithoutCallingTmdb() {
        assertEquals(0, service.search("   ", 0).total());

        verify(tmdb, never()).search(anyString(), anyInt());
    }

    @Test
    void getProviders_withInvalidCountry_fails() {
        assertThrows(InvalidInputException.class, () -> service.getProviders(TMDB_ID, "DEU"));
    }

    private Movie cached(Duration age) throws Exception {
        Movie movie = new Movie(TMDB_ID);
        movie.setPayload(objectMapper.writeValueAsString(details(TITLE)));
        movie.setFetchedAt(NOW.minus(age));
        return movie;
    }

    private static TmdbMovieDetails details(String title) {
        return new TmdbMovieDetails(TMDB_ID, title, TITLE, "en", "Träume", null, "2010-07-15", null, null, null,
                8.4, 30_000, "tt1375666", List.of(), null, null, null, null, null, null);
    }
}
