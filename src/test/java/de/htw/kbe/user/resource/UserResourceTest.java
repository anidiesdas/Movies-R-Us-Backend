package de.htw.kbe.user.resource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;
import static org.junit.jupiter.api.Assertions.assertEquals;

import de.htw.kbe.support.TestAccounts;
import de.htw.kbe.support.TmdbWireMock;
import io.quarkus.test.common.TestResourceScope;
import io.quarkus.test.common.WithTestResource;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import io.restassured.response.ExtractableResponse;
import io.restassured.response.Response;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@QuarkusTest
@WithTestResource(value = TmdbWireMock.class, scope = TestResourceScope.GLOBAL)
class UserResourceTest {

    private static final String COUNTRY = "country";
    private static final String USERNAME = "username";
    private static final String GERMANY = "DE";
    private static final String SERVICES = "streamingServices";
    private static final String ME = "/api/me";
    private static final String PASSWORD_PATH = "/api/me/password";
    private static final String AUTHORIZATION = "Authorization";
    private static final String BEARER = "Bearer ";
    private static final String PASSWORD = "password";
    private static final String CURRENT = "currentPassword";
    private static final String NEW = "newPassword";
    private static final String NEW_PASSWORD = "ein-neues-passwort";
    private static final String EMAIL = "email";
    private static final String REFRESH_TOKEN = "refreshToken";
    private static final String USER_ID = "user.id";
    private static final String FIRST_NAME = "firstName";
    private static final String BIRTH_DATE = "birthDate";

    @Inject
    EntityManager entityManager;

    private String email;
    private ExtractableResponse<Response> account;
    private String token;

    @BeforeEach
    void setUp() {
        email = TestAccounts.uniqueEmail();
        account = TestAccounts.register(email);
        token = account.path("accessToken");
    }

    @Test
    void get_withoutToken_returnsUnauthorized() {
        given().when().get(ME).then().statusCode(401).body("message", equalTo("Bitte melde dich an."));
    }

    @Test
    void get_withInvalidToken_returnsUnauthorized() {
        given().header(AUTHORIZATION, BEARER + "kaputt").when().get(ME).then().statusCode(401);
    }

    @Test
    void get_withToken_returnsOwnProfile() {
        given().header(AUTHORIZATION, BEARER + token)
                .when().get(ME)
                .then().statusCode(200).body(EMAIL, equalTo(email)).body(COUNTRY, equalTo("DE"));
    }

    @Test
    void update_withServices_storesSortedUniqueServices() {
        given().header(AUTHORIZATION, BEARER + token).contentType(ContentType.JSON)
                .body(TestAccounts.profile("Neuer.Name_1", "AT", List.of(337, 8, 8)))

                .when().put(ME)

                .then().statusCode(200)
                .body(USERNAME, equalTo("neuer.name_1"))
                .body(COUNTRY, equalTo("AT"))
                .body(SERVICES, contains(8, 337));
    }

    @Test
    void update_changesNamesAndBirthDate() {
        String own = given().header(AUTHORIZATION, BEARER + token).when().get(ME).then().extract().path(USERNAME);
        Map<String, Object> body = TestAccounts.profile(own, GERMANY, List.of());
        body.put(FIRST_NAME, " Nora ");
        body.put("lastName", "Films");
        body.put(BIRTH_DATE, "1999-01-31");

        given().header(AUTHORIZATION, BEARER + token).contentType(ContentType.JSON).body(body)
                .when().put(ME)
                .then().statusCode(200)
                .body(FIRST_NAME, equalTo("Nora"))
                .body("lastName", equalTo("Films"))
                .body(BIRTH_DATE, equalTo("1999-01-31"));
        given().header(AUTHORIZATION, BEARER + token).when().get(ME)
                .then().statusCode(200).body(FIRST_NAME, equalTo("Nora"));
    }

    @Test
    void update_withoutBirthDate_returnsFieldError() {
        String own = given().header(AUTHORIZATION, BEARER + token).when().get(ME).then().extract().path(USERNAME);
        Map<String, Object> body = TestAccounts.profile(own, GERMANY, List.of());
        body.remove(BIRTH_DATE);

        given().header(AUTHORIZATION, BEARER + token).contentType(ContentType.JSON).body(body)
                .when().put(ME)
                .then().statusCode(400).body("fields.field", hasItem(BIRTH_DATE));
    }

    @Test
    void update_withUsernameOfSomeoneElse_returnsConflict() {
        String taken = TestAccounts.register().path("user.username");

        given().header(AUTHORIZATION, BEARER + token).contentType(ContentType.JSON)
                .body(TestAccounts.profile(taken, GERMANY, List.of()))
                .when().put(ME)
                .then().statusCode(409);
    }

    @Test
    void update_keepingOwnUsername_isAllowed() {
        String own = given().header(AUTHORIZATION, BEARER + token).when().get(ME).then().extract().path(USERNAME);

        given().header(AUTHORIZATION, BEARER + token).contentType(ContentType.JSON)
                .body(TestAccounts.profile(own, GERMANY, List.of()))
                .when().put(ME)
                .then().statusCode(200).body(USERNAME, equalTo(own));
    }

    @Test
    void update_withTooShortName_returnsBadRequest() {
        given().header(AUTHORIZATION, BEARER + token).contentType(ContentType.JSON)
                .body(TestAccounts.profile("A", GERMANY, List.of()))
                .when().put(ME)
                .then().statusCode(400);
    }

    @Test
    void changePassword_withCorrectPassword_allowsLoginWithNewPassword() {
        given().header(AUTHORIZATION, BEARER + token).contentType(ContentType.JSON)
                .body(Map.of(CURRENT, TestAccounts.PASSWORD, NEW, NEW_PASSWORD))
                .when().put(PASSWORD_PATH)
                .then().statusCode(204);

        given().contentType(ContentType.JSON).body(Map.of(EMAIL, email, PASSWORD, NEW_PASSWORD))
                .when().post("/api/auth/login")
                .then().statusCode(200);
        given().contentType(ContentType.JSON).body(Map.of(REFRESH_TOKEN, account.path(REFRESH_TOKEN)))
                .when().post("/api/auth/refresh")
                .then().statusCode(401);
    }

    @Test
    void changePassword_withWrongCurrentPassword_returnsBadRequest() {
        given().header(AUTHORIZATION, BEARER + token).contentType(ContentType.JSON)
                .body(Map.of(CURRENT, "nicht-mein-passwort", NEW, NEW_PASSWORD))
                .when().put(PASSWORD_PATH)
                .then().statusCode(400);
    }

    @Test
    void delete_withPassword_removesAllPersonalData() {
        long userId = ((Number) account.path(USER_ID)).longValue();
        given().header(AUTHORIZATION, BEARER + token).contentType(ContentType.JSON)
                .body(Map.of("name", "Filmclub"))
                .when().post("/api/groups").then().statusCode(201);
        given().header(AUTHORIZATION, BEARER + token).contentType(ContentType.JSON)
                .body(Map.of("name", "Kinoabend", "parts", Map.of("OUTFIT", "outfit_dress_red"),
                        "hairColor", "CHESTNUT"))
                .when().post("/api/me/avatar/looks").then().statusCode(201);
        assertEquals(1L, count("select count(*) from avatar_looks where user_id = :id", userId));

        given().header(AUTHORIZATION, BEARER + token).contentType(ContentType.JSON)
                .body(Map.of(PASSWORD, TestAccounts.PASSWORD))
                .when().delete(ME)
                .then().statusCode(204);

        assertEquals(0L, count("select count(*) from users where id = :id", userId));
        assertEquals(0L, count("select count(*) from refresh_tokens where user_id = :id", userId));
        assertEquals(0L, count("select count(*) from group_members where user_id = :id", userId));
        assertEquals(0L, count("select count(*) from avatar_looks where user_id = :id", userId));
        given().contentType(ContentType.JSON).body(Map.of(REFRESH_TOKEN, account.path(REFRESH_TOKEN)))
                .when().post("/api/auth/refresh")
                .then().statusCode(401);
        given().header(AUTHORIZATION, BEARER + token).when().get(ME).then().statusCode(404);
    }

    @Test
    void delete_withWrongPassword_keepsAccount() {
        given().header(AUTHORIZATION, BEARER + token).contentType(ContentType.JSON)
                .body(Map.of(PASSWORD, "falsch-falsch"))
                .when().delete(ME)
                .then().statusCode(400);

        given().header(AUTHORIZATION, BEARER + token).when().get(ME).then().statusCode(200);
    }

    private long count(String sql, long userId) {
        return ((Number) entityManager.createNativeQuery(sql).setParameter("id", userId).getSingleResult())
                .longValue();
    }
}
