package de.htw.kbe.auth.resource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.startsWith;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atMost;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verify;

import de.htw.kbe.support.TestAccounts;
import de.htw.kbe.support.TmdbWireMock;
import de.htw.kbe.user.service.PasswordHasher;
import io.quarkus.test.common.TestResourceScope;
import io.quarkus.test.common.WithTestResource;
import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.junit.mockito.InjectSpy;
import io.restassured.http.ContentType;
import io.restassured.response.ValidatableResponse;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.logging.Handler;
import java.util.logging.LogRecord;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;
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
    private static final int PARALLEL_LOGINS = 20;
    private static final int PARALLEL_REFRESHES = 10;
    private static final long PARALLEL_TIMEOUT_SECONDS = 60;
    private static final int MAX_FAILED_LOGINS = 5;
    private static final String WRONG_PASSWORD = "falsches-passwort";
    private static final int PARALLEL_GUESSES = 10;
    private static final long PRODUCTION_BCRYPT_MILLIS = 300;

    @Inject
    EntityManager entityManager;

    @InjectSpy
    PasswordHasher hasher;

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
            login(email, WRONG_PASSWORD).then().statusCode(401).body(MESSAGE, equalTo(LOGIN_FAILED));
        }

        login(email, TestAccounts.PASSWORD)

                .then().statusCode(401).body(MESSAGE, equalTo(LOGIN_FAILED));
    }

    @Test
    void login_afterFourFailures_acceptsCorrectPasswordAndStartsCountingAgain() {
        String email = TestAccounts.uniqueEmail();
        TestAccounts.register(email);
        for (int i = 0; i < MAX_FAILED_LOGINS - 1; i++) {
            login(email, WRONG_PASSWORD).then().statusCode(401);
        }

        login(email, TestAccounts.PASSWORD).then().statusCode(200);

        // Der Erfolg hat den Zähler zurückgesetzt: wieder vier Fehlversuche ohne Sperre
        for (int i = 0; i < MAX_FAILED_LOGINS - 1; i++) {
            login(email, WRONG_PASSWORD).then().statusCode(401);
        }
        login(email, TestAccounts.PASSWORD).then().statusCode(200);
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

    @Test
    void login_parallelFailures_stillLocksAfterFive() throws Exception {
        String email = TestAccounts.uniqueEmail();
        TestAccounts.register(email);

        List<Integer> statuses = inParallel(PARALLEL_LOGINS,
                () -> login(email, WRONG_PASSWORD).then().body(MESSAGE, equalTo(LOGIN_FAILED))
                        .extract().statusCode());

        assertEquals(PARALLEL_LOGINS, Collections.frequency(statuses, 401));
        login(email, TestAccounts.PASSWORD)
                .then().statusCode(401).body(MESSAGE, equalTo(LOGIN_FAILED));
    }

    @Test
    void login_parallelGuesses_checksAtMostFivePasswordsPerLock() throws Exception {
        String email = TestAccounts.uniqueEmail();
        TestAccounts.register(email);
        String storedHash = (String) entityManager
                .createNativeQuery("select password_hash from users where email = :email")
                .setParameter(EMAIL, email).getSingleResult();
        String guess = "geraten-" + System.nanoTime();
        doAnswer(invocation -> {
            // So lange wie BCrypt mit Kosten 12 auf dem Server: alle Versuche laufen wirklich gleichzeitig
            Thread.sleep(PRODUCTION_BCRYPT_MILLIS);
            return invocation.callRealMethod();
        }).when(hasher).matches(eq(guess), eq(storedHash));

        inParallel(PARALLEL_GUESSES, () -> login(email, guess).statusCode());

        // Nach 5 Fehlversuchen ist das Konto gesperrt; weitere Versuche dürfen das Passwort nicht mehr prüfen
        verify(hasher, atMost(MAX_FAILED_LOGINS)).matches(eq(guess), eq(storedHash));
    }

    @Test
    void register_sameEmailAtOnce_logsNoEmailAddress() throws Exception {
        String email = TestAccounts.uniqueEmail();
        List<String> logged = Collections.synchronizedList(new ArrayList<>());
        SimpleFormatter formatter = new SimpleFormatter();
        Handler capture = new Handler() {
            @Override
            public void publish(LogRecord logRecord) {
                logged.add(formatter.format(logRecord));
            }

            @Override
            public void flush() {
                // Die Zeilen liegen schon in der Liste
            }

            @Override
            public void close() {
                // Nichts freizugeben
            }
        };
        Logger root = Logger.getLogger("");
        root.addHandler(capture);

        List<Integer> statuses;
        try {
            statuses = inParallel(PARALLEL_GUESSES, () -> given().contentType(ContentType.JSON)
                    .body(Map.of(EMAIL, email, PASSWORD, TestAccounts.PASSWORD,
                            USERNAME, TestAccounts.uniqueUsername()))
                    .when().post(REGISTER).statusCode());
        } finally {
            root.removeHandler(capture);
        }

        assertEquals(1, Collections.frequency(statuses, 201), statuses::toString);
        List<String> leaks = logged.stream().filter(line -> line.contains(email)).toList();
        assertTrue(leaks.isEmpty(), () -> "E-Mail-Adresse im Log: " + leaks);
    }

    @Test
    void refresh_parallelWithSameToken_onlyOneSucceeds() throws Exception {
        String refreshToken = TestAccounts.register().path(REFRESH_TOKEN);

        List<Integer> statuses = inParallel(PARALLEL_REFRESHES, () -> refresh(refreshToken).statusCode());

        assertEquals(1, Collections.frequency(statuses, 200), () -> "Antworten: " + statuses);
        assertEquals(PARALLEL_REFRESHES - 1, Collections.frequency(statuses, 401), () -> "Antworten: " + statuses);
    }

    @Test
    void refresh_parallelWithSameToken_keepsWinningSessionWithinGrace() throws Exception {
        String refreshToken = TestAccounts.register().path(REFRESH_TOKEN);

        List<io.restassured.response.Response> responses = inParallel(PARALLEL_REFRESHES,
                () -> refresh(refreshToken));

        String winner = responses.stream().filter(response -> response.statusCode() == 200)
                .map(response -> response.<String>path(REFRESH_TOKEN))
                .findFirst().orElseThrow();
        refresh(winner).then().statusCode(200);
    }

    @Test
    void logout_allWithRotatedToken_keepsOtherSessions() {
        String oldToken = TestAccounts.register().path(REFRESH_TOKEN);
        String current = refresh(oldToken).then().statusCode(200).extract().path(REFRESH_TOKEN);

        logout(oldToken, true).then().statusCode(204);

        refresh(current).then().statusCode(200);
    }

    @Test
    void logout_allWithRevokedToken_keepsOtherSessions() {
        String email = TestAccounts.uniqueEmail();
        String loggedOut = TestAccounts.register(email).path(REFRESH_TOKEN);
        String other = login(email, TestAccounts.PASSWORD).then().extract().path(REFRESH_TOKEN);
        logout(loggedOut, false).then().statusCode(204);

        logout(loggedOut, true).then().statusCode(204);

        refresh(other).then().statusCode(200);
    }

    private static io.restassured.response.Response logout(String refreshToken, boolean allDevices) {
        return given().contentType(ContentType.JSON).body(Map.of(REFRESH_TOKEN, refreshToken))
                .queryParam("all", allDevices)
                .when().post(LOGOUT);
    }

    /**
     * Startet dieselbe Anfrage mehrmals gleichzeitig: Alle Threads warten an einem Startsignal.
     */
    private static <T> List<T> inParallel(int count, Callable<T> request) throws Exception {
        try (ExecutorService executor = Executors.newFixedThreadPool(count)) {
            CountDownLatch start = new CountDownLatch(1);
            List<Future<T>> futures = new ArrayList<>();
            for (int i = 0; i < count; i++) {
                futures.add(executor.submit(() -> {
                    start.await();
                    return request.call();
                }));
            }
            start.countDown();
            List<T> results = new ArrayList<>();
            for (Future<T> future : futures) {
                results.add(future.get(PARALLEL_TIMEOUT_SECONDS, TimeUnit.SECONDS));
            }
            return results;
        }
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
