package de.htw.kbe.catalog.service;

import de.htw.kbe.catalog.dto.CollectionResponse;
import de.htw.kbe.catalog.dto.MovieDetailResponse;
import de.htw.kbe.catalog.dto.MovieSummaryResponse;
import de.htw.kbe.catalog.dto.PersonSummaryResponse;
import de.htw.kbe.catalog.dto.ProvidersResponse;
import de.htw.kbe.catalog.dto.TmdbCollection;
import de.htw.kbe.catalog.dto.TmdbMovieDetails;
import de.htw.kbe.catalog.dto.TmdbMovieSummary;
import de.htw.kbe.catalog.dto.TmdbPersonPage;
import de.htw.kbe.catalog.dto.TmdbWatchProviders;
import de.htw.kbe.common.config.MoviesRusConfig;
import jakarta.enterprise.context.ApplicationScoped;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Übersetzt Antworten von TMDB in die eigenen DTOs.
 *
 * <p>Hier wird festgelegt, was das Frontend sieht: volle Bild-URLs, Jahr statt Datumstext, deutscher
 * Titel mit Rückfall auf den Originaltitel, nur YouTube-Trailer (bester zuerst) und die wichtigste
 * Besetzung.
 */
@ApplicationScoped
public class MovieMapper {

    static final int MAX_CAST = 12;

    private static final String POSTER_SIZE = "w500";
    private static final String BACKDROP_SIZE = "w1280";
    private static final String PROFILE_SIZE = "w185";
    private static final String LOGO_SIZE = "w92";
    private static final String MEDIA_MOVIE = "movie";
    private static final int MAX_KNOWN_FOR = 3;
    private static final String YOUTUBE = "YouTube";
    private static final String TRAILER = "Trailer";
    private static final String DIRECTOR = "Director";
    private static final int THEATRICAL_RELEASE = 3;

    private final String imageBaseUrl;
    private final String defaultRegion;

    /**
     * Erstellt den Mapper; Quarkus übergibt die Konfiguration.
     *
     * @param config Einstellungen mit Bild-Basis-URL und Standardland
     */
    public MovieMapper(MoviesRusConfig config) {
        this.imageBaseUrl = config.tmdb().imageBaseUrl();
        this.defaultRegion = config.tmdb().defaultRegion();
    }

    /**
     * Kurzform aus einem Such- oder Listenergebnis.
     *
     * @param movie Film von TMDB
     * @return Kurzform
     */
    public MovieSummaryResponse toSummary(TmdbMovieSummary movie) {
        LocalDate releaseDate = parseDate(movie.releaseDate());
        return new MovieSummaryResponse(movie.id(), titleOf(movie.title(), movie.originalTitle()),
                movie.originalTitle(), yearOf(releaseDate), releaseDate, blankToNull(movie.overview()),
                imageUrl(POSTER_SIZE, movie.posterPath()), imageUrl(BACKDROP_SIZE, movie.backdropPath()),
                positiveOrNull(movie.voteAverage()));
    }

    /**
     * Kurzform aus den Details eines Films, z. B. für Gruppenfilme.
     *
     * @param detail Details
     * @return Kurzform
     */
    public MovieSummaryResponse toSummary(MovieDetailResponse detail) {
        return new MovieSummaryResponse(detail.tmdbId(), detail.title(), detail.originalTitle(), detail.year(),
                detail.releaseDate(), detail.overview(), detail.posterUrl(), detail.backdropUrl(),
                detail.voteAverage());
    }

    /**
     * Alle Details für die Detailansicht.
     *
     * @param movie     Details von TMDB
     * @param fetchedAt wann die Daten geladen wurden
     * @param stale     ob es ein älterer Stand ist, weil TMDB nicht erreichbar war
     * @return Details
     */
    public MovieDetailResponse toDetail(TmdbMovieDetails movie, Instant fetchedAt, boolean stale) {
        LocalDate releaseDate = parseDate(movie.releaseDate());
        TmdbMovieDetails.Collection collection = movie.collection();
        return new MovieDetailResponse(
                movie.id(),
                titleOf(movie.title(), movie.originalTitle()),
                movie.originalTitle(),
                yearOf(releaseDate),
                releaseDate,
                positiveOrNull(movie.runtime()),
                blankToNull(movie.tagline()),
                blankToNull(movie.overview()),
                imageUrl(POSTER_SIZE, movie.posterPath()),
                imageUrl(BACKDROP_SIZE, movie.backdropPath()),
                positiveOrNull(movie.voteAverage()),
                movie.voteCount() == null ? 0 : movie.voteCount(),
                ageRatingOf(movie).orElse(null),
                movie.originalLanguage(),
                blankToNull(movie.imdbId()),
                nullToEmpty(movie.genres()).stream()
                        .map(genre -> new MovieDetailResponse.GenreRef((int) genre.id(), genre.name()))
                        .toList(),
                directorsOf(movie),
                castOf(movie),
                videosOf(movie),
                collection == null ? null : new MovieDetailResponse.CollectionRef(collection.id(),
                        collection.name(), imageUrl(POSTER_SIZE, collection.posterPath())),
                fetchedAt,
                stale);
    }

    /**
     * Filmreihe mit allen Teilen, nach Erscheinungsdatum sortiert (ohne Datum am Ende).
     *
     * @param collection Filmreihe von TMDB
     * @return Filmreihe
     */
    public CollectionResponse toCollection(TmdbCollection collection) {
        List<MovieSummaryResponse> parts = nullToEmpty(collection.parts()).stream()
                .map(this::toSummary)
                .sorted(Comparator.comparing(MovieSummaryResponse::releaseDate,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();
        return new CollectionResponse(collection.id(), collection.name(), blankToNull(collection.overview()),
                imageUrl(POSTER_SIZE, collection.posterPath()), imageUrl(BACKDROP_SIZE, collection.backdropPath()),
                parts);
    }

    /**
     * Anbieter eines Films in einem Land.
     *
     * @param tmdbId    TMDB-ID des Films
     * @param providers Anbieter aller Länder von TMDB
     * @param country   gewünschtes Land als ISO-3166-1-Code
     * @return Anbieter im Land, leer, wenn der Film dort nicht läuft
     */
    public ProvidersResponse toProviders(long tmdbId, TmdbWatchProviders providers, String country) {
        Map<String, TmdbWatchProviders.Country> byCountry =
                providers.results() == null ? Map.of() : providers.results();
        TmdbWatchProviders.Country inCountry = byCountry.get(country);
        List<String> countries = byCountry.keySet().stream().sorted().toList();
        if (inCountry == null) {
            return new ProvidersResponse(tmdbId, country, null, List.of(), List.of(), List.of(), countries,
                    ProvidersResponse.ATTRIBUTION);
        }
        return new ProvidersResponse(tmdbId, country, inCountry.link(), toProviderList(inCountry.flatrate()),
                toProviderList(inCountry.rent()), toProviderList(inCountry.buy()), countries,
                ProvidersResponse.ATTRIBUTION);
    }

    /**
     * Anbieter, sortiert nach der Reihenfolge von TMDB.
     *
     * @param providers Anbieter von TMDB, darf {@code null} sein
     * @return Anbieter
     */
    public List<ProvidersResponse.Provider> toProviderList(List<TmdbWatchProviders.Provider> providers) {
        return nullToEmpty(providers).stream()
                .sorted(Comparator.comparingInt(TmdbWatchProviders.Provider::displayPriority))
                .map(provider -> new ProvidersResponse.Provider(provider.id(), provider.name(),
                        imageUrl(LOGO_SIZE, provider.logoPath())))
                .toList();
    }

    /**
     * Altersfreigabe im Standardland, bevorzugt die des Kinostarts.
     *
     * @param movie Details von TMDB
     * @return Freigabe, z. B. {@code 12}
     */
    public Optional<String> ageRatingOf(TmdbMovieDetails movie) {
        if (movie.releaseDates() == null) {
            return Optional.empty();
        }
        return nullToEmpty(movie.releaseDates().results()).stream()
                .filter(country -> defaultRegion.equals(country.country()))
                .flatMap(country -> nullToEmpty(country.releaseDates()).stream())
                .filter(release -> release.certification() != null && !release.certification().isBlank())
                .min(Comparator.comparingInt(release -> release.type() == THEATRICAL_RELEASE ? 0 : 1))
                .map(TmdbMovieDetails.Release::certification);
    }

    /**
     * Kurzform einer Person aus der Suche; von den bekannten Werken bleiben bis zu drei Filme.
     *
     * @param person Person von TMDB
     * @return Kurzform
     */
    public PersonSummaryResponse toPersonSummary(TmdbPersonPage.Person person) {
        List<PersonSummaryResponse.KnownFor> knownFor = nullToEmpty(person.knownFor()).stream()
                .filter(work -> MEDIA_MOVIE.equals(work.mediaType()) && work.title() != null)
                .limit(MAX_KNOWN_FOR)
                .map(work -> new PersonSummaryResponse.KnownFor(work.id(), work.title()))
                .toList();
        return new PersonSummaryResponse(person.id(), person.name(), person.knownForDepartment(),
                imageUrl(PROFILE_SIZE, person.profilePath()), knownFor);
    }

    /**
     * Baut die volle URL eines Bildes von TMDB.
     *
     * @param size Größe, z. B. {@code w500}
     * @param path Pfad von TMDB, z. B. {@code /abc.jpg}
     * @return volle URL oder {@code null}, wenn es kein Bild gibt
     */
    public String imageUrl(String size, String path) {
        if (path == null || path.isBlank()) {
            return null;
        }
        return imageBaseUrl + "/" + size + path;
    }

    /**
     * Liest ein Datum von TMDB; leere oder ungültige Werte ergeben {@code null}.
     *
     * @param value Datum im Format {@code yyyy-MM-dd}
     * @return Datum oder {@code null}
     */
    public static LocalDate parseDate(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private List<MovieDetailResponse.Person> directorsOf(TmdbMovieDetails movie) {
        if (movie.credits() == null) {
            return List.of();
        }
        return nullToEmpty(movie.credits().crew()).stream()
                .filter(member -> DIRECTOR.equals(member.job()))
                .map(member -> new MovieDetailResponse.Person(member.id(), member.name(), member.job(),
                        imageUrl(PROFILE_SIZE, member.profilePath())))
                .toList();
    }

    private List<MovieDetailResponse.Person> castOf(TmdbMovieDetails movie) {
        if (movie.credits() == null) {
            return List.of();
        }
        return nullToEmpty(movie.credits().cast()).stream()
                .sorted(Comparator.comparingInt(TmdbMovieDetails.CastMember::order))
                .limit(MAX_CAST)
                .map(member -> new MovieDetailResponse.Person(member.id(), member.name(), member.character(),
                        imageUrl(PROFILE_SIZE, member.profilePath())))
                .toList();
    }

    private static List<MovieDetailResponse.Video> videosOf(TmdbMovieDetails movie) {
        if (movie.videos() == null) {
            return List.of();
        }
        return nullToEmpty(movie.videos().results()).stream()
                .filter(video -> YOUTUBE.equals(video.site()) && video.key() != null)
                .filter(video -> TRAILER.equals(video.type()) || "Teaser".equals(video.type()))
                .sorted(Comparator.comparingInt(MovieMapper::videoRank))
                .map(video -> new MovieDetailResponse.Video(video.key(), video.name(), video.type(),
                        video.language(), video.official()))
                .toList();
    }

    /** Kleinere Zahl = besser: Trailer vor Teaser, Deutsch vor anderen Sprachen, offiziell zuerst. */
    private static int videoRank(TmdbMovieDetails.Video video) {
        int rank = TRAILER.equals(video.type()) ? 0 : 4;
        rank += "de".equals(video.language()) ? 0 : 2;
        rank += video.official() ? 0 : 1;
        return rank;
    }

    private static String titleOf(String title, String originalTitle) {
        return title == null || title.isBlank() ? originalTitle : title;
    }

    private static Integer yearOf(LocalDate date) {
        return date == null ? null : date.getYear();
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }

    private static Double positiveOrNull(Double value) {
        return value == null || value <= 0 ? null : value;
    }

    private static Integer positiveOrNull(Integer value) {
        return value == null || value <= 0 ? null : value;
    }

    private static <T> List<T> nullToEmpty(List<T> list) {
        return list == null ? List.of() : list.stream().filter(Objects::nonNull).toList();
    }
}
