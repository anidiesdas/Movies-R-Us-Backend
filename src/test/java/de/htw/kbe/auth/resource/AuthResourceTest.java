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
import io.restassured.response.ValidatableResponse;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.junit.jupiter.api.Test;

@QuarkusTest
@WithTestResource(value = TmdbWireMock.class, scope = TestResourceScope.GLOBAL)
class AuthResourceTest {

    private static final String USERNAME = "username";
    private static final String USER = "user.";
    private static final String FIRST_NAME = "firstName";
    private static final String LAST_NAME = "lastName";
    private static final String BIRTH_DATE = "birthDate";
    private static final String REGISTER = "/api/auth/register";
    private static final String AVAILABLE = "/api/users/username-available";
    private static final String AVAILABLE_FIELD = "available";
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
                .body(TestAccounts.registration(email.toUpperCase(Locale.ROOT), TestAccounts.uniqueUsername()))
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
                .body(TestAccounts.registration(email, TestAccounts.uniqueUsername()))
                .when().post(REGISTER)
                .then().statusCode(409);
    }

    @Test
    void register_withTakenUsername_returnsConflict() {
        String username = TestAccounts.uniqueUsername();
        register(TestAccounts.uniqueEmail(), username).statusCode(201);

        register(TestAccounts.uniqueEmail(), username.toUpperCase(Locale.ROOT))
                .statusCode(409)
                .body(MESSAGE, equalTo("Dieser Nutzername ist schon vergeben."));
    }

    @Test
    void register_withUpperCase_storesLowerCase() {
        String username = TestAccounts.uniqueUsername();

        register(TestAccounts.uniqueEmail(), username.toUpperCase(Locale.ROOT))
                .statusCode(201)
                .body(USER + USERNAME, equalTo(username));
    }

    @Test
    void register_withForbiddenCharacters_returnsFieldError() {
        for (String invalid : List.of("änni", "ani!", "@ani", "ani kino", "a#b€", "josé", ".ani", "ani.",
                "ani..kino", "an", "a".repeat(31))) {
            register(TestAccounts.uniqueEmail(), invalid)
                    .statusCode(400)
                    .body(FIELDS, hasItem(USERNAME));
        }
    }

    @Test
    void register_withLettersDigitsDotsAndUnderscores_isAllowed() {
        register(TestAccounts.uniqueEmail(), "film_fan.2026_" + System.nanoTime() % 100_000).statusCode(201);
    }

    @Test
    void usernameAvailable_freeTakenAndInvalid_answersWithoutLogin() {
        String username = TestAccounts.uniqueUsername();
        given().queryParam(USERNAME, username.toUpperCase(Locale.ROOT)).when().get(AVAILABLE)
                .then().statusCode(200)
                .body(USERNAME, equalTo(username))
                .body(AVAILABLE_FIELD, equalTo(true));

        register(TestAccounts.uniqueEmail(), username).statusCode(201);

        given().queryParam(USERNAME, username).when().get(AVAILABLE)
                .then().statusCode(200).body(AVAILABLE_FIELD, equalTo(false));
        given().queryParam(USERNAME, "jürgen").when().get(AVAILABLE)
                .then().statusCode(200).body(AVAILABLE_FIELD, equalTo(false));
    }

    @Test
    void register_withShortPasswordAndInvalidEmail_returnsFieldErrors() {
        given().contentType(ContentType.JSON)
                .body(Map.of(EMAIL, "keine-mail", PASSWORD, "kurz", USERNAME, "A"))
                .when().post(REGISTER)
                .then().statusCode(400)
                .body(FIELDS, hasItem(PASSWORD))
                .body(FIELDS, hasItem(EMAIL))
                .body(FIELDS, hasItem(USERNAME));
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

    @Test
    void register_storesTrimmedNamesAndBirthDate() {
        Map<String, Object> body = TestAccounts.registration(TestAccounts.uniqueEmail(),
                TestAccounts.uniqueUsername());
        body.put(FIRST_NAME, "  Zoë Ann ");
        body.put(LAST_NAME, " O'Neill-Müller ");

        given().contentType(ContentType.JSON).body(body).when().post(REGISTER)
                .then().statusCode(201)
                .body(USER + FIRST_NAME, equalTo("Zoë Ann"))
                .body(USER + LAST_NAME, equalTo("O'Neill-Müller"))
                .body(USER + BIRTH_DATE, equalTo(TestAccounts.BIRTH_DATE));
    }

    @Test
    void register_withoutNamesAndBirthDate_returnsFieldErrors() {
        Map<String, Object> body = TestAccounts.registration(TestAccounts.uniqueEmail(),
                TestAccounts.uniqueUsername());
        body.remove(FIRST_NAME);
        body.put(LAST_NAME, "   ");
        body.remove(BIRTH_DATE);

        given().contentType(ContentType.JSON).body(body).when().post(REGISTER)
                .then().statusCode(400)
                .body(FIELDS, hasItem(FIRST_NAME))
                .body(FIELDS, hasItem(LAST_NAME))
                .body(FIELDS, hasItem(BIRTH_DATE));
    }

    @Test
    void register_withEmptyBirthDate_returnsFieldError() {
        // Das Formular schickt ein leeres Feld als leeren Text
        Map<String, Object> body = TestAccounts.registration(TestAccounts.uniqueEmail(),
                TestAccounts.uniqueUsername());
        body.put(BIRTH_DATE, "");

        given().contentType(ContentType.JSON).body(body).when().post(REGISTER)
                .then().statusCode(400).body(FIELDS, hasItem(BIRTH_DATE));
    }

    @Test
    void register_withDigitsOrTooLongName_returnsFieldError() {
        for (String invalid : List.of("Ani2", "-Ani", "<script>", "a".repeat(51))) {
            Map<String, Object> body = TestAccounts.registration(TestAccounts.uniqueEmail(),
                    TestAccounts.uniqueUsername());
            body.put(FIRST_NAME, invalid);
            given().contentType(ContentType.JSON).body(body).when().post(REGISTER)
                    .then().statusCode(400).body(FIELDS, hasItem(FIRST_NAME));
        }
    }

    @Test
    void register_withBirthDateInFutureOrTooYoung_returnsFieldError() {
        LocalDate today = LocalDate.now(ZoneId.of("Europe/Berlin"));
        Map<String, String> cases = Map.of(
                today.plusDays(1).toString(), "Das Geburtsdatum darf nicht in der Zukunft liegen.",
                today.minusYears(16).plusDays(1).toString(), "Du musst mindestens 16 Jahre alt sein.",
                "1899-12-31", "Bitte gib ein gültiges Geburtsdatum an.");
        cases.forEach((date, message) -> {
            Map<String, Object> body = TestAccounts.registration(TestAccounts.uniqueEmail(),
                    TestAccounts.uniqueUsername());
            body.put(BIRTH_DATE, date);
            given().contentType(ContentType.JSON).body(body).when().post(REGISTER)
                    .then().statusCode(400)
                    .body(FIELDS, hasItem(BIRTH_DATE))
                    .body("fields.message", hasItem(message));
        });
    }

    @Test
    void register_withImpossibleBirthDate_returnsBadRequest() {
        Map<String, Object> body = TestAccounts.registration(TestAccounts.uniqueEmail(),
                TestAccounts.uniqueUsername());
        body.put(BIRTH_DATE, "2002-02-30");

        given().contentType(ContentType.JSON).body(body).when().post(REGISTER).then().statusCode(400);
    }

    private static ValidatableResponse register(String email, String username) {
        return given().contentType(ContentType.JSON)
                .body(TestAccounts.registration(email, username))
                .when().post(REGISTER)
                .then();
    }
}
