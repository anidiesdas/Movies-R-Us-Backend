package de.htw.kbe.gamification.resource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.hamcrest.Matchers.startsWith;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import de.htw.kbe.support.AdminAccount;
import de.htw.kbe.support.TestAccounts;
import de.htw.kbe.support.TmdbWireMock;
import io.quarkus.test.common.TestResourceScope;
import io.quarkus.test.common.WithTestResource;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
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
@WithTestResource(value = TmdbWireMock.class, scope = TestResourceScope.GLOBAL)
class CosmeticAdminResourceTest {

    private static final String ADMIN_COSMETICS = "/api/admin/cosmetics";
    private static final String ONE = ADMIN_COSMETICS + "/{key}";
    private static final String IMAGE = ONE + "/image";
    private static final String ORDER = ADMIN_COSMETICS + "/order";
    private static final String COSMETICS = "/api/cosmetics";
    private static final String PUBLIC_IMAGE = COSMETICS + "/{key}/image";
    private static final String MILESTONES = "/api/admin/milestones";
    private static final String KEY = "key";
    private static final String CATEGORY = "category";
    private static final String UNLOCK_TYPE = "unlockType";
    private static final String MILESTONE_KEY = "milestoneKey";
    private static final String ENABLED = "enabled";
    private static final String BLOCKS_HAIR_BACK = "blocksHairBack";
    private static final String HAIR = "hair";
    private static final String STARTER = "STARTER";
    private static final String MOUTH = "MOUTH";
    private static final String PLACEMENT = "placement";
    private static final String HEIGHT = "height";
    private static final String SIZE = "size";
    private static final String SPACING = "spacing";
    private static final String HAIR_FRONT = "HAIR_FRONT";
    private static final String IMAGE_URL = "imageUrl";
    private static final String MESSAGE = "message";
    private static final String HAND_ITEM = "HAND_ITEM";
    private static final String MILESTONE = "MILESTONE";
    private static final String SHOES = "SHOES";
    private static final String PNG_TYPE = "image/png";
    private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n', 0, 0, 0, 13};
    private static final byte[] WEBP = {'R', 'I', 'F', 'F', 4, 0, 0, 0, 'W', 'E', 'B', 'P', 'V', 'P', '8', ' '};
    private static final String BODY = "body_base";
    private static final String FIRST_MOVIE = "FIRST_MOVIE";
    private static final String UNKNOWN = "hand_gibt_es_nicht";
    private static final AtomicInteger COUNTER = new AtomicInteger();

    private String admin;

    @BeforeEach
    void setUp() {
        admin = AdminAccount.accessToken();
    }

    @Test
    void list_showsSeededPartsWithNamesAndOrder() {
        as(admin).when().get(ADMIN_COSMETICS)
                .then().statusCode(200)
                .body("find { it.key == 'shoes_red_sneaker' }.nameDe", equalTo("Rote Sneaker"))
                .body("find { it.key == 'hair_popcorn_bun' }.milestoneKey", nullValue())
                .body("find { it.key == 'body_base' }.sortOrder", equalTo(10))
                .body("find { it.key == 'body_base' }.enabled", equalTo(true));
    }

    @Test
    void create_linkedToMilestone_unlocksWhenTheMilestoneIsReachedAndCanBeDisabled() {
        String milestone = createMilestone();
        String key = uniqueKey();
        String user = TestAccounts.accessToken();
        String found = "find { it.key == '" + key + "' }";

        create(cosmetic(key, milestone, true)).statusCode(201)
                .header("Location", endsWith(ADMIN_COSMETICS + "/" + key))
                .body(MILESTONE_KEY, equalTo(milestone));
        try {
            as(user).when().get(COSMETICS).then().statusCode(200)
                    .body(found + ".milestone.key", equalTo(milestone))
                    .body(found + ".nameEn", equalTo("Test item"))
                    .body(found + ".unlocked", equalTo(false));
            as(admin).when().delete(MILESTONES + "/" + milestone).then().statusCode(409);

            as(user).contentType(ContentType.JSON)
                    .body(Map.of("tmdbId", TmdbWireMock.MOVIE_ID, "status", "WATCHED"))
                    .when().post("/api/me/entries").then().statusCode(201);
            as(user).when().get(COSMETICS).then().body(found + ".unlocked", equalTo(true));
            saveAvatar(user, key).statusCode(200);

            update(key, cosmetic(key, milestone, false)).statusCode(200).body(ENABLED, equalTo(false));

            as(user).when().get(COSMETICS).then().body(found, nullValue());
            saveAvatar(user, key).statusCode(200);
            saveAvatar(TestAccounts.accessToken(), key).statusCode(400);
        } finally {
            update(key, cosmetic(key, milestone, false)).statusCode(200);
        }
    }

    @Test
    void create_blocksHairBack_onlyCountsForHairFront() {
        Map<String, Object> hair = cosmetic(faceKey(HAIR), null, false);
        hair.put(CATEGORY, HAIR_FRONT);
        hair.put(UNLOCK_TYPE, STARTER);
        hair.put(BLOCKS_HAIR_BACK, true);
        create(hair).statusCode(201).body(BLOCKS_HAIR_BACK, equalTo(true));
        hair.put(BLOCKS_HAIR_BACK, false);
        update((String) hair.get(KEY), hair).statusCode(200).body(BLOCKS_HAIR_BACK, equalTo(false));

        Map<String, Object> handItem = cosmetic(uniqueKey(), null, false);
        handItem.put(UNLOCK_TYPE, STARTER);
        handItem.put(BLOCKS_HAIR_BACK, true);
        create(handItem).statusCode(201).body(BLOCKS_HAIR_BACK, equalTo(false));
    }

    @Test
    void hairTraits_areSavedForHairFrontAndIgnoredElsewhere() {
        Map<String, Object> hair = cosmetic(faceKey(HAIR), null, false);
        hair.put(CATEGORY, HAIR_FRONT);
        hair.put(UNLOCK_TYPE, STARTER);
        Map<String, Object> traits = new HashMap<>(Map.of("length", "LONG", "shape", "UPDO"));
        hair.put(HAIR, traits);
        create(hair).statusCode(201).body("hair.length", equalTo("LONG")).body("hair.shape", equalTo("UPDO"))
                .body("hair.texture", nullValue());
        traits.put("texture", "CURLY");
        update((String) hair.get(KEY), hair).statusCode(200).body("hair.texture", equalTo("CURLY"));
        hair.put(HAIR, null);
        update((String) hair.get(KEY), hair).statusCode(200).body(HAIR, nullValue());

        Map<String, Object> handItem = cosmetic(uniqueKey(), null, false);
        handItem.put(UNLOCK_TYPE, STARTER);
        handItem.put(HAIR, traits);
        create(handItem).statusCode(201).body(HAIR, nullValue());
    }

    @Test
    void hairTraits_withoutLength_isBadRequest() {
        Map<String, Object> hair = cosmetic(faceKey(HAIR), null, false);
        hair.put(CATEGORY, HAIR_FRONT);
        hair.put(UNLOCK_TYPE, STARTER);
        hair.put(HAIR, Map.of("shape", "OPEN"));
        create(hair).statusCode(400);
    }

    @Test
    void placement_isSavedForFacePartsAndSpacingOnlyForTwoHalves() {
        Map<String, Object> mouth = cosmetic(faceKey("mouth"), null, false);
        mouth.put(CATEGORY, MOUTH);
        mouth.put(UNLOCK_TYPE, STARTER);
        create(mouth).statusCode(201)
                .body(PLACEMENT, equalTo(Map.of(HEIGHT, 0, SIZE, 100, SPACING, 0)));
        mouth.put(PLACEMENT, Map.of(HEIGHT, -6, SIZE, 90, SPACING, 12));
        update((String) mouth.get(KEY), mouth).statusCode(200)
                .body(PLACEMENT, equalTo(Map.of(HEIGHT, -6, SIZE, 90, SPACING, 0)));

        Map<String, Object> brows = cosmetic(faceKey("brows"), null, false);
        brows.put(CATEGORY, "EYEBROWS");
        brows.put(UNLOCK_TYPE, STARTER);
        brows.put(PLACEMENT, Map.of(HEIGHT, 4, SIZE, 110, SPACING, -3));
        create(brows).statusCode(201)
                .body(PLACEMENT, equalTo(Map.of(HEIGHT, 4, SIZE, 110, SPACING, -3)));
        brows.remove(PLACEMENT);
        update((String) brows.get(KEY), brows).statusCode(200).body(PLACEMENT + "." + SIZE, equalTo(110));

        Map<String, Object> hair = cosmetic(faceKey(HAIR), null, false);
        hair.put(CATEGORY, HAIR_FRONT);
        hair.put(UNLOCK_TYPE, STARTER);
        hair.put(PLACEMENT, Map.of(HEIGHT, 10, SIZE, 95, SPACING, 7));
        create(hair).statusCode(201)
                .body(PLACEMENT, equalTo(Map.of(HEIGHT, 10, SIZE, 95, SPACING, 0)));

        Map<String, Object> handItem = cosmetic(uniqueKey(), null, false);
        handItem.put(UNLOCK_TYPE, STARTER);
        handItem.put(PLACEMENT, Map.of(HEIGHT, 4, SIZE, 110, SPACING, -3));
        create(handItem).statusCode(201).body(PLACEMENT + "." + SIZE, equalTo(100));
    }

    @Test
    void placement_outOfRange_isRejected() {
        Map<String, Object> nose = cosmetic(faceKey("nose"), null, false);
        nose.put(CATEGORY, "NOSE");
        nose.put(UNLOCK_TYPE, STARTER);
        nose.put(PLACEMENT, Map.of(HEIGHT, 0, SIZE, 300, SPACING, 0));
        create(nose).statusCode(400);
    }

    @Test
    void placement_seed_happyEyesHigherAndNosesSmaller() {
        given().auth().oauth2(TestAccounts.accessToken()).when().get(COSMETICS).then().statusCode(200)
                .body("find { it.key == 'eyes_happy' }." + PLACEMENT + "." + HEIGHT, equalTo(8))
                .body("findAll { it.category == 'NOSE' && it.key != 'nose_hook' }." + PLACEMENT + "." + SIZE,
                        everyItem(equalTo(65)))
                .body("find { it.key == 'nose_hook' }." + PLACEMENT + "." + SIZE, equalTo(81))
                .body("find { it.key == 'eyes_wide' }." + PLACEMENT + "." + HEIGHT, equalTo(0));
    }

    @Test
    void create_milestonePart_worksWithoutMilestoneButNotWithUnknownOne() {
        create(cosmetic(uniqueKey(), null, false)).statusCode(201)
                .body(UNLOCK_TYPE, equalTo(MILESTONE))
                .body(MILESTONE_KEY, nullValue());
        create(cosmetic(uniqueKey(), "GIBT_ES_NICHT", false)).statusCode(400)
                .body(MESSAGE, equalTo("Diesen Meilenstein gibt es nicht."));
    }

    @Test
    void create_existingOrInvalidKey_isRejected() {
        create(cosmetic(BODY, FIRST_MOVIE, false)).statusCode(409);
        create(cosmetic("ohneunterstrich", FIRST_MOVIE, false)).statusCode(400);
    }

    @Test
    void create_withUserToken_isForbidden() {
        given().auth().oauth2(TestAccounts.accessToken()).contentType(ContentType.JSON)
                .body(cosmetic(uniqueKey(), FIRST_MOVIE, false))
                .when().post(ADMIN_COSMETICS).then().statusCode(403);
    }

    @Test
    void update_unknownPart_returnsNotFound() {
        update(UNKNOWN, cosmetic(UNKNOWN, FIRST_MOVIE, false)).statusCode(404);
    }

    @Test
    void update_starterPartWithoutToken_isUnauthorized() {
        given().contentType(ContentType.JSON).body(cosmetic(BODY, null, true))
                .when().put(ONE, BODY).then().statusCode(401);
    }

    @Test
    void reorder_shoes_changesOrderWithinTheCategory() {
        List<String> original = shoes(as(admin).when().get(ADMIN_COSMETICS).then().extract().path("$"));
        List<String> reversed = new ArrayList<>(original);
        Collections.reverse(reversed);

        try {
            List<Map<String, Object>> result = reorder(SHOES, reversed).statusCode(200).extract().path("$");
            assertEquals(reversed, shoes(result));
        } finally {
            reorder(SHOES, original).statusCode(200);
        }
    }

    @Test
    void reorder_keyFromAnotherCategory_isRejected() {
        reorder(SHOES, List.of(BODY)).statusCode(400)
                .body(MESSAGE, equalTo("Bitte jedes Teil dieser Ebene genau einmal angeben."));
    }

    @Test
    void image_uploadServeAndDelete() {
        String key = uniqueKey();
        create(cosmetic(key, FIRST_MOVIE, false)).statusCode(201).body(IMAGE_URL, nullValue());

        String url = putImage(key, PNG).statusCode(200)
                .body(IMAGE_URL, startsWith(COSMETICS + "/" + key + "/image?v=")).extract().path(IMAGE_URL);
        String etag = given().when().get(PUBLIC_IMAGE, key)
                .then().statusCode(200).contentType(PNG_TYPE).header("ETag", notNullValue())
                .extract().header("ETag");
        byte[] served = given().when().get(url).then().statusCode(200).extract().asByteArray();
        assertArrayEquals(PNG, served);
        given().header("If-None-Match", etag).when().get(PUBLIC_IMAGE, key).then().statusCode(304);

        putImage(key, WEBP).statusCode(200);
        given().when().get(PUBLIC_IMAGE, key).then().statusCode(200).contentType("image/webp");

        as(admin).when().delete(IMAGE, key).then().statusCode(204);
        given().when().get(PUBLIC_IMAGE, key).then().statusCode(404);
        as(admin).when().delete(IMAGE, key).then().statusCode(404);
    }

    @Test
    void image_notAnImageOrTooLarge_isRejected() {
        putImage(BODY, "kein bild".getBytes(StandardCharsets.UTF_8)).statusCode(400)
                .body(MESSAGE, equalTo("Bitte ein Bild als WebP oder PNG hochladen."));
        byte[] large = Arrays.copyOf(PNG, 2 * 1024 * 1024 + 1);
        putImage(BODY, large).statusCode(400).body(MESSAGE, equalTo("Das Bild darf höchstens 2 MB groß sein."));
    }

    @Test
    void image_unknownPart_returnsNotFound() {
        putImage(UNKNOWN, PNG).statusCode(404);
        given().when().get(PUBLIC_IMAGE, BODY).then().statusCode(404);
    }

    private ValidatableResponse saveAvatar(String token, String handItem) {
        Map<String, String> parts = new HashMap<>();
        parts.put("BACKGROUND", "background_grid_studio");
        parts.put("BODY", BODY);
        parts.put("FACE", "eyes_wide");
        parts.put(MOUTH, "mouth_smile");
        parts.put("OUTFIT", "outfit_sweater_blue_jeans");
        parts.put(HAIR_FRONT, "hair_wavy");
        parts.put(HAND_ITEM, handItem);
        Map<String, Object> body = Map.of("parts", parts, "skinTone", "SKIN_2", "hairColor", "BLOND",
                "eyeColor", "GREY");
        return as(token).contentType(ContentType.JSON).body(body).when().put("/api/me/avatar")
                .then();
    }

    private String createMilestone() {
        String key = "TEST_" + System.nanoTime() + "_" + COUNTER.incrementAndGet();
        Map<String, Object> body = new HashMap<>();
        body.put(KEY, key);
        body.put("type", "MOVIES_WATCHED");
        body.put("target", 1);
        body.put(ENABLED, true);
        as(admin).contentType(ContentType.JSON).body(body).when().post(MILESTONES).then().statusCode(201);
        return key;
    }

    private ValidatableResponse putImage(String key, byte[] data) {
        return as(admin).contentType(PNG_TYPE).body(data).when().put(IMAGE, key).then();
    }

    private ValidatableResponse reorder(String category, List<String> keys) {
        return as(admin).contentType(ContentType.JSON).body(Map.of(CATEGORY, category, "keys", keys))
                .when().put(ORDER).then();
    }

    private ValidatableResponse create(Map<String, Object> body) {
        return as(admin).contentType(ContentType.JSON).body(body).when().post(ADMIN_COSMETICS).then();
    }

    private ValidatableResponse update(String key, Map<String, Object> body) {
        Map<String, Object> update = new HashMap<>(body);
        update.remove(KEY);
        update.remove(CATEGORY);
        return as(admin).contentType(ContentType.JSON).body(update).when().put(ONE, key).then();
    }

    /** Teile aus Tests bleiben am Ende ausgeschaltet, damit sie die Listen anderer Tests nicht ändern. */
    private static String faceKey(String prefix) {
        return prefix + "_test_" + System.nanoTime() + "_" + COUNTER.incrementAndGet();
    }

    private static Map<String, Object> cosmetic(String key, String milestoneKey, boolean enabled) {
        Map<String, Object> body = new HashMap<>();
        body.put(KEY, key);
        body.put(CATEGORY, HAND_ITEM);
        body.put("rarity", "RARE");
        body.put(UNLOCK_TYPE, milestoneKey == null && enabled ? STARTER : MILESTONE);
        body.put(MILESTONE_KEY, milestoneKey);
        body.put("nameDe", "Testteil");
        body.put("nameEn", "Test item");
        body.put(ENABLED, enabled);
        return body;
    }

    private static List<String> shoes(List<Map<String, Object>> cosmetics) {
        return cosmetics.stream().filter(cosmetic -> SHOES.equals(cosmetic.get(CATEGORY)))
                .map(cosmetic -> (String) cosmetic.get(KEY)).toList();
    }

    private static String uniqueKey() {
        return "hand_test_" + System.nanoTime() + "_" + COUNTER.incrementAndGet();
    }

    private static RequestSpecification as(String token) {
        return given().auth().oauth2(token);
    }
}
