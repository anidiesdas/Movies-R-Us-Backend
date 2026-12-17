package de.htw.kbe.catalog;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import de.htw.kbe.catalog.client.TmdbClient;
import de.htw.kbe.catalog.dto.TmdbGenre;
import de.htw.kbe.catalog.dto.TmdbMovieDetails;
import de.htw.kbe.catalog.dto.TmdbMovieSummary;
import de.htw.kbe.catalog.dto.TmdbSearchResponse;
import de.htw.kbe.catalog.entity.GenreEntity;
import de.htw.kbe.catalog.entity.MovieEntity;
import de.htw.kbe.catalog.repository.GenreRepository;
import de.htw.kbe.catalog.repository.MovieRepository;
import de.htw.kbe.catalog.service.CatalogService;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CatalogServiceTest {

    private static final long INCEPTION = 27_205L;
    private static final String TITLE = "Inception";
    private static final String POSTER = "/p.jpg";
    private static final String LANGUAGE = "de-DE";
    private static final String APPEND = "keywords,release_dates";

    private TmdbClient tmdb;
    private MovieRepository movies;
    private GenreRepository genres;
    private CatalogService service;

    @BeforeEach
    void setUp() {
        tmdb = mock(TmdbClient.class);
        movies = mock(MovieRepository.class);
        genres = mock(GenreRepository.class);
        service = new CatalogService(tmdb, movies, genres);
    }

    @Test
    void search_withQuery_returnsResultsOfFirstPageInGerman() {
        TmdbMovieSummary summary = new TmdbMovieSummary(INCEPTION, TITLE, TITLE, "",
                "2010-07-15", POSTER, "/b.jpg", List.of(28), 8.4, 30_000, 90.0, "en");
        when(tmdb.searchMovies("inception", LANGUAGE, 1))
                .thenReturn(new TmdbSearchResponse(1, List.of(summary), 1, 1));

        List<TmdbMovieSummary> result = service.search("inception");

        assertEquals(List.of(summary), result);
    }

    @Test
    void getOrFetchMovie_whenCached_doesNotCallTmdb() {
        MovieEntity cached = new MovieEntity();
        when(movies.findById(INCEPTION)).thenReturn(cached);

        MovieEntity result = service.getOrFetchMovie(INCEPTION);

        assertSame(cached, result);
        verify(tmdb, never()).getMovie(anyLong(), anyString(), anyString());
    }

    @Test
    void getOrFetchMovie_whenNotCached_fetchesAndStoresMovieWithGenres() {
        GenreEntity action = new GenreEntity("Action", 28);
        when(genres.findById(28)).thenReturn(action);
        when(tmdb.getMovie(INCEPTION, LANGUAGE, APPEND)).thenReturn(
                new TmdbMovieDetails(INCEPTION, TITLE, TITLE, "Träume", "2010-07-15",
                        148, POSTER, 8.4, List.of(new TmdbGenre(28, "Action"))));

        MovieEntity result = service.getOrFetchMovie(INCEPTION);

        assertEquals(INCEPTION, result.getTmdbId());
        assertEquals(TITLE, result.getTitle());
        assertEquals(148, result.getRunTime());
        assertEquals(POSTER, result.getPosterPath());
        assertEquals(LocalDate.of(2010, 7, 15), result.getReleaseDate());
        assertTrue(result.getGenres().contains(action));
        verify(movies).persist(result);
    }

    @Test
    void getOrFetchMovie_withoutReleaseDateOrGenres_storesMovieWithoutThem() {
        when(tmdb.getMovie(INCEPTION, LANGUAGE, APPEND)).thenReturn(
                new TmdbMovieDetails(INCEPTION, "Unbekannt", null, null, "", null, null, null,
                        null));

        MovieEntity result = service.getOrFetchMovie(INCEPTION);

        assertNull(result.getReleaseDate());
        assertTrue(result.getGenres().isEmpty());
    }
}
