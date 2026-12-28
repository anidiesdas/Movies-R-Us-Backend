package de.htw.kbe.catalog.service;

import de.htw.kbe.catalog.dto.MovieFacts;
import de.htw.kbe.catalog.dto.MovieFeatures;
import de.htw.kbe.catalog.dto.TmdbMovieDetails;
import de.htw.kbe.catalog.entity.Genre;
import de.htw.kbe.catalog.entity.Movie;
import de.htw.kbe.common.config.MoviesRusConfig;
import jakarta.enterprise.context.ApplicationScoped;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Liest aus einem gespeicherten Film die Merkmale, die andere Module für ihre Regeln brauchen.
 *
 * <p>Filme, die vor einer Erweiterung gespeichert wurden, haben neue Felder erst nach dem nächsten Abruf
 * von TMDB; bis dahin fehlen diese Merkmale.
 */
@ApplicationScoped
public class MovieFactsMapper {

    private static final String DIRECTOR = "Director";
    private static final int WOMAN = 1;
    private static final int LIMITED_CINEMA = 2;
    private static final int CINEMA = 3;
    private static final int DATE_LENGTH = 10;

    private final String country;

    /**
     * Erstellt den Mapper; Quarkus übergibt die Abhängigkeiten.
     *
     * @param config Einstellungen (Standardland für Kinostarts)
     */
    public MovieFactsMapper(MoviesRusConfig config) {
        this.country = config.tmdb().defaultRegion();
    }

    /**
     * Merkmale eines Films.
     *
     * @param movie   gespeicherter Film
     * @param details seine Antwort von TMDB
     * @return Merkmale
     */
    MovieFacts toFacts(Movie movie, TmdbMovieDetails details) {
        List<TmdbMovieDetails.CrewMember> directors = details.credits() == null ? List.of()
                : orEmpty(details.credits().crew()).stream().filter(member -> DIRECTOR.equals(member.job())).toList();
        Set<Long> cast = details.credits() == null ? Set.of()
                : orEmpty(details.credits().cast()).stream().map(TmdbMovieDetails.CastMember::id)
                        .collect(Collectors.toSet());
        return new MovieFacts(
                movie.getTmdbId(),
                movie.getReleaseDate(),
                cinemaDates(movie.getReleaseDate(), details.releaseDates()),
                movie.getRuntime(),
                movie.getGenres().stream().map(Genre::getTmdbId).collect(Collectors.toSet()),
                movie.getCollectionId(),
                details.originalLanguage(),
                orEmpty(details.productionCountries()).stream().map(TmdbMovieDetails.Country::code)
                        .collect(Collectors.toSet()),
                directors.stream().map(TmdbMovieDetails.CrewMember::id).collect(Collectors.toSet()),
                directors.stream().anyMatch(member -> member.gender() != null && member.gender() == WOMAN),
                cast,
                details.voteAverage(),
                details.voteCount());
    }

    /**
     * Merkmale eines Films für das Geschmacksprofil: Genres, Jahr, Stichwörter, Regie und Hauptrollen.
     *
     * @param movie       gespeicherter Film
     * @param details     seine Antwort von TMDB
     * @param maxKeywords höchstens so viele Stichwörter, die ersten zuerst
     * @param maxCast     höchstens so viele Hauptrollen, die wichtigste zuerst
     * @return Merkmale mit TMDB-ID und Namen
     */
    MovieFeatures toFeatures(Movie movie, TmdbMovieDetails details, int maxKeywords, int maxCast) {
        List<MovieFeatures.Feature> genres = orEmpty(details.genres()).stream()
                .map(genre -> new MovieFeatures.Feature(genre.id(), genre.name()))
                .toList();
        List<MovieFeatures.Feature> keywords = details.keywords() == null ? List.of()
                : orEmpty(details.keywords().keywords()).stream()
                        .limit(maxKeywords)
                        .map(keyword -> new MovieFeatures.Feature(keyword.id(), keyword.name()))
                        .toList();
        TmdbMovieDetails.Credits credits = details.credits();
        List<MovieFeatures.Feature> directors = credits == null ? List.of() : orEmpty(credits.crew()).stream()
                .filter(member -> DIRECTOR.equals(member.job()))
                .map(member -> new MovieFeatures.Feature(member.id(), member.name()))
                .distinct()
                .toList();
        List<MovieFeatures.Feature> cast = credits == null ? List.of() : orEmpty(credits.cast()).stream()
                .limit(maxCast)
                .map(member -> new MovieFeatures.Feature(member.id(), member.name()))
                .toList();
        Integer year = movie.getReleaseDate() == null ? null : movie.getReleaseDate().getYear();
        return new MovieFeatures(movie.getTmdbId(), year, genres, keywords, directors, cast);
    }

    private Set<LocalDate> cinemaDates(LocalDate releaseDate, TmdbMovieDetails.ReleaseDates releases) {
        Set<LocalDate> dates = releases == null ? Set.of() : orEmpty(releases.results()).stream()
                .filter(result -> country.equals(result.country()))
                .flatMap(result -> orEmpty(result.releaseDates()).stream())
                .filter(release -> release.type() == LIMITED_CINEMA || release.type() == CINEMA)
                .map(TmdbMovieDetails.Release::releaseDate)
                .filter(date -> date != null && date.length() >= DATE_LENGTH)
                .map(date -> LocalDate.parse(date.substring(0, DATE_LENGTH)))
                .collect(Collectors.toSet());
        if (dates.isEmpty() && releaseDate != null) {
            return Set.of(releaseDate);
        }
        return dates;
    }

    private static <T> List<T> orEmpty(List<T> list) {
        return list == null ? List.of() : list;
    }
}
