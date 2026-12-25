package de.htw.kbe.catalog.resource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;

import de.htw.kbe.support.TmdbWireMock;
import io.quarkus.test.common.TestResourceScope;
import io.quarkus.test.common.WithTestResource;
import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

@QuarkusTest
@WithTestResource(value = TmdbWireMock.class, scope = TestResourceScope.GLOBAL)
class PersonResourceTest {

    private static final String SEARCH = "/api/people/search";
    private static final String QUERY = "q";

    @Test
    void search_withName_returnsPeopleWithUpToThreeKnownMovies() {
        given().queryParam(QUERY, "Nolan").when().get(SEARCH)
                .then().statusCode(200)
                .body("items", hasSize(2))
                .body("items[0].tmdbId", equalTo(525))
                .body("items[0].name", equalTo("Christopher Nolan"))
                .body("items[0].department", equalTo("Directing"))
                .body("items[0].profileUrl", equalTo("https://image.tmdb.org/t/p/w185/nolan.jpg"))
                .body("items[0].knownFor.title", contains("Interstellar", "Inception", "The Dark Knight"));
    }

    @Test
    void search_personWithoutPhoto_hasNullProfileUrl() {
        given().queryParam(QUERY, "Person").when().get(SEARCH)
                .then().statusCode(200)
                .body("items[1].profileUrl", nullValue())
                .body("items[1].knownFor", empty());
    }

    @Test
    void search_shortQuery_returnsEmptyPage() {
        given().queryParam(QUERY, "N").when().get(SEARCH)
                .then().statusCode(200)
                .body("items", empty());
    }

    @Test
    void search_negativePage_returnsBadRequest() {
        given().queryParam(QUERY, "Nolan").queryParam("page", -1).when().get(SEARCH)
                .then().statusCode(400);
    }
}
