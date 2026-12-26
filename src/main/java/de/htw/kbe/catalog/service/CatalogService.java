package de.htw.kbe.catalog.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import de.htw.kbe.catalog.dto.CollectionFacts;
import de.htw.kbe.catalog.dto.CollectionResponse;
import de.htw.kbe.catalog.dto.MovieDetailResponse;
import de.htw.kbe.catalog.dto.MovieFacts;
import de.htw.kbe.catalog.dto.MovieFeatures;
import de.htw.kbe.catalog.dto.MovieListType;
import de.htw.kbe.catalog.dto.MovieSummaryResponse;
import de.htw.kbe.catalog.dto.PersonSummaryResponse;
import de.htw.kbe.catalog.dto.ProvidersResponse;
import de.htw.kbe.catalog.dto.TmdbCollection;
import de.htw.kbe.catalog.dto.TmdbGenre;
import de.htw.kbe.catalog.dto.TmdbMovieDetails;
import de.htw.kbe.catalog.dto.TmdbMoviePage;
import de.htw.kbe.catalog.dto.TmdbMovieSummary;
import de.htw.kbe.catalog.dto.TmdbPersonPage;
import de.htw.kbe.catalog.entity.Genre;
import de.htw.kbe.catalog.entity.Keyword;
import de.htw.kbe.catalog.entity.Movie;
import de.htw.kbe.catalog.repository.GenreRepository;
import de.htw.kbe.catalog.repository.KeywordRepository;
import de.htw.kbe.catalog.repository.MovieRepository;
import de.htw.kbe.common.ExternalServiceException;
import de.htw.kbe.common.InvalidInputException;
import de.htw.kbe.common.ResourceNotFoundException;
import de.htw.kbe.common.config.MoviesRusConfig;
import de.htw.kbe.common.dto.PageResponse;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.jboss.logging.Logger;

/**
 * Filmsuche, Startseiten-Listen, Filmdetails, Filmreihen und Streaming-Anbieter.
 *
 * <p>Andere Module bekommen von hier nur DTOs, nie Entities. Filmdetails werden 7 Tage in der Datenbank
 * gehalten; ist TMDB nicht erreichbar, liefert der Katalog den letzten Stand mit {@code stale = true}.
 */
@ApplicationScoped
public class CatalogService {

    /** Mindestlänge eines Suchbegriffs; kürzere Suchen fragen TMDB gar nicht erst. */
    public static final int MIN_QUERY_LENGTH = 2;

    /** Größe einer Seite bei TMDB; sie lässt sich dort nicht ändern. */
    public static final int PAGE_SIZE = 20;

    /** TMDB liefert höchstens 500 Seiten. */
    public static final int MAX_PAGE = 499;

    private static final Logger LOG = Logger.getLogger(CatalogService.class);
    private static final String DIRECTOR = "Director";

    private final TmdbGateway tmdb;
    private final MovieMapper mapper;
    private final MovieRepository movieRepository;
    private final GenreRepository genreRepository;
    private final KeywordRepository keywordRepository;
    private final ObjectMapper objectMapper;
    private final Clock clock;
    private final Duration detailsMaxAge;
    private final String defaultRegion;

    /**
     * Erstellt den Service; Quarkus übergibt die Abhängigkeiten.
     *
     * @param tmdb              Zugang zu TMDB mit Zwischenspeicher
     * @param mapper            Übersetzung in eigene DTOs
     * @param movieRepository   gespeicherte Filme
     * @param genreRepository   gespeicherte Genres
     * @param keywordRepository gespeicherte Stichwörter
     * @param objectMapper      JSON für die Roh-Antwort im Zwischenspeicher
     * @param clock             Uhr
     * @param config            Einstellungen
     */
    public CatalogService(TmdbGateway tmdb, MovieMapper mapper, MovieRepository movieRepository,
            GenreRepository genreRepository, KeywordRepository keywordRepository, ObjectMapper objectMapper,
            Clock clock, MoviesRusConfig config) {
        this.tmdb = tmdb;
        this.mapper = mapper;
        this.movieRepository = movieRepository;
        this.genreRepository = genreRepository;
        this.keywordRepository = keywordRepository;
        this.objectMapper = objectMapper;
        this.clock = clock;
        this.detailsMaxAge = Duration.ofDays(config.tmdb().detailsMaxAgeDays());
        this.defaultRegion = config.tmdb().defaultRegion();
    }

    /**
     * Sucht Filme. Suchbegriffe unter {@value #MIN_QUERY_LENGTH} Zeichen liefern eine leere Seite, ohne
     * TMDB aufzurufen.
     *
     * @param query Suchbegriff
     * @param page  Seite, beginnt bei 0
     * @return eine Seite mit Treffern
     * @throws InvalidInputException wenn die Seite außerhalb von 0 bis {@value #MAX_PAGE} liegt
     */
    public PageResponse<MovieSummaryResponse> search(String query, int page) {
        if (page < 0 || page > MAX_PAGE) {
            throw new InvalidInputException("Die Seite muss zwischen 0 und " + MAX_PAGE + " liegen.");
        }
        String trimmed = query == null ? "" : query.trim();
        if (trimmed.length() < MIN_QUERY_LENGTH) {
            return PageResponse.empty(PAGE_SIZE);
        }
        TmdbMoviePage result = tmdb.search(trimmed, page + 1);
        List<MovieSummaryResponse> items = result.results() == null ? List.of()
                : result.results().stream().map(mapper::toSummary).toList();
        return new PageResponse<>(items, page, PAGE_SIZE, result.totalResults());
    }

    /**
     * Sucht Personen aus Film und Fernsehen, z. B. Schauspielerinnen oder Regisseure. Suchbegriffe unter
     * {@value #MIN_QUERY_LENGTH} Zeichen liefern eine leere Seite, ohne TMDB aufzurufen.
     *
     * @param query Suchbegriff
     * @param page  Seite, beginnt bei 0
     * @return eine Seite mit Treffern
     * @throws InvalidInputException wenn die Seite außerhalb von 0 bis {@value #MAX_PAGE} liegt
     */
    public PageResponse<PersonSummaryResponse> searchPeople(String query, int page) {
        if (page < 0 || page > MAX_PAGE) {
            throw new InvalidInputException("Die Seite muss zwischen 0 und " + MAX_PAGE + " liegen.");
        }
        String trimmed = query == null ? "" : query.trim();
        if (trimmed.length() < MIN_QUERY_LENGTH) {
            return PageResponse.empty(PAGE_SIZE);
        }
        TmdbPersonPage result = tmdb.searchPeople(trimmed, page + 1);
        List<PersonSummaryResponse> items = result.results() == null ? List.of()
                : result.results().stream().map(mapper::toPersonSummary).toList();
        return new PageResponse<>(items, page, PAGE_SIZE, result.totalResults());
    }

    /**
     * Eine feste Liste für die Startseite, z. B. Trends oder Kinostarts.
     *
     * @param type Art der Liste
     * @return Filme der Liste, höchstens {@value #PAGE_SIZE}
     */
    public List<MovieSummaryResponse> list(MovieListType type) {
        TmdbMoviePage result = tmdb.list(type, defaultRegion);
        return result.results() == null ? List.of() : result.results().stream().map(mapper::toSummary).toList();
    }

    /**
     * Details eines Films, aus dem Zwischenspeicher oder frisch von TMDB.
     *
     * @param tmdbId TMDB-ID
     * @return Details
     * @throws ResourceNotFoundException wenn TMDB den Film nicht kennt
     * @throws ExternalServiceException  wenn TMDB nicht erreichbar ist und nichts gespeichert ist
     */
    @Transactional(dontRollbackOn = {ExternalServiceException.class, ResourceNotFoundException.class})
    public MovieDetailResponse getMovie(long tmdbId) {
        Optional<Movie> cached = movieRepository.findByTmdbId(tmdbId);
        Instant now = clock.instant();
        if (cached.isPresent() && cached.get().getFetchedAt().plus(detailsMaxAge).isAfter(now)) {
            return mapper.toDetail(readPayload(cached.get()), cached.get().getFetchedAt(), false);
        }

        TmdbMovieDetails details;
        try {
            details = tmdb.movie(tmdbId);
        } catch (ExternalServiceException e) {
            if (cached.isPresent()) {
                LOG.warnf("TMDB unavailable, serving cached movie %d", tmdbId);
                return mapper.toDetail(readPayload(cached.get()), cached.get().getFetchedAt(), true);
            }
            throw e;
        }

        Movie movie = cached.orElseGet(() -> new Movie(tmdbId));
        store(movie, details, now);
        return mapper.toDetail(details, now, false);
    }

    /**
     * Kurzform eines Films, z. B. für Gruppenfilme. Lädt den Film bei Bedarf von TMDB.
     *
     * @param tmdbId TMDB-ID
     * @return Kurzform
     */
    @Transactional(dontRollbackOn = {ExternalServiceException.class, ResourceNotFoundException.class})
    public MovieSummaryResponse getSummary(long tmdbId) {
        return mapper.toSummary(getMovie(tmdbId));
    }

    /**
     * Trailer und Teaser eines Films auf YouTube, der beste zuerst.
     *
     * @param tmdbId TMDB-ID
     * @return Videos
     */
    @Transactional(dontRollbackOn = {ExternalServiceException.class, ResourceNotFoundException.class})
    public List<MovieDetailResponse.Video> getVideos(long tmdbId) {
        return getMovie(tmdbId).videos();
    }

    /**
     * Filmreihe mit allen Teilen.
     *
     * @param collectionId ID der Filmreihe
     * @return Filmreihe
     */
    public CollectionResponse getCollection(long collectionId) {
        return mapper.toCollection(tmdb.collection(collectionId));
    }

    /**
     * Merkmale gespeicherter Filme, ohne TMDB aufzurufen. Filme, die noch nicht im Zwischenspeicher liegen,
     * fehlen in der Antwort.
     *
     * @param tmdbIds TMDB-IDs
     * @return Merkmale der gespeicherten Filme
     */
    @Transactional
    public List<MovieFacts> movieFacts(Collection<Long> tmdbIds) {
        if (tmdbIds.isEmpty()) {
            return List.of();
        }
        return movieRepository.findByTmdbIds(tmdbIds).stream()
                .map(movie -> new MovieFacts(
                        movie.getTmdbId(),
                        movie.getReleaseDate() == null ? null : movie.getReleaseDate().getYear(),
                        movie.getGenres().stream().map(Genre::getTmdbId).collect(Collectors.toSet()),
                        movie.getCollectionId(),
                        movie.getRuntime()))
                .toList();
    }

    /**
     * Merkmale gespeicherter Filme für das Geschmacksprofil, ohne TMDB aufzurufen. Filme, die noch nicht im
     * Zwischenspeicher liegen, fehlen in der Antwort.
     *
     * @param tmdbIds     TMDB-IDs
     * @param maxKeywords höchstens so viele Stichwörter je Film
     * @param maxCast     höchstens so viele Hauptrollen je Film
     * @return Merkmale der gespeicherten Filme
     */
    @Transactional
    public List<MovieFeatures> movieFeatures(Collection<Long> tmdbIds, int maxKeywords, int maxCast) {
        if (tmdbIds.isEmpty()) {
            return List.of();
        }
        return movieRepository.findByTmdbIds(tmdbIds).stream()
                .map(movie -> toFeatures(movie, readPayload(movie), maxKeywords, maxCast))
                .toList();
    }

    private static MovieFeatures toFeatures(Movie movie, TmdbMovieDetails details, int maxKeywords, int maxCast) {
        List<MovieFeatures.Feature> genres = details.genres() == null ? List.of() : details.genres().stream()
                .map(genre -> new MovieFeatures.Feature(genre.id(), genre.name()))
                .toList();
        List<MovieFeatures.Feature> keywords = details.keywords() == null || details.keywords().keywords() == null
                ? List.of()
                : details.keywords().keywords().stream()
                        .limit(maxKeywords)
                        .map(keyword -> new MovieFeatures.Feature(keyword.id(), keyword.name()))
                        .toList();
        TmdbMovieDetails.Credits credits = details.credits();
        List<MovieFeatures.Feature> directors = credits == null || credits.crew() == null ? List.of()
                : credits.crew().stream()
                        .filter(member -> DIRECTOR.equals(member.job()))
                        .map(member -> new MovieFeatures.Feature(member.id(), member.name()))
                        .distinct()
                        .toList();
        List<MovieFeatures.Feature> cast = credits == null || credits.cast() == null ? List.of()
                : credits.cast().stream()
                        .limit(maxCast)
                        .map(member -> new MovieFeatures.Feature(member.id(), member.name()))
                        .toList();
        Integer year = movie.getReleaseDate() == null ? null : movie.getReleaseDate().getYear();
        return new MovieFeatures(movie.getTmdbId(), year, genres, keywords, directors, cast);
    }

    /**
     * Namen gespeicherter Genres, z. B. für den Geschmack auf dem Profil.
     *
     * @param genreIds TMDB-IDs der Genres
     * @return Name je TMDB-ID; unbekannte fehlen
     */
    @Transactional
    public Map<Integer, String> genreNames(Collection<Integer> genreIds) {
        if (genreIds.isEmpty()) {
            return Map.of();
        }
        return genreRepository.list("tmdbId in ?1", genreIds).stream()
                .collect(Collectors.toMap(Genre::getTmdbId, Genre::getName));
    }

    /**
     * Filmreihe mit den Teilen, die bis heute erschienen sind; Teile ohne Datum zählen als noch nicht
     * erschienen.
     *
     * @param collectionId ID der Filmreihe
     * @return Name und erschienene Teile
     * @throws ExternalServiceException  wenn TMDB nicht erreichbar ist
     * @throws ResourceNotFoundException wenn TMDB die Reihe nicht kennt
     */
    public CollectionFacts collectionFacts(long collectionId) {
        TmdbCollection collection = tmdb.collection(collectionId);
        LocalDate today = LocalDate.now(clock);
        Set<Long> released = collection.parts() == null ? Set.of() : collection.parts().stream()
                .filter(part -> isReleased(part, today))
                .map(TmdbMovieSummary::id)
                .collect(Collectors.toSet());
        return new CollectionFacts(collection.id(), collection.name(), released);
    }

    private static boolean isReleased(TmdbMovieSummary part, LocalDate today) {
        if (part.releaseDate() == null || part.releaseDate().isBlank()) {
            return false;
        }
        try {
            return !LocalDate.parse(part.releaseDate()).isAfter(today);
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    /**
     * Wo ein Film in einem Land läuft. Ohne Land gilt das Standardland.
     *
     * @param tmdbId  TMDB-ID
     * @param country Land als ISO-3166-1-Code oder {@code null}
     * @return Anbieter im Land
     */
    public ProvidersResponse getProviders(long tmdbId, String country) {
        String region = normalizeCountry(country);
        return mapper.toProviders(tmdbId, tmdb.providers(tmdbId), region);
    }

    /**
     * Alle Streamingdienste eines Landes, z. B. zur Auswahl der eigenen Dienste im Profil.
     *
     * @param country Land als ISO-3166-1-Code oder {@code null}
     * @return Anbieter, sortiert nach Bedeutung
     */
    public List<ProvidersResponse.Provider> getProviderCatalog(String country) {
        return mapper.toProviderList(tmdb.providerCatalog(normalizeCountry(country)).results());
    }

    private String normalizeCountry(String country) {
        if (country == null || country.isBlank()) {
            return defaultRegion;
        }
        String upper = country.trim().toUpperCase(Locale.ROOT);
        if (!upper.matches("[A-Z]{2}")) {
            throw new InvalidInputException("Das Land muss ein Code aus zwei Buchstaben sein, z. B. DE.");
        }
        return upper;
    }

    private void store(Movie movie, TmdbMovieDetails details, Instant now) {
        MovieDetailResponse detail = mapper.toDetail(details, now, false);
        movie.setTitle(detail.title() == null ? "" : detail.title());
        movie.setOriginalTitle(details.originalTitle());
        movie.setOverview(detail.overview());
        movie.setReleaseDate(detail.releaseDate());
        movie.setRuntime(detail.runtime());
        movie.setPosterPath(details.posterPath());
        movie.setBackdropPath(details.backdropPath());
        movie.setVoteAverage(detail.voteAverage());
        movie.setAgeRating(detail.ageRating());
        movie.setCollectionId(detail.collection() == null ? null : detail.collection().id());
        movie.setPayload(writePayload(details));
        movie.setFetchedAt(now);

        movie.getGenres().clear();
        if (details.genres() != null) {
            details.genres().forEach(genre -> movie.getGenres().add(findOrCreateGenre(genre)));
        }
        movie.getKeywords().clear();
        if (details.keywords() != null && details.keywords().keywords() != null) {
            details.keywords().keywords().forEach(keyword -> movie.getKeywords().add(
                    findOrCreateKeyword((int) keyword.id(), keyword.name())));
        }
        if (movie.getId() == null) {
            movieRepository.persist(movie);
        }
    }

    private Genre findOrCreateGenre(TmdbGenre tmdbGenre) {
        int tmdbId = (int) tmdbGenre.id();
        Genre genre = genreRepository.findByTmdbId(tmdbId).orElseGet(() -> {
            Genre created = new Genre(tmdbId, tmdbGenre.name());
            genreRepository.persist(created);
            return created;
        });
        genre.setName(tmdbGenre.name());
        return genre;
    }

    private Keyword findOrCreateKeyword(int tmdbId, String name) {
        return keywordRepository.findByTmdbId(tmdbId).orElseGet(() -> {
            Keyword created = new Keyword(tmdbId, name);
            keywordRepository.persist(created);
            return created;
        });
    }

    private String writePayload(TmdbMovieDetails details) {
        try {
            return objectMapper.writeValueAsString(details);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Cannot serialize TMDB payload", e);
        }
    }

    private TmdbMovieDetails readPayload(Movie movie) {
        try {
            return objectMapper.readValue(movie.getPayload(), TmdbMovieDetails.class);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Cannot read cached TMDB payload of movie " + movie.getTmdbId(), e);
        }
    }
}
