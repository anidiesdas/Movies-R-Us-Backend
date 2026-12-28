package de.htw.kbe.common;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.htw.kbe.support.AdminAccount;
import de.htw.kbe.support.TestAccounts;
import de.htw.kbe.support.TmdbWireMock;
import io.quarkus.test.common.TestResourceScope;
import io.quarkus.test.common.WithTestResource;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Ungültige Pfad- und Query-Parameter ergeben {@code 400} im Fehlerformat, nie {@code 404} oder {@code 500}. */
@QuarkusTest
@WithTestResource(value = TmdbWireMock.class, scope = TestResourceScope.GLOBAL)
class RequestParameterRobustnessTest {

    private static final String ENTRIES = "/api/me/entries";
    private static final String SEARCH = "/api/movies/search";
    private static final String STATUS = "status";
    private static final String ERROR = "error";
    private static final String BAD_REQUEST = "BAD_REQUEST";
    private static final String NULL_BYTE_KEY = "a\u0000b";

    private String token;

    @BeforeEach
    void setUp() {
        token = TestAccounts.accessToken();
    }

    @ParameterizedTest
    @ValueSource(strings = {"page=abc", "page=99999999999999999999", "size=abc", "size=1.5", "status=GIBT_ES_NICHT",
        "status=watched", "status=1", "tmdbId=abc", "page=-1", "size=0", "size=101", "page=2147483647"})
    void listEntries_withInvalidQueryParameter_returnsBadRequest(String query) {
        given().auth().oauth2(token)
                .when().get(ENTRIES + "?" + query)
                .then().statusCode(400).body(STATUS, equalTo(400)).body(ERROR, equalTo(BAD_REQUEST));
    }

    @ParameterizedTest
    @ValueSource(strings = {"page=abc", "page=-1", "page=NaN", "page=1.5"})
    void searchMovies_withInvalidPage_returnsBadRequest(String query) {
        given().when().get(SEARCH + "?q=Interstellar&" + query)
                .then().statusCode(400).body(STATUS, equalTo(400)).body(ERROR, equalTo(BAD_REQUEST));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/me/entries/abc", "/api/me/entries/1.5", "/api/groups/abc", "/api/groups/NaN/movies"})
    void ownData_withNonNumericPathId_matchesNoEndpoint(String path) {
        given().auth().oauth2(token)
                .when().get(path)
                .then().statusCode(404).body(ERROR, equalTo("NOT_FOUND"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/me/entries/99999999999999999999", "/api/groups/99999999999999999999",
        "/api/groups/99999999999999999999/movies"})
    void ownData_withPathIdBeyondLong_returnsBadRequest(String path) {
        given().auth().oauth2(token)
                .when().get(path)
                .then().statusCode(400).body(ERROR, equalTo(BAD_REQUEST));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/movies/abc", "/api/movies/-1/videos", "/api/collections/NaN"})
    void catalog_withNonNumericOrNegativePathId_neverFailsWithServerError(String path) {
        int status = given().when().get(path).then().extract().statusCode();

        assertTrue(status == 400 || status == 404, path + " -> " + status);
    }

    @Test
    void listEntries_withUnknownMovieId_returnsEmptyPage() {
        given().auth().oauth2(token)
                .when().get(ENTRIES + "?tmdbId=-1")
                .then().statusCode(200).body("total", equalTo(0));
    }

    @Test
    void nullByteInPathKey_onPublicAndAdminEndpoints_returnsBadRequest() {
        String admin = AdminAccount.accessToken();

        given().when().get("/api/cosmetics/{key}/image", NULL_BYTE_KEY).then().statusCode(400);
        given().when().get("/api/milestones/{key}/image", NULL_BYTE_KEY).then().statusCode(400);
        given().auth().oauth2(admin).when().delete("/api/admin/milestones/{key}", NULL_BYTE_KEY)
                .then().statusCode(400).body(ERROR, equalTo(BAD_REQUEST));
        given().auth().oauth2(admin).when().delete("/api/admin/cosmetics/{key}/image", NULL_BYTE_KEY)
                .then().statusCode(400).body(ERROR, equalTo(BAD_REQUEST));
    }

    @Test
    void nullByteInText_isRejectedInsteadOfServerError() {
        given().contentType(ContentType.JSON).body(Map.of("email", "a\u0000b@example.org", "password", "x"))
                .when().post("/api/auth/login")
                .then().statusCode(400).body(ERROR, equalTo(BAD_REQUEST));
        given().auth().oauth2(token).contentType(ContentType.JSON).body(Map.of("name", "Kino\u0000abend"))
                .when().post("/api/groups")
                .then().statusCode(400).body(ERROR, equalTo(BAD_REQUEST));
        given().auth().oauth2(token).contentType(ContentType.JSON).body(Map.of("inviteCode", "AB\u0000CDEFG"))
                .when().post("/api/groups/join")
                .then().statusCode(400).body(ERROR, equalTo(BAD_REQUEST));
    }

    @Test
    void searchUsers_withSqlAndWildcards_findsNothingAndNeverFails() {
        given().auth().oauth2(token).queryParam("q", "' OR 1=1 --")
                .when().get("/api/users/search")
                .then().statusCode(200).body("size()", equalTo(0));
        given().auth().oauth2(token).queryParam("q", "%%")
                .when().get("/api/users/search")
                .then().statusCode(200).body("size()", equalTo(0));
    }
}
