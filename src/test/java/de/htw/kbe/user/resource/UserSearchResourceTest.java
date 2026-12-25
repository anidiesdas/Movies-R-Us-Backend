package de.htw.kbe.user.resource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;

import de.htw.kbe.support.TestAccounts;
import de.htw.kbe.support.TmdbWireMock;
import io.quarkus.test.common.TestResourceScope;
import io.quarkus.test.common.WithTestResource;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@QuarkusTest
@WithTestResource(value = TmdbWireMock.class, scope = TestResourceScope.GLOBAL)
class UserSearchResourceTest {

    private static final String SEARCH = "/api/users/search";
    private static final String QUERY = "q";
    private static final String USERNAMES = "username";

    private String token;
    private String prefix;

    @BeforeEach
    void setUp() {
        token = TestAccounts.accessToken();
        prefix = "s" + System.nanoTime() % 1_000_000_000L;
    }

    @Test
    void search_partOfName_findsUsersWithPrefixFirst() {
        register("x" + prefix + "_kino");
        register(prefix + "_kino_fan");
        register(prefix);

        List<String> found = search(prefix);

        assertEquals(List.of(prefix, prefix + "_kino_fan", "x" + prefix + "_kino"), found);
    }

    @Test
    void search_withAtAndUpperCase_findsUser() {
        register(prefix + ".film");

        String query = "@" + prefix.toUpperCase(Locale.ROOT) + ".FILM";

        given().auth().oauth2(token).queryParam(QUERY, query).when().get(SEARCH)
                .then().statusCode(200).body(USERNAMES, hasItem(prefix + ".film"));
    }

    @Test
    void search_underscore_isNoWildcard() {
        register(prefix + "ab");

        given().auth().oauth2(token).queryParam(QUERY, prefix + "_b").when().get(SEARCH)
                .then().statusCode(200).body(USERNAMES, not(hasItem(prefix + "ab")));
    }

    @Test
    void search_shortOrInvalidQuery_returnsEmptyList() {
        given().auth().oauth2(token).queryParam(QUERY, "a").when().get(SEARCH)
                .then().statusCode(200).body("$", empty());
        given().auth().oauth2(token).queryParam(QUERY, "%%").when().get(SEARCH)
                .then().statusCode(200).body("$", empty());
    }

    @Test
    void search_result_containsNoEmail() {
        register(prefix + "_privat");

        given().auth().oauth2(token).queryParam(QUERY, prefix).when().get(SEARCH)
                .then().statusCode(200).body("[0]", not(hasKey("email"))).body("[0]", hasKey(USERNAMES));
    }

    @Test
    void search_withoutToken_returnsUnauthorized() {
        given().queryParam(QUERY, "ani").when().get(SEARCH).then().statusCode(401);
    }

    private List<String> search(String query) {
        return given().auth().oauth2(token).queryParam(QUERY, query).when().get(SEARCH)
                .then().statusCode(200).extract().path(USERNAMES);
    }

    private static void register(String username) {
        given().contentType(ContentType.JSON)
                .body(Map.of("email", TestAccounts.uniqueEmail(), "password", TestAccounts.PASSWORD,
                        "username", username))
                .when().post("/api/auth/register")
                .then().statusCode(201);
    }
}
