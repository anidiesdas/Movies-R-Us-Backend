package de.htw.kbe.catalog.resource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;

import de.htw.kbe.support.TestAccounts;
import de.htw.kbe.support.TmdbWireMock;
import io.quarkus.test.common.TestResourceScope;
import io.quarkus.test.common.WithTestResource;
import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

@QuarkusTest
@WithTestResource(value = TmdbWireMock.class, scope = TestResourceScope.GLOBAL)
class ProviderResourceTest {

    private static final String PROVIDERS = "/api/providers";

    @Test
    void list_withoutToken_isPublic() {
        given().queryParam("country", "DE").when().get(PROVIDERS).then().statusCode(200).body("$", hasSize(2));
    }

    @Test
    void list_withCountry_returnsProvidersWithLogo() {
        given().header("Authorization", "Bearer " + TestAccounts.accessToken()).queryParam("country", "DE")

                .when().get(PROVIDERS)

                .then().statusCode(200)
                .body("$", hasSize(2))
                .body("[0].name", equalTo("Netflix"))
                .body("[0].logoUrl", equalTo("https://image.tmdb.org/t/p/w92/n.jpg"));
    }
}
