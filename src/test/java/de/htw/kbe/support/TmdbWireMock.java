package de.htw.kbe.support;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathMatching;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;

import com.github.tomakehurst.wiremock.WireMockServer;
import io.quarkus.test.common.QuarkusTestResourceLifecycleManager;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * Simuliert TMDB für alle {@code @QuarkusTest}s. Die Antworten liegen in {@code src/test/resources/catalog/}.
 *
 * <p>Bekannte Filme: {@value #MOVIE_ID} (vollständig), {@value #UNKNOWN_ID} (TMDB antwortet {@code 404}),
 * {@value #BROKEN_ID} (TMDB antwortet {@code 500}).
 */
public class TmdbWireMock implements QuarkusTestResourceLifecycleManager {

    /** Film mit allen Daten (Interstellar). */
    public static final long MOVIE_ID = 157_336L;

    /** Film, den TMDB nicht kennt. */
    public static final long UNKNOWN_ID = 404_404L;

    /** Film, bei dem TMDB einen Fehler meldet. */
    public static final long BROKEN_ID = 500_500L;

    /** Filmreihe aus den Testdaten. */
    public static final long COLLECTION_ID = 10L;

    /** Erster Teil der Filmreihe {@link #COLLECTION_ID}. */
    public static final long COLLECTION_PART_ID = 11L;

    /** Zweiter erschienener Teil der Filmreihe {@link #COLLECTION_ID}; ein dritter hat kein Datum. */
    public static final long COLLECTION_SECOND_PART_ID = 1891L;

    /** Lesezugriffs-Token, das die Tests verwenden; kein echter Schlüssel. */
    public static final String TOKEN = "header.payload.signature";

    private static final String MOVIE = "/movie/";
    private static final String JSON = "application/json";
    private static final String CONTENT_TYPE = "Content-Type";

    private static WireMockServer server;

    /**
     * Der laufende Server, z. B. um Aufrufe zu zählen.
     *
     * @return Server
     */
    public static WireMockServer server() {
        return server;
    }

    @Override
    public Map<String, String> start() {
        server = new WireMockServer(wireMockConfig().dynamicPort());
        server.start();
        stubJson("/search/movie", "tmdb-search.json");
        stubJson("/trending/movie/week", "tmdb-trending.json");
        stubJson("/movie/popular", "tmdb-trending.json");
        stubJson(MOVIE + MOVIE_ID, "tmdb-movie.json");
        stubJson(MOVIE + MOVIE_ID + "/watch/providers", "tmdb-providers.json");
        stubJson("/collection/" + COLLECTION_ID, "tmdb-collection.json");
        stubJson(MOVIE + COLLECTION_PART_ID, "tmdb-movie-11.json");
        stubJson(MOVIE + COLLECTION_SECOND_PART_ID, "tmdb-movie-1891.json");
        stubJson("/watch/providers/movie", "tmdb-provider-catalog.json");
        server.stubFor(get(urlPathMatching(MOVIE + UNKNOWN_ID + ".*"))
                .willReturn(aResponse().withStatus(404).withHeader(CONTENT_TYPE, JSON)
                        .withBody("{\"status_code\":34}")));
        server.stubFor(get(urlPathMatching(MOVIE + BROKEN_ID + ".*"))
                .willReturn(aResponse().withStatus(500)));
        return Map.of(
                "quarkus.rest-client.tmdb.url", server.baseUrl(),
                "moviesrus.tmdb.api-token", TOKEN);
    }

    @Override
    public void stop() {
        if (server != null) {
            server.stop();
        }
    }

    private static void stubJson(String path, String file) {
        server.stubFor(get(urlPathEqualTo(path))
                .withHeader("Authorization", equalTo("Bearer " + TOKEN))
                .willReturn(aResponse().withHeader(CONTENT_TYPE, JSON).withBody(read(file))));
    }

    private static String read(String file) {
        try (InputStream in = TmdbWireMock.class.getResourceAsStream("/catalog/" + file)) {
            if (in == null) {
                throw new IllegalStateException("Missing test file " + file);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
