package de.htw.kbe.gamification.resource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.htw.kbe.support.TestAccounts;
import de.htw.kbe.support.TestAvatars;
import de.htw.kbe.support.TmdbWireMock;
import io.quarkus.test.common.TestResourceScope;
import io.quarkus.test.common.WithTestResource;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import io.restassured.response.ValidatableResponse;
import io.restassured.specification.RequestSpecification;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@QuarkusTest
@WithTestResource(value = TmdbWireMock.class, scope = TestResourceScope.GLOBAL)
class AvatarsResourceTest {

    private static final String AVATARS = "/api/me/avatars";
    private static final String ONE = AVATARS + "/{id}";
    private static final String ACTIVATE = ONE + "/activate";
    private static final String AVATAR = "/api/me/avatar";
    private static final String ID = "id";
    private static final String IDS = "ids";
    private static final String ACTIVE = "active";
    private static final String MESSAGE = "message";
    private static final String MOUTH = "parts.MOUTH";
    private static final String SMILE = "mouth_smile";
    private static final String WAVY = "mouth_wavy";
    private static final String NEUTRAL = "mouth_neutral";
    private static final String NOT_FOUND = "Diesen Avatar gibt es nicht.";
    private static final String ACTIVE_NOT_DELETABLE =
            "Deinen aktiven Avatar kannst du nicht löschen. Wähle vorher einen anderen als Profilbild.";

    private String token;

    @BeforeEach
    void setUp() {
        token = TestAccounts.accessToken();
    }

    @Test
    void list_withoutAvatar_isEmpty() {
        as(token).when().get(AVATARS).then().statusCode(200).body("$", hasSize(0));
    }

    @Test
    void endpoints_withoutToken_returnUnauthorized() {
        given().when().get(AVATARS).then().statusCode(401);
        given().contentType(ContentType.JSON).body(TestAvatars.starter()).when().post(AVATARS)
                .then().statusCode(401);
        given().when().post(ACTIVATE, 1).then().statusCode(401);
        given().when().delete(ONE, 1).then().statusCode(401);
    }

    @Test
    void create_first_isActiveAndGives25XpOnce() {
        create(SMILE).body(ACTIVE, equalTo(true)).body("xpAwarded", equalTo(25));

        create(WAVY).body(ACTIVE, equalTo(true)).body("xpAwarded", equalTo(0));

        assertEquals(25, as(token).when().get("/api/me/progress").then().extract().<Integer>path("xp"));
    }

    @Test
    void create_second_becomesProfilePictureAndKeepsFirst() {
        long first = id(create(SMILE).extract().path(ID));

        long second = id(create(WAVY).extract().path(ID));

        as(token).when().get(AVATARS).then().statusCode(200)
                .body(ID, equalTo(List.of((int) first, (int) second)))
                .body(ACTIVE, equalTo(List.of(false, true)));
        as(token).when().get(AVATAR).then().statusCode(200)
                .body(ID, equalTo((int) second)).body(MOUTH, equalTo(WAVY));
    }

    @Test
    void create_returnsLocationOfTheNewAvatar() {
        String location = as(token).body(TestAvatars.starter()).when().post(AVATARS)
                .then().statusCode(201).extract().header("Location");
        long id = id(as(token).when().get(AVATAR).then().extract().path(ID));

        assertTrue(location.endsWith(AVATARS + "/" + id));
    }

    @Test
    void create_lockedPart_returnsBadRequest() {
        Map<String, Object> body = new HashMap<>(TestAvatars.starter());
        Map<String, String> parts = new HashMap<>(castParts(body));
        parts.put("HAIR_FRONT", "hair_popcorn_bun");
        body.put("parts", parts);

        as(token).body(body).when().post(AVATARS).then().statusCode(400)
                .body(MESSAGE, equalTo("Dieses Teil ist noch nicht freigeschaltet."));
        as(token).when().get(AVATARS).then().body("$", hasSize(0));
    }

    @Test
    void update_inactive_changesItAndMakesItActive() {
        long first = id(create(SMILE).extract().path(ID));
        create(WAVY);

        as(token).body(TestAvatars.starter(NEUTRAL)).when().put(ONE, first).then().statusCode(200)
                .body(ID, equalTo((int) first)).body(ACTIVE, equalTo(true)).body(MOUTH, equalTo(NEUTRAL));

        as(token).when().get(AVATARS).then().body(ACTIVE, equalTo(List.of(true, false)));
    }

    @Test
    void putActive_withSeveralAvatars_changesOnlyTheActiveOne() {
        create(SMILE);
        long second = id(create(WAVY).extract().path(ID));

        as(token).body(TestAvatars.starter(NEUTRAL)).when().put(AVATAR).then().statusCode(200)
                .body(ID, equalTo((int) second));

        as(token).when().get(AVATARS).then().body(MOUTH, equalTo(List.of(SMILE, NEUTRAL)));
    }

    @Test
    void activate_otherAvatar_switchesTheProfilePicture() {
        long first = id(create(SMILE).extract().path(ID));
        create(WAVY);

        as(token).when().post(ACTIVATE, first).then().statusCode(200).body(ACTIVE, equalTo(true));

        as(token).when().get(AVATAR).then().body(ID, equalTo((int) first));
        as(token).when().get(AVATARS).then().body(ACTIVE, equalTo(List.of(true, false)));
    }

    @Test
    void foreignAvatar_cannotBeChangedActivatedOrDeleted() {
        long foreign = id(create(SMILE).extract().path(ID));
        String other = TestAccounts.accessToken();

        as(other).body(TestAvatars.starter()).when().put(ONE, foreign).then().statusCode(404)
                .body(MESSAGE, equalTo(NOT_FOUND));
        as(other).when().post(ACTIVATE, foreign).then().statusCode(404);
        as(other).when().delete(ONE, foreign).then().statusCode(404);
        as(token).when().get(AVATARS).then().body("$", hasSize(1));
    }

    @Test
    void delete_inactive_removesIt() {
        long first = id(create(SMILE).extract().path(ID));
        create(WAVY);

        as(token).when().delete(ONE, first).then().statusCode(204);

        as(token).when().get(AVATARS).then().body("$", hasSize(1)).body(MOUTH, equalTo(List.of(WAVY)));
    }

    @Test
    void delete_active_returnsConflict() {
        long active = id(create(SMILE).extract().path(ID));

        as(token).when().delete(ONE, active).then().statusCode(409).body(MESSAGE, equalTo(ACTIVE_NOT_DELETABLE));

        as(token).when().get(AVATARS).then().body("$", hasSize(1));
    }

    @Test
    void deleteMany_inactive_removesAllOfThem() {
        long first = id(create(SMILE).extract().path(ID));
        long second = id(create(NEUTRAL).extract().path(ID));
        create(WAVY);

        as(token).queryParam(IDS, first, second).when().delete(AVATARS).then().statusCode(204);

        as(token).when().get(AVATARS).then().body(MOUTH, equalTo(List.of(WAVY)));
    }

    @Test
    void deleteMany_withActive_deletesNothing() {
        long first = id(create(SMILE).extract().path(ID));
        long active = id(create(WAVY).extract().path(ID));

        as(token).queryParam(IDS, first, active).when().delete(AVATARS).then().statusCode(409)
                .body(MESSAGE, equalTo(ACTIVE_NOT_DELETABLE));

        as(token).when().get(AVATARS).then().body("$", hasSize(2));
    }

    @Test
    void deleteMany_withForeignOrUnknown_deletesNothing() {
        long first = id(create(SMILE).extract().path(ID));
        create(WAVY);
        long foreign = id(as(TestAccounts.accessToken()).body(TestAvatars.starter()).when().post(AVATARS)
                .then().statusCode(201).extract().path(ID));

        as(token).queryParam(IDS, first, foreign).when().delete(AVATARS).then().statusCode(404);
        as(token).queryParam(IDS, first, Long.MAX_VALUE).when().delete(AVATARS).then().statusCode(404);

        as(token).when().get(AVATARS).then().body("$", hasSize(2));
    }

    @Test
    void deleteMany_withoutIds_returnsBadRequest() {
        as(token).when().delete(AVATARS).then().statusCode(400)
                .body(MESSAGE, equalTo("Bitte wähle mindestens einen Avatar aus."));
    }

    private ValidatableResponse create(String mouth) {
        return as(token).body(TestAvatars.starter(mouth)).when().post(AVATARS).then().statusCode(201);
    }

    @SuppressWarnings("unchecked")
    private static Map<String, String> castParts(Map<String, Object> body) {
        return (Map<String, String>) body.get("parts");
    }

    private static long id(Object value) {
        return ((Number) value).longValue();
    }

    private static RequestSpecification as(String token) {
        return given().auth().oauth2(token).contentType(ContentType.JSON);
    }
}
