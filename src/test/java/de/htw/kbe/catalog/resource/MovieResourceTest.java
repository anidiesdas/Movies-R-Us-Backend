package de.htw.kbe.catalog.resource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.startsWith;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.github.tomakehurst.wiremock.client.WireMock;
import de.htw.kbe.support.TestAccounts;
import de.htw.kbe.support.TmdbWireMock;
import io.quarkus.test.common.TestResourceScope;
import io.quarkus.test.common.WithTestResource;
import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@QuarkusTest
@WithTestResource(value = TmdbWireMock.class, scope = TestResourceScope.GLOBAL)
class MovieResourceTest {

    private static final String AUTHORIZATION = "Authorization";
    private static final String BEARER = "Bearer ";
    private static final String SEARCH = "/api/movies/search";
    private static final String MOVIE = "/api/movies/{id}";
    private static final String TRENDING = "/api/movies/lists/trending";
    private static final String ITEMS = "items";

    private static final String TITLE = "Interstellar";
    private static final String COUNTRY = "country";
    private static final String PROVIDERS = "/api/movies/{id}/providers";

    private String token;

    @BeforeEach
    void setUp() {
        token = TestAccounts.accessToken();
    }

    @Test
    void search_withoutToken_isPublic() {
        given().queryParam("q", TITLE)
                .when().get(SEARCH)
                .then().statusCode(200).body(ITEMS, hasSize(5));
    }

    @Test
    void catalog_withoutToken_showsListsDetailsVideosAndProviders() {
        given().when().get(TRENDING).then().statusCode(200).body("$", hasSize(5));
        given().when().get(MOVIE, TmdbWireMock.MOVIE_ID).then().statusCode(200).body("title", equalTo(TITLE));
        given().when().get("/api/movies/{id}/videos", TmdbWireMock.MOVIE_ID).then().statusCode(200);
        given().queryParam(COUNTRY, "DE").when().get(PROVIDERS, TmdbWireMock.MOVIE_ID).then().statusCode(200);
    }

    @Test
    void catalog_withInvalidToken_staysPublic() {
        given().header(AUTHORIZATION, BEARER + "abgelaufen").when().get(TRENDING)
                .then().statusCode(200);
    }

    @Test
    void search_withQuery_returnsMappedPage() {
        given().header(AUTHORIZATION, BEARER + token).queryParam("q", TITLE)

                .when().get(SEARCH)

                .then().statusCode(200)
                .body("page", equalTo(0))
                .body(ITEMS, hasSize(5))
                .body("items[0].tmdbId", equalTo((int) TmdbWireMock.MOVIE_ID))
                .body("items[0].posterUrl", startsWith("https://image.tmdb.org/t/p/w500/"));
    }

    @Test
    void search_withOneCharacter_returnsEmptyPageWithoutCallingTmdb() {
        int before = TmdbWireMock.server().findAll(WireMock.getRequestedFor(
                WireMock.urlPathEqualTo("/search/movie"))).size();

        given().header(AUTHORIZATION, BEARER + token).queryParam("q", " a ")
                .when().get(SEARCH)
                .then().statusCode(200).body(ITEMS, empty()).body("total", equalTo(0));

        int after = TmdbWireMock.server().findAll(WireMock.getRequestedFor(
                WireMock.urlPathEqualTo("/search/movie"))).size();
        assertEquals(before, after);
    }

    @Test
    void search_withNegativePage_returnsBadRequest() {
        given().header(AUTHORIZATION, BEARER + token).queryParam("q", TITLE).queryParam("page", -1)
                .when().get(SEARCH)
                .then().statusCode(400);
    }

    @Test
    void list_trending_returnsMovies() {
        given().header(AUTHORIZATION, BEARER + token)
                .when().get(TRENDING)
                .then().statusCode(200).body("$", hasSize(5));
    }

    @Test
    void list_unknownType_returnsBadRequest() {
        given().header(AUTHORIZATION, BEARER + token)
                .when().get("/api/movies/lists/lieblinge")
                .then().statusCode(400);
    }

    @Test
    void getMovie_known_returnsDetailsWithCastVideosAndAgeRating() {
        given().header(AUTHORIZATION, BEARER + token)

                .when().get(MOVIE, TmdbWireMock.MOVIE_ID)

                .then().statusCode(200)
                .body("tmdbId", equalTo((int) TmdbWireMock.MOVIE_ID))
                .body("title", equalTo(TITLE))
                .body("runtime", equalTo(169))
                .body("genres.name", hasItem("Abenteuer"))
                .body("directors.name", hasItem("Christopher Nolan"))
                .body("cast", hasSize(12))
                .body("videos[0].key", equalTo("trailerDE"))
                .body("videos", hasSize(2))
                .body("ageRating", equalTo("12"))
                .body("stale", equalTo(false))
                .body("fetchedAt", notNullValue());
    }

    @Test
    void getMovie_unknown_returnsNotFound() {
        given().header(AUTHORIZATION, BEARER + token)
                .when().get(MOVIE, TmdbWireMock.UNKNOWN_ID)
                .then().statusCode(404).body("message", equalTo("Diesen Film gibt es nicht."));
    }

    @Test
    void getMovie_whenTmdbFails_returnsServiceUnavailable() {
        given().header(AUTHORIZATION, BEARER + token)
                .when().get(MOVIE, TmdbWireMock.BROKEN_ID)
                .then().statusCode(503).body("status", equalTo(503));
    }

    @Test
    void getVideos_known_returnsYoutubeTrailersOnly() {
        given().header(AUTHORIZATION, BEARER + token)
                .when().get("/api/movies/{id}/videos", TmdbWireMock.MOVIE_ID)
                .then().statusCode(200).body("key", contains("trailerDE", "teaserEN"));
    }

    @Test
    void getProviders_withCountry_returnsProvidersAndAttribution() {
        given().header(AUTHORIZATION, BEARER + token).queryParam(COUNTRY, "de")

                .when().get(PROVIDERS, TmdbWireMock.MOVIE_ID)

                .then().statusCode(200)
                .body(COUNTRY, equalTo("DE"))
                .body("attribution", equalTo("Anbieterdaten von JustWatch"))
                .body("availableCountries", hasItem("US"));
    }

    @Test
    void getProviders_withInvalidCountry_returnsBadRequest() {
        given().header(AUTHORIZATION, BEARER + token).queryParam(COUNTRY, "Deutschland")
                .when().get(PROVIDERS, TmdbWireMock.MOVIE_ID)
                .then().statusCode(400);
    }
}
