package de.htw.kbe.gamification.resource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.nullValue;
import static org.hamcrest.Matchers.startsWith;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import de.htw.kbe.support.AdminAccount;
import de.htw.kbe.support.TestAccounts;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.response.ValidatableResponse;
import io.restassured.specification.RequestSpecification;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@QuarkusTest
class MilestoneAdminResourceTest {

    private static final String MILESTONES = "/api/admin/milestones";
    private static final String ONE = MILESTONES + "/{key}";
    private static final String ORDER = MILESTONES + "/order";
    private static final String FIRST = "find { it.key == 'FIRST_MOVIE' }";
    private static final String KEY = "key";
    private static final String KEYS = "keys";
    private static final String TYPE = "type";
    private static final String TARGET = "target";
    private static final String CATEGORY = "badgeCategory";
    private static final String NAME_DE = "nameDe";
    private static final String NAME_EN = "nameEn";
    private static final String DESCRIPTION_DE = "descriptionDe";
    private static final String DESCRIPTION_EN = "descriptionEn";
    private static final String ENABLED = "enabled";
    private static final String MESSAGE = "message";
    private static final String WATCHED = "MOVIES_WATCHED";
    private static final String FIRST_MOVIE = "FIRST_MOVIE";
    private static final String VARIETY = "VARIETY";
    private static final String IMAGE = ONE + "/image";
    private static final String IMAGE_URL = "imageUrl";
    private static final String PNG_TYPE = "image/png";
    private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n', 0, 0, 0, 13};
    private static final byte[] WEBP = {'R', 'I', 'F', 'F', 4, 0, 0, 0, 'W', 'E', 'B', 'P', 'V', 'P', '8', ' '};
    private static final AtomicInteger COUNTER = new AtomicInteger();

    private String admin;

    @BeforeEach
    void setUp() {
        admin = AdminAccount.accessToken();
    }

    @Test
    void list_seededMilestones_includeBadgesAndLevelRewards() {
        as(admin).when().get(MILESTONES)
                .then().statusCode(200)
                .body(FIRST + ".type", equalTo(WATCHED))
                .body(FIRST + ".badgeCategory", equalTo("MOVIES"))
                .body("find { it.key == 'LEVEL_5' }.type", equalTo("LEVEL_REACHED"))
                .body("find { it.key == 'LEVEL_5' }.badgeCategory", equalTo("PROGRESS"))
                .body("find { it.key == 'LEVEL_11' }.badgeCategory", nullValue())
                .body("find { it.key == 'FIRST_QUIZ_WIN' }.available", equalTo(false));
    }

    @Test
    void create_newMilestone_returnsCreatedAtTheEnd() {
        String key = uniqueKey();

        create(milestone(key, null)).statusCode(201)
                .header("Location", endsWith(MILESTONES + "/" + key))
                .body(KEY, equalTo(key))
                .body(TARGET, equalTo(3))
                .body("reachedBy", equalTo(0));

        List<String> keys = as(admin).when().get(MILESTONES).then().extract().path("key");
        assertEquals(key, keys.get(keys.size() - 1));
    }

    @Test
    void create_existingKey_returnsConflict() {
        create(milestone(FIRST_MOVIE, null)).statusCode(409);
    }

    @Test
    void create_badgeWithoutNames_isRejected() {
        Map<String, Object> body = milestone(uniqueKey(), "MOMENTS");
        body.remove(NAME_EN);

        create(body).statusCode(400)
                .body(MESSAGE, equalTo("Ein Abzeichen braucht einen deutschen und einen englischen Namen."));
    }

    @Test
    void create_invalidKeyOrTarget_isRejected() {
        create(milestone("kleingeschrieben", null)).statusCode(400);
        Map<String, Object> body = milestone(uniqueKey(), null);
        body.put(TARGET, 0);
        create(body).statusCode(400);
    }

    @Test
    void create_withoutToken_isUnauthorized() {
        given().contentType(ContentType.JSON).body(milestone(uniqueKey(), null))
                .when().post(MILESTONES).then().statusCode(401);
    }

    @Test
    void update_changesRuleTargetAndBadge() {
        String key = uniqueKey();
        create(milestone(key, null)).statusCode(201);
        Map<String, Object> body = milestone(key, VARIETY);
        body.remove(KEY);
        body.put(TYPE, "GENRES_WATCHED");
        body.put(TARGET, 15);
        body.put(ENABLED, false);

        as(admin).contentType(ContentType.JSON).body(body).when().put(ONE, key)
                .then().statusCode(200)
                .body(TYPE, equalTo("GENRES_WATCHED"))
                .body(TARGET, equalTo(15))
                .body(CATEGORY, equalTo(VARIETY))
                .body(ENABLED, equalTo(false));
    }

    @Test
    void create_specialRule_isRejected() {
        Map<String, Object> body = milestone(uniqueKey(), null);
        body.put(TYPE, "SPECIAL");

        create(body).statusCode(400);
    }

    @Test
    void update_ruleOfSheetMilestone_isRejected() {
        Map<String, Object> body = milestone(FIRST_MOVIE, "MOVIES");
        body.remove(KEY);
        body.put(TARGET, 2);

        as(admin).contentType(ContentType.JSON).body(body).when().put(ONE, FIRST_MOVIE)
                .then().statusCode(400)
                .body(MESSAGE, equalTo("Regel und Zielwert dieses Meilensteins kommen aus dem Google Sheet."));
    }

    @Test
    void update_sheetMilestone_changesTextsAndCategory() {
        Map<String, Object> original = as(admin).when().get(MILESTONES).then()
                .extract().path("find { it.key == 'MOVIES_1001' }");
        Map<String, Object> body = new HashMap<>(original);
        body.keySet().retainAll(List.of(TYPE, TARGET, CATEGORY, NAME_DE, NAME_EN, DESCRIPTION_DE, DESCRIPTION_EN,
                ENABLED));
        Map<String, Object> changed = new HashMap<>(body);
        changed.put(CATEGORY, VARIETY);
        changed.put(NAME_DE, "Neuer Titel");
        changed.put(DESCRIPTION_DE, " Neue Voraussetzung ");
        String key = (String) original.get(KEY);

        try {
            update(key, changed).statusCode(200)
                    .body(CATEGORY, equalTo(VARIETY))
                    .body(NAME_DE, equalTo("Neuer Titel"))
                    .body(DESCRIPTION_DE, equalTo("Neue Voraussetzung"))
                    .body("fromSheet", equalTo(true));
            changed.put(DESCRIPTION_EN, "");
            update(key, changed).statusCode(400).body(MESSAGE,
                    equalTo("Dieser Meilenstein braucht eine Voraussetzung auf Deutsch und Englisch."));
            changed.remove(CATEGORY);
            update(key, changed).statusCode(400)
                    .body(MESSAGE, equalTo("Meilensteine aus dem Google Sheet brauchen eine Kategorie."));
            changed.put(DESCRIPTION_EN, "x".repeat(201));
            update(key, changed).statusCode(400)
                    .body("fields[0].message", equalTo("Eine Voraussetzung darf höchstens 200 Zeichen lang sein."));
        } finally {
            update(key, body).statusCode(200);
        }
    }

    @Test
    void create_unknownCategory_isRejected() {
        create(milestone(uniqueKey(), "GIBT_ES_NICHT")).statusCode(400)
                .body(MESSAGE, equalTo("Diese Kategorie gibt es nicht."));
    }

    @Test
    void update_unknownMilestone_returnsNotFound() {
        Map<String, Object> body = milestone("UNBEKANNT", null);
        body.remove(KEY);

        as(admin).contentType(ContentType.JSON).body(body).when().put(ONE, "UNBEKANNT").then().statusCode(404);
    }

    @Test
    void delete_unusedMilestone_removesIt() {
        String key = uniqueKey();
        create(milestone(key, null)).statusCode(201);

        as(admin).when().delete(ONE, key).then().statusCode(204);

        as(admin).when().get(MILESTONES).then().body("find { it.key == '" + key + "' }", nullValue());
    }

    @Test
    void delete_withUserToken_isForbidden() {
        given().auth().oauth2(TestAccounts.accessToken()).when().delete(ONE, FIRST_MOVIE).then().statusCode(403);
    }

    @Test
    void reorder_allKeys_changesOrder() {
        List<String> original = as(admin).when().get(MILESTONES).then().extract().path(KEY);
        List<String> reversed = new ArrayList<>(original);
        Collections.reverse(reversed);

        try {
            List<String> result = reorder(reversed).statusCode(200).extract().path(KEY);
            assertEquals(reversed, result);
        } finally {
            reorder(original).statusCode(200);
        }
    }

    @Test
    void reorder_missingKey_isRejected() {
        reorder(List.of(FIRST_MOVIE)).statusCode(400)
                .body(MESSAGE, equalTo("Bitte jeden Meilenstein genau einmal angeben."));
    }

    @Test
    void image_uploadServeAndDelete() {
        String key = uniqueKey();
        create(milestone(key, null)).statusCode(201).body(IMAGE_URL, nullValue());

        String url = putImage(key, PNG).statusCode(200)
                .body(IMAGE_URL, startsWith("/api/milestones/" + key + "/image?v=")).extract().path(IMAGE_URL);
        Response served = given().when().get(url);
        served.then().statusCode(200).contentType(PNG_TYPE);
        assertArrayEquals(PNG, served.asByteArray());
        given().header("If-None-Match", served.header("ETag")).when().get(url).then().statusCode(304);

        String replaced = putImage(key, WEBP).statusCode(200).extract().path(IMAGE_URL);
        assertArrayEquals(WEBP, given().when().get(replaced).asByteArray());

        as(admin).when().delete(IMAGE, key).then().statusCode(204);
        as(admin).when().get(MILESTONES).then().body("find { it.key == '" + key + "' }.imageUrl", nullValue());
        given().when().get(replaced).then().statusCode(404)
                .body(MESSAGE, equalTo("Für diesen Meilenstein wurde kein Icon hochgeladen."));
        as(admin).when().delete(IMAGE, key).then().statusCode(404);
    }

    @Test
    void image_uploadedForBadge_appearsInOwnBadges() {
        String url = putImage(FIRST_MOVIE, PNG).statusCode(200).extract().path(IMAGE_URL);
        try {
            as(TestAccounts.accessToken()).when().get("/api/me/badges")
                    .then().statusCode(200)
                    .body(FIRST + "." + IMAGE_URL, equalTo(url))
                    .body("find { it.key == 'MOVIES_10' }." + IMAGE_URL, nullValue());
        } finally {
            as(admin).when().delete(IMAGE, FIRST_MOVIE).then().statusCode(204);
        }
    }

    @Test
    void image_notAnImageOrTooLarge_isRejected() {
        putImage(FIRST_MOVIE, "kein bild".getBytes(StandardCharsets.UTF_8)).statusCode(400)
                .body(MESSAGE, equalTo("Bitte ein Bild als WebP oder PNG hochladen."));
        putImage(FIRST_MOVIE, Arrays.copyOf(PNG, 2 * 1024 * 1024 + 1)).statusCode(400)
                .body(MESSAGE, equalTo("Das Bild darf höchstens 2 MB groß sein."));
    }

    @Test
    void image_unknownMilestone_returnsNotFound() {
        putImage("GIBT_ES_NICHT", PNG).statusCode(404);
    }

    @Test
    void image_withUserToken_isForbidden() {
        as(TestAccounts.accessToken()).contentType(PNG_TYPE).body(PNG).when().put(IMAGE, FIRST_MOVIE)
                .then().statusCode(403);
    }

    private ValidatableResponse update(String key, Map<String, Object> body) {
        return as(admin).contentType(ContentType.JSON).body(body).when().put(ONE, key).then();
    }

    private ValidatableResponse putImage(String key, byte[] data) {
        return as(admin).contentType(PNG_TYPE).body(data).when().put(IMAGE, key).then();
    }

    private ValidatableResponse reorder(List<String> keys) {
        return as(admin).contentType(ContentType.JSON).body(Map.of(KEYS, keys)).when().put(ORDER).then();
    }

    private ValidatableResponse create(Map<String, Object> body) {
        return as(admin).contentType(ContentType.JSON).body(body).when().post(MILESTONES).then();
    }

    /** Ausgeschaltet, damit Abzeichen aus Tests nicht in den Listen anderer Tests auftauchen. */
    private static Map<String, Object> milestone(String key, String badgeCategory) {
        Map<String, Object> body = new HashMap<>();
        body.put(KEY, key);
        body.put(TYPE, WATCHED);
        body.put(TARGET, 3);
        body.put(CATEGORY, badgeCategory);
        body.put(NAME_DE, "Drei Filme");
        body.put(NAME_EN, "Three movies");
        body.put(ENABLED, false);
        return body;
    }

    private static String uniqueKey() {
        return "TEST_" + System.nanoTime() + "_" + COUNTER.incrementAndGet();
    }

    private static RequestSpecification as(String token) {
        return given().auth().oauth2(token);
    }
}
