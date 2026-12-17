package de.htw.kbe.catalog.service;

import de.htw.kbe.catalog.client.TmdbClient;
import de.htw.kbe.catalog.dto.TmdbMovieDetails;
import de.htw.kbe.catalog.dto.TmdbMovieSummary;
import de.htw.kbe.catalog.entity.MovieEntity;
import de.htw.kbe.catalog.repository.GenreRepository;
import de.htw.kbe.catalog.repository.MovieRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.eclipse.microprofile.rest.client.inject.RestClient;

/**
 * Sucht Filme bei TMDB und speichert ihre Details zwischen.
 */
@ApplicationScoped
public class CatalogService {

    private static final String LANGUAGE = "de-DE";

    private final TmdbClient tmdb;
    private final MovieRepository movieRepository;
    private final GenreRepository genreRepository;

    /**
     * Erstellt den Service; Quarkus übergibt die Abhängigkeiten.
     *
     * @param tmdb            REST-Client für TMDB
     * @param movieRepository gespeicherte Filme
     * @param genreRepository gespeicherte Genres
     */
    public CatalogService(
            @RestClient TmdbClient tmdb,
            MovieRepository movieRepository,
            GenreRepository genreRepository) {
        this.tmdb = tmdb;
        this.movieRepository = movieRepository;
        this.genreRepository = genreRepository;
    }

    /**
     * Sucht Filme bei TMDB, erste Seite.
     *
     * @param query Suchbegriff
     * @return gefundene Filme
     */
    public List<TmdbMovieSummary> search(String query) {
        return tmdb.searchMovies(query, LANGUAGE, 1).results();
    }

    /**
     * Gibt einen Film aus dem Zwischenspeicher zurück oder lädt ihn von TMDB und speichert ihn.
     *
     * @param tmdbId TMDB-ID des Films
     * @return der gespeicherte Film
     */
    @Transactional
    public MovieEntity getOrFetchMovie(long tmdbId) {
        MovieEntity cached = movieRepository.findById(tmdbId);
        if (cached != null) {
            return cached;
        }

        TmdbMovieDetails details = tmdb.getMovie(tmdbId, LANGUAGE, "keywords,release_dates");
        MovieEntity movie = new MovieEntity();
        movie.setTmdbId(details.id());
        movie.setTitle(details.title());
        movie.setRunTime(details.runtime());
        movie.setPosterPath(details.posterPath());
        movie.setReleaseDate(details.releaseDate() == null || details.releaseDate().isBlank()
                ? null : LocalDate.parse(details.releaseDate()));
        movie.setLastFetchedAt(LocalDateTime.now());
        if (details.genres() != null) {
            details.genres().forEach(
                    genre -> movie.getGenres().add(genreRepository.findById((int) genre.id())));
        }
        movieRepository.persist(movie);
        return movie;
    }
}
