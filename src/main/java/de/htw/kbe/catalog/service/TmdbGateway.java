package de.htw.kbe.catalog.service;

import de.htw.kbe.catalog.client.TmdbClient;
import de.htw.kbe.catalog.dto.MovieListType;
import de.htw.kbe.catalog.dto.TmdbCollection;
import de.htw.kbe.catalog.dto.TmdbMovieDetails;
import de.htw.kbe.catalog.dto.TmdbMoviePage;
import de.htw.kbe.catalog.dto.TmdbPersonPage;
import de.htw.kbe.catalog.dto.TmdbWatchProviders;
import de.htw.kbe.common.ExternalServiceException;
import de.htw.kbe.common.ResourceNotFoundException;
import io.quarkus.cache.CacheResult;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.WebApplicationException;
import java.util.function.Supplier;
import org.eclipse.microprofile.rest.client.inject.RestClient;

/**
 * Einziger Zugang zu TMDB: hält Suchergebnisse, Listen und Anbieter im Zwischenspeicher und übersetzt
 * Fehler von TMDB in die Fehler der App.
 *
 * <p>TMDB {@code 404} wird zu {@code 404}; Zeitüberschreitung, Netzfehler, {@code 401}, {@code 429}
 * und {@code 5xx} von TMDB werden zu {@code 503}. Ein Fehler von TMDB darf nie als {@code 401} beim
 * Frontend ankommen, sonst würde die Person abgemeldet.
 */
@ApplicationScoped
public class TmdbGateway {

    static final String LANGUAGE = "de-DE";
    static final String APPEND = "credits,videos,release_dates,keywords";
    static final String VIDEO_LANGUAGES = "de,en,null";
    static final String UNAVAILABLE =
            "Die Filmdatenbank ist gerade nicht erreichbar. Bitte versuche es gleich noch einmal.";

    private static final int NOT_FOUND = 404;

    private final TmdbClient tmdb;

    /**
     * Erstellt das Gateway; Quarkus übergibt den REST-Client.
     *
     * @param tmdb REST-Client für TMDB
     */
    public TmdbGateway(@RestClient TmdbClient tmdb) {
        this.tmdb = tmdb;
    }

    /**
     * Sucht Filme; Ergebnisse bleiben eine Stunde im Zwischenspeicher.
     *
     * @param query Suchbegriff
     * @param page  Seite bei TMDB, beginnt bei 1
     * @return eine Seite mit Treffern
     */
    @CacheResult(cacheName = "tmdb-search")
    public TmdbMoviePage search(String query, int page) {
        return call(() -> tmdb.searchMovies(query, LANGUAGE, page, false), null);
    }

    /**
     * Sucht Personen; Ergebnisse bleiben eine Stunde im Zwischenspeicher.
     *
     * @param query Suchbegriff
     * @param page  Seite bei TMDB, beginnt bei 1
     * @return eine Seite mit Treffern
     */
    @CacheResult(cacheName = "tmdb-search-people")
    public TmdbPersonPage searchPeople(String query, int page) {
        return call(() -> tmdb.searchPeople(query, LANGUAGE, page, false), null);
    }

    /**
     * Lädt eine feste Liste der Startseite; eine Stunde im Zwischenspeicher.
     *
     * @param type   Art der Liste
     * @param region Land für Kinostarts
     * @return erste Seite der Liste
     */
    @CacheResult(cacheName = "tmdb-lists")
    public TmdbMoviePage list(MovieListType type, String region) {
        return call(() -> switch (type) {
            case TRENDING -> tmdb.getTrending(LANGUAGE);
            case POPULAR -> tmdb.getList("popular", LANGUAGE, region);
            case TOP_RATED -> tmdb.getList("top_rated", LANGUAGE, region);
            case UPCOMING -> tmdb.getList("upcoming", LANGUAGE, region);
            case NOW_PLAYING -> tmdb.getList("now_playing", LANGUAGE, region);
        }, null);
    }

    /**
     * Lädt die Details eines Films in einem Aufruf (Besetzung, Videos, Freigaben, Stichwörter).
     * Zwischengespeichert wird in der Datenbank, siehe {@link CatalogService}.
     *
     * @param tmdbId TMDB-ID
     * @return die Details
     * @throws ResourceNotFoundException wenn TMDB den Film nicht kennt
     */
    public TmdbMovieDetails movie(long tmdbId) {
        return call(() -> tmdb.getMovie(tmdbId, LANGUAGE, APPEND, VIDEO_LANGUAGES), "Diesen Film gibt es nicht.");
    }

    /**
     * Lädt eine Filmreihe; einen Tag im Zwischenspeicher.
     *
     * @param collectionId ID der Filmreihe
     * @return die Filmreihe
     * @throws ResourceNotFoundException wenn TMDB die Filmreihe nicht kennt
     */
    @CacheResult(cacheName = "tmdb-collections")
    public TmdbCollection collection(long collectionId) {
        return call(() -> tmdb.getCollection(collectionId, LANGUAGE), "Diese Filmreihe gibt es nicht.");
    }

    /**
     * Lädt die Anbieter eines Films für alle Länder; 24 Stunden im Zwischenspeicher.
     *
     * @param tmdbId TMDB-ID
     * @return Anbieter je Land
     */
    @CacheResult(cacheName = "tmdb-providers")
    public TmdbWatchProviders providers(long tmdbId) {
        return call(() -> tmdb.getWatchProviders(tmdbId), "Diesen Film gibt es nicht.");
    }

    /**
     * Lädt alle Anbieter eines Landes; 24 Stunden im Zwischenspeicher.
     *
     * @param region Land als ISO-3166-1-Code
     * @return Anbieter
     */
    @CacheResult(cacheName = "tmdb-provider-catalog")
    public TmdbWatchProviders.ProviderList providerCatalog(String region) {
        return call(() -> tmdb.getProviderCatalog(LANGUAGE, region), null);
    }

    private static <T> T call(Supplier<T> request, String notFoundMessage) {
        try {
            return request.get();
        } catch (WebApplicationException e) {
            if (notFoundMessage != null && e.getResponse().getStatus() == NOT_FOUND) {
                throw new ResourceNotFoundException(notFoundMessage, e);
            }
            throw new ExternalServiceException(UNAVAILABLE, e);
        } catch (ProcessingException e) {
            throw new ExternalServiceException(UNAVAILABLE, e);
        }
    }
}
