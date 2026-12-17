package de.htw.kbe.auth.resource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.startsWith;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.htw.kbe.support.TestAccounts;
import de.htw.kbe.support.TmdbWireMock;
import io.quarkus.test.common.TestResourceScope;
import io.quarkus.test.common.WithTestResource;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import java.util.Locale;
import java.util.Map;
import org.junit.jupiter.api.Test;

@QuarkusTest
@WithTestResource(value = TmdbWireMock.class, scope = TestResourceScope.GLOBAL)
class AuthResourceTest {

    private static final String DISPLAY_NAME = "displayName";
    private static final String REGISTER = "/api/auth/register";
    private static final String LOGIN = "/api/auth/login";
    private static final String REFRESH = "/api/auth/refresh";
    private static final String LOGOUT = "/api/auth/logout";
    private static final String EMAIL = "email";
    private static final String PASSWORD = "password";
    private static final String MESSAGE = "message";
    private static final String REFRESH_TOKEN = "refreshToken";
    private static final String FIELDS = "fields.field";
    private static final String LOGIN_FAILED = "E-Mail oder Passwort falsch.";

    @Inject
    EntityManager entityManager;

    @Test
    void register_withValidData_returnsTokensAndStoresBcryptHash() {
        String email = TestAccounts.uniqueEmail();

        String accessToken = given().contentType(ContentType.JSON)
                .body(Map.of(EMAIL, email.toUpperCase(Locale.ROOT),
                        PASSWORD, TestAccounts.PASSWORD, DISPLAY_NAME, "Ani"))
                .when().post(REGISTER)
                .then().statusCode(201)
                .header("Location", startsWith("http"))
                .body("user.email", equalTo(email))
                .body("accessToken", notNullValue())
                .body(REFRESH_TOKEN, notNullValue())
                .extract().path("accessToken");

        String hash = (String) entityManager
                .createNativeQuery("select password_hash from users where email = :email")
                .setParameter(EMAIL, email).getSingleResult();
        assertTrue(hash.startsWith("$2a$12$") || hash.startsWith("$2b$12$"), "BCrypt mit Kosten 12");
        assertNotEquals(TestAccounts.PASSWORD, hash);
        given().header("Authorization", "Bearer " + accessToken)
                .when().get("/api/me").then().statusCode(200).body(EMAIL, equalTo(email));
    }

    @Test
    void register_withExistingEmail_returnsConflict() {
        String email = TestAccounts.uniqueEmail();
        TestAccounts.register(email);

        given().contentType(ContentType.JSON)
                .body(Map.of(EMAIL, email, PASSWORD, TestAccounts.PASSWORD, DISPLAY_NAME, "Zweite"))
                .when().post(REGISTER)
                .then().statusCode(409);
    }

    @Test
    void register_withShortPasswordAndInvalidEmail_returnsFieldErrors() {
        given().contentType(ContentType.JSON)
                .body(Map.of(EMAIL, "keine-mail", PASSWORD, "kurz", DISPLAY_NAME, "A"))
                .when().post(REGISTER)
                .then().statusCode(400)
                .body(FIELDS, hasItem(PASSWORD))
                .body(FIELDS, hasItem(EMAIL))
                .body(FIELDS, hasItem(DISPLAY_NAME));
    }

    @Test
    void login_withCorrectPassword_returnsTokens() {
        String email = TestAccounts.uniqueEmail();
        TestAccounts.register(email);

        login(email, TestAccounts.PASSWORD)
                .then().statusCode(200).body("user.email", equalTo(email));
    }

    @Test
    void login_withUnknownEmail_returnsSameMessageAsWrongPassword() {
        login(TestAccounts.uniqueEmail(), TestAccounts.PASSWORD)
                .then().statusCode(401).body(MESSAGE, equalTo(LOGIN_FAILED));
    }

    @Test
    void login_afterFiveFailures_rejectsCorrectPasswordWithSameMessage() {
        String email = TestAccounts.uniqueEmail();
        TestAccounts.register(email);
        for (int i = 0; i < 5; i++) {
            login(email, "falsches-passwort").then().statusCode(401).body(MESSAGE, equalTo(LOGIN_FAILED));
        }

        login(email, TestAccounts.PASSWORD)

                .then().statusCode(401).body(MESSAGE, equalTo(LOGIN_FAILED));
    }

    @Test
    void refresh_withValidToken_rotatesToken() {
        String refreshToken = TestAccounts.register().path(REFRESH_TOKEN);

        String rotated = refresh(refreshToken).then().statusCode(200).extract().path(REFRESH_TOKEN);

        assertNotEquals(refreshToken, rotated);
        refresh(rotated).then().statusCode(200);
    }

    @Test
    void refresh_withUnknownToken_returnsUnauthorized() {
        refresh("gibt-es-nicht").then().statusCode(401);
    }

    @Test
    void logout_revokesRefreshToken() {
        String refreshToken = TestAccounts.register().path(REFRESH_TOKEN);

        given().contentType(ContentType.JSON).body(Map.of(REFRESH_TOKEN, refreshToken))
                .when().post(LOGOUT)
                .then().statusCode(204);

        refresh(refreshToken).then().statusCode(401);
    }

    @Test
    void logout_onAllDevices_revokesEveryToken() {
        String email = TestAccounts.uniqueEmail();
        String first = TestAccounts.register(email).path(REFRESH_TOKEN);
        String second = login(email, TestAccounts.PASSWORD).then().extract().path(REFRESH_TOKEN);

        given().contentType(ContentType.JSON).body(Map.of(REFRESH_TOKEN, second)).queryParam("all", true)
                .when().post(LOGOUT)
                .then().statusCode(204);

        refresh(first).then().statusCode(401);
    }

    private static io.restassured.response.Response login(String email, String password) {
        return given().contentType(ContentType.JSON).body(Map.of(EMAIL, email, PASSWORD, password))
                .when().post(LOGIN);
    }

    private static io.restassured.response.Response refresh(String refreshToken) {
        return given().contentType(ContentType.JSON).body(Map.of(REFRESH_TOKEN, refreshToken))
                .when().post(REFRESH);
    }
}
