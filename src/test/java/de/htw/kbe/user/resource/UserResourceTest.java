package de.htw.kbe.user.resource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.htw.kbe.support.TestAccounts;
import de.htw.kbe.support.TestPerson;
import de.htw.kbe.support.TmdbWireMock;
import io.quarkus.test.common.TestResourceScope;
import io.quarkus.test.common.WithTestResource;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import io.restassured.response.ExtractableResponse;
import io.restassured.response.Response;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import java.util.ArrayList;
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
    private static final String NAME = "name";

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
                .body(Map.of(USERNAME, "Neuer.Name_1", COUNTRY, "AT", SERVICES, List.of(337, 8, 8)))

                .when().put(ME)

                .then().statusCode(200)
                .body(USERNAME, equalTo("neuer.name_1"))
                .body(COUNTRY, equalTo("AT"))
                .body(SERVICES, contains(8, 337));
    }

    @Test
    void update_withUsernameOfSomeoneElse_returnsConflict() {
        String taken = TestAccounts.register().path("user.username");

        given().header(AUTHORIZATION, BEARER + token).contentType(ContentType.JSON)
                .body(Map.of(USERNAME, taken, COUNTRY, GERMANY, SERVICES, List.of()))
                .when().put(ME)
                .then().statusCode(409);
    }

    @Test
    void update_keepingOwnUsername_isAllowed() {
        String own = given().header(AUTHORIZATION, BEARER + token).when().get(ME).then().extract().path(USERNAME);

        given().header(AUTHORIZATION, BEARER + token).contentType(ContentType.JSON)
                .body(Map.of(USERNAME, own, COUNTRY, GERMANY, SERVICES, List.of()))
                .when().put(ME)
                .then().statusCode(200).body(USERNAME, equalTo(own));
    }

    @Test
    void update_withTooShortName_returnsBadRequest() {
        given().header(AUTHORIZATION, BEARER + token).contentType(ContentType.JSON)
                .body(Map.of(USERNAME, "A", COUNTRY, GERMANY, SERVICES, List.of()))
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
                .body(Map.of(NAME, "Filmclub"))
                .when().post("/api/groups").then().statusCode(201);

        given().header(AUTHORIZATION, BEARER + token).contentType(ContentType.JSON)
                .body(Map.of(PASSWORD, TestAccounts.PASSWORD))
                .when().delete(ME)
                .then().statusCode(204);

        assertEquals(0L, count("select count(*) from users where id = :id", userId));
        assertEquals(0L, count("select count(*) from refresh_tokens where user_id = :id", userId));
        assertEquals(0L, count("select count(*) from group_members where user_id = :id", userId));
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

    @Test
    void delete_withDataInEveryTable_leavesNoRowReferencingTheAccount() {
        long userId = ((Number) account.path(USER_ID)).longValue();
        String username = account.path("user." + USERNAME);
        TestPerson friend = TestPerson.create();
        TestPerson requester = TestPerson.create();
        fillEveryTable(username, friend, requester);
        for (String table : List.of("entries", "xp_events", "avatars", "avatar_looks", "badges", "taste_profiles",
                "group_members", "refresh_tokens")) {
            assertTrue(count("select count(*) from " + table + " where user_id = :id", userId) > 0, table);
        }
        assertEquals(2L, count("select count(*) from friendships where requester_id = :id or addressee_id = :id",
                userId));
        assertEquals(3L, count("select count(*) from profile_comments where author_id = :id or profile_user_id = :id",
                userId));
        assertEquals(1L, count("select count(*) from group_movies where added_by = :id", userId));

        given().header(AUTHORIZATION, BEARER + token).contentType(ContentType.JSON)
                .body(Map.of(PASSWORD, TestAccounts.PASSWORD))
                .when().delete(ME)
                .then().statusCode(204);

        List<String> left = new ArrayList<>();
        for (Object[] reference : foreignKeysToUsers()) {
            long rows = count("select count(*) from " + reference[0] + " where " + reference[1] + " = :id", userId);
            if (rows > 0) {
                left.add(reference[0] + "." + reference[1] + ": " + rows);
            }
        }
        assertEquals(List.of(), left, "Zeilen, die nach dem Löschen noch auf das Konto zeigen");
        assertEquals(1L, count("select count(*) from group_movies gm join group_members m on m.group_id = gm.group_id"
                + " where m.user_id = :id and gm.added_by is null", friend.id()), "Gruppenfilm bleibt ohne added_by");
        given().auth().oauth2(friend.token()).when().get("/api/me/friends").then().statusCode(200);
    }

    /** Legt für das Konto Daten in jeder Tabelle an, die auf {@code users} zeigt. */
    private void fillEveryTable(String username, TestPerson friend, TestPerson requester) {
        long groupId = ((Number) given().auth().oauth2(token).contentType(ContentType.JSON)
                .body(Map.of(NAME, "Filmclub")).when().post("/api/groups")
                .then().statusCode(201).extract().path("id")).longValue();
        String inviteCode = given().auth().oauth2(token).when().get("/api/groups/" + groupId)
                .then().statusCode(200).extract().path("inviteCode");
        given().auth().oauth2(friend.token()).contentType(ContentType.JSON).body(Map.of("inviteCode", inviteCode))
                .when().post("/api/groups/join").then().statusCode(200);
        given().auth().oauth2(token).contentType(ContentType.JSON).body(Map.of("tmdbId", TmdbWireMock.MOVIE_ID))
                .when().post("/api/groups/" + groupId + "/movies").then().statusCode(201);
        given().auth().oauth2(token).contentType(ContentType.JSON)
                .body(Map.of("tmdbId", TmdbWireMock.MOVIE_ID, "status", "WATCHED", "rating", 4.5))
                .when().post("/api/me/entries").then().statusCode(201);
        given().auth().oauth2(token).when().get("/api/me/badges").then().statusCode(200);
        given().auth().oauth2(token).when().get("/api/me/taste-profile").then().statusCode(200);
        given().auth().oauth2(token).contentType(ContentType.JSON).body(Map.of("parts", Map.of(
                        "BACKGROUND", "background_cinema", "BODY", "body_base", "FACE", "eyes_wide",
                        "MOUTH", "mouth_smile", "OUTFIT", "outfit_sweater_blue_jeans", "HAIR_FRONT", "hair_shaggy"),
                        "skinTone", "SKIN_4", "hairColor", "TEAL", "eyeColor", "LIGHT_BLUE"))
                .when().put("/api/me/avatar").then().statusCode(200);
        given().auth().oauth2(token).contentType(ContentType.JSON).body(Map.of(NAME, "Kinoabend",
                        "parts", Map.of("HAIR_FRONT", "hair_medium", "OUTFIT", "outfit_dress_red"),
                        "hairColor", "CHESTNUT"))
                .when().post("/api/me/avatar/looks").then().statusCode(201);
        befriend(token, friend.username());
        befriend(friend.token(), username);
        befriend(requester.token(), username);
        comment(token, username);
        comment(token, friend.username());
        comment(friend.token(), username);
    }

    private static void befriend(String from, String to) {
        given().auth().oauth2(from).contentType(ContentType.JSON).body(Map.of(USERNAME, to))
                .when().post("/api/me/friends").then().statusCode(200);
    }

    private static void comment(String author, String profile) {
        given().auth().oauth2(author).contentType(ContentType.JSON).body(Map.of("body", "Toller Geschmack!"))
                .when().post("/api/users/" + profile + "/comments").then().statusCode(201);
    }

    @SuppressWarnings("unchecked")
    private List<Object[]> foreignKeysToUsers() {
        return entityManager.createNativeQuery("""
                select c.conrelid::regclass::text, a.attname::text from pg_constraint c
                join pg_attribute a on a.attrelid = c.conrelid and a.attnum = c.conkey[1]
                where c.contype = 'f' and c.confrelid = 'users'::regclass""").getResultList();
    }

    private long count(String sql, long userId) {
        return ((Number) entityManager.createNativeQuery(sql).setParameter("id", userId).getSingleResult())
                .longValue();
    }
}
