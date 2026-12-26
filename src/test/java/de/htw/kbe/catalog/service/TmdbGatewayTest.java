package de.htw.kbe.catalog.service;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathMatching;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.github.tomakehurst.wiremock.http.Fault;
import com.github.tomakehurst.wiremock.verification.LoggedRequest;
import de.htw.kbe.support.TmdbWireMock;
import io.quarkus.test.common.TestResourceScope;
import io.quarkus.test.common.WithTestResource;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.response.ValidatableResponse;
import java.util.List;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;

/**
 * Stabilität des Katalogs, wenn TMDB langsam ist, abbricht oder Fehler meldet: Die API antwortet immer mit
 * {@code 503} und deutscher Meldung, nie mit {@code 500} (CLAUDE.md, Grenzfälle für Meilenstein 3).
 */
@QuarkusTest
@WithTestResource(value = TmdbWireMock.class, scope = TestResourceScope.GLOBAL)
class TmdbGatewayTest {

    private static final String MOVIE = "/api/movies/{id}";
    private static final String PROVIDERS = "/api/movies/{id}/providers";
    private static final String VIDEOS = "/api/movies/{id}/videos";
    private static final String TMDB_MOVIE = "/movie/";
    private static final String STATUS = "status";
    private static final String MESSAGE = "message";
    private static final String JSON = "application/json";
    private static final String CONTENT_TYPE = "Content-Type";
    private static final int TIMEOUT_ID = 503_001;
    private static final int RESET_ID = 503_002;
    private static final int RATE_LIMIT_ID = 503_003;
    private static final int GARBAGE_ID = 503_004;
    private static final int BARE_ID = 777_001;
    private static final int FAILING_COLLECTION_ID = 503_005;

    @Test
    void getMovie_tmdbSlowerThanReadTimeout_returnsServiceUnavailable() {
        TmdbWireMock.server().stubFor(get(urlPathEqualTo(TMDB_MOVIE + TIMEOUT_ID))
                .willReturn(aResponse().withFixedDelay(6_000).withHeader(CONTENT_TYPE, JSON).withBody("{}")));

        unavailable(given().when().get(MOVIE, TIMEOUT_ID).then());
    }

    @Test
    void getMovie_connectionReset_returnsServiceUnavailable() {
        TmdbWireMock.server().stubFor(get(urlPathEqualTo(TMDB_MOVIE + RESET_ID))
                .willReturn(aResponse().withFault(Fault.CONNECTION_RESET_BY_PEER)));

        unavailable(given().when().get(MOVIE, RESET_ID).then());
    }

    @Test
    void getMovie_tooManyRequestsAtTmdb_returnsServiceUnavailable() {
        TmdbWireMock.server().stubFor(get(urlPathEqualTo(TMDB_MOVIE + RATE_LIMIT_ID))
                .willReturn(aResponse().withStatus(429).withHeader("Retry-After", "10")));

        unavailable(given().when().get(MOVIE, RATE_LIMIT_ID).then());
    }

    @Test
    void getMovie_brokenJsonFromTmdb_returnsServiceUnavailable() {
        TmdbWireMock.server().stubFor(get(urlPathEqualTo(TMDB_MOVIE + GARBAGE_ID))
                .willReturn(aResponse().withHeader(CONTENT_TYPE, JSON).withBody("{\"id\": ")));

        unavailable(given().when().get(MOVIE, GARBAGE_ID).then());
    }

    @Test
    void getMovie_withoutPosterRuntimeAndGermanTitle_hasNullFieldsAndOriginalTitle() {
        TmdbWireMock.server().stubFor(get(urlPathEqualTo(TMDB_MOVIE + BARE_ID))
                .willReturn(aResponse().withHeader(CONTENT_TYPE, JSON).withBody(
                        "{\"id\":" + BARE_ID + ",\"title\":null,\"original_title\":\"Sans Titre\"}")));

        given().when().get(MOVIE, BARE_ID)

                .then().statusCode(200)
                .body("title", Matchers.equalTo("Sans Titre"))
                .body("posterUrl", nullValue())
                .body("backdropUrl", nullValue())
                .body("runtime", nullValue());
    }

    @Test
    void search_whenTmdbFails_returnsServiceUnavailable() {
        TmdbWireMock.server().stubFor(get(urlPathEqualTo("/search/movie")).atPriority(1)
                .withQueryParam("query", equalTo("tmdb kaputt"))
                .willReturn(aResponse().withStatus(500)));

        unavailable(given().queryParam("q", "tmdb kaputt").when().get("/api/movies/search").then());
    }

    @Test
    void searchMoviesAndPeople_alwaysExcludeAdultContent() {
        given().queryParam("q", "Interstellar").when().get("/api/movies/search").then().statusCode(200);
        given().queryParam("q", "Nolan").when().get("/api/people/search").then().statusCode(200);

        for (String path : List.of("/search/movie", "/search/person")) {
            List<LoggedRequest> requests = TmdbWireMock.server().findAll(getRequestedFor(urlPathEqualTo(path)));
            assertFalse(requests.isEmpty(), path);
            for (LoggedRequest request : requests) {
                assertEquals("false", request.queryParameter("include_adult").firstValue(), request.getUrl());
            }
        }
    }

    @Test
    void collection_whenTmdbFails_returnsServiceUnavailable() {
        TmdbWireMock.server().stubFor(get(urlPathMatching("/collection/" + FAILING_COLLECTION_ID))
                .willReturn(aResponse().withStatus(502)));

        unavailable(given().when().get("/api/collections/{id}", FAILING_COLLECTION_ID).then());
    }

    @Test
    void videosAndProviders_unknownMovie_returnNotFound() {
        given().when().get(VIDEOS, TmdbWireMock.UNKNOWN_ID).then().statusCode(404);
        given().when().get(PROVIDERS, TmdbWireMock.UNKNOWN_ID).then().statusCode(404);
    }

    @Test
    void videosAndProviders_whenTmdbFails_returnServiceUnavailable() {
        unavailable(given().when().get(VIDEOS, TmdbWireMock.BROKEN_ID).then());
        unavailable(given().when().get(PROVIDERS, TmdbWireMock.BROKEN_ID).then());
    }

    @Test
    void providers_withoutCountry_useGermanyAsDefault() {
        given().when().get(PROVIDERS, TmdbWireMock.MOVIE_ID)

                .then().statusCode(200).body("country", Matchers.equalTo("DE"));
    }

    private static void unavailable(ValidatableResponse response) {
        response.statusCode(503)
                .body(STATUS, Matchers.equalTo(503))
                .body("error", Matchers.notNullValue())
                .body(MESSAGE, Matchers.not(Matchers.emptyOrNullString()))
                .body(MESSAGE, Matchers.not(Matchers.containsStringIgnoringCase("exception")));
    }
}
