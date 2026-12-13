package de.htw.kbe.catalog.service;

import de.htw.kbe.catalog.client.TmdbClient;
import de.htw.kbe.catalog.dto.TmdbMovieDetails;
import de.htw.kbe.catalog.dto.TmdbMovieSummary;
import de.htw.kbe.catalog.entity.MovieEntity;
import de.htw.kbe.catalog.repository.GenreRepository;
import de.htw.kbe.catalog.repository.MovieRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@ApplicationScoped
public class CatalogService {

    @Inject @RestClient TmdbClient tmdb;
    @Inject MovieRepository movieRepository;
    @Inject GenreRepository genreRepository;

    public List<TmdbMovieSummary> search(String query){
        return tmdb.searchMovies(query,"de-DE",1).results();
    }

    @Transactional
    public MovieEntity getOrFetchMovie(long tmdbId){
        MovieEntity cached = movieRepository.findById(tmdbId);
        if (cached != null) return cached;

        TmdbMovieDetails d = tmdb.getMovie(tmdbId,"de-DB","keywords,release_dates");
        MovieEntity m = new MovieEntity();
        m.setTmdbId(d.id());
        m.setTitle(d.title());
        m.setRunTime(d.runtime());
        m.setPosterPath(d.posterPath());
        m.setReleaseDate(d.releaseDate() == null || d.releaseDate().isBlank()
                            ? null : LocalDate.parse(d.releaseDate()));
        m.setLastFetchedAt(LocalDateTime.now());
        d.genres().forEach(g -> m.getGenres().add(genreRepository.findById((int) g.id())));
        movieRepository.persist(m);

        return m;

    }
}
