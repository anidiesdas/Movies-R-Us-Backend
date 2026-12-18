package de.htw.kbe.catalog.resource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.equalTo;

import de.htw.kbe.support.TestAccounts;
import de.htw.kbe.support.TmdbWireMock;
import io.quarkus.test.common.TestResourceScope;
import io.quarkus.test.common.WithTestResource;
import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

@QuarkusTest
@WithTestResource(value = TmdbWireMock.class, scope = TestResourceScope.GLOBAL)
class CollectionResourceTest {

    private static final String COLLECTION = "/api/collections/{id}";

    @Test
    void get_withoutToken_isPublic() {
        given().when().get(COLLECTION, TmdbWireMock.COLLECTION_ID)
                .then().statusCode(200).body("name", equalTo("Star Wars Collection"));
    }

    @Test
    void get_known_returnsPartsSortedByDateWithUndatedLast() {
        given().header("Authorization", "Bearer " + TestAccounts.accessToken())

                .when().get(COLLECTION, TmdbWireMock.COLLECTION_ID)

                .then().statusCode(200)
                .body("name", equalTo("Star Wars Collection"))
                .body("parts.tmdbId", contains(11, 1891, 99));
    }

    @Test
    void get_unknown_returnsNotFound() {
        given().header("Authorization", "Bearer " + TestAccounts.accessToken())
                .when().get(COLLECTION, 77)
                .then().statusCode(404).body("message", equalTo("Diese Filmreihe gibt es nicht."));
    }
}
