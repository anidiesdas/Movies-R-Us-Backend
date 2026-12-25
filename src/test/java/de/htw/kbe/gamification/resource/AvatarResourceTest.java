package de.htw.kbe.gamification.resource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;

import de.htw.kbe.gamification.dto.XpSource;
import de.htw.kbe.gamification.service.XpService;
import de.htw.kbe.support.TestAccounts;
import de.htw.kbe.support.TmdbWireMock;
import io.quarkus.test.common.TestResourceScope;
import io.quarkus.test.common.WithTestResource;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import io.restassured.response.ValidatableResponse;
import io.restassured.specification.RequestSpecification;
import jakarta.inject.Inject;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@QuarkusTest
@WithTestResource(value = TmdbWireMock.class, scope = TestResourceScope.GLOBAL)
class AvatarResourceTest {

    private static final String AVATAR = "/api/me/avatar";
    private static final String COSMETICS = "/api/cosmetics";
    private static final String PROGRESS = "/api/me/progress";
    private static final String PARTS = "parts";
    private static final String HAIR = "HAIR_FRONT";
    private static final String FACE = "face";
    private static final String EYE_HEIGHT = "eyeHeight";
    private static final String EYE_SPACING = "eyeSpacing";
    private static final String EYE_SIZE = "eyeSize";
    private static final String NOSE_HEIGHT = "noseHeight";
    private static final String NOSE_SIZE = "noseSize";
    private static final String MOUTH_HEIGHT = "mouthHeight";
    private static final String MOUTH_SIZE = "mouthSize";
    private static final String FRAME = "FRAME";
    private static final String MESSAGE = "message";
    private static final String XP_AWARDED = "xpAwarded";
    private static final String POPCORN_BUN = "hair_popcorn_bun";
    private static final String HAND_ITEM = "HAND_ITEM";
    private static final String TICKET_STUB = "hand_ticket_stub";
    private static final String LOCKED = "Dieses Teil ist noch nicht freigeschaltet.";
    private static final String WAVY_BROWN = "hair_wavy_brown";
    private static final String HAIR_BACK = "HAIR_BACK";
    private static final String LONG_BACK = "hair_back_long_brown";
    private static final String PARTED_BROWN = "hair_parted_brown";

    @Inject
    XpService xpService;

    private String token;

    @BeforeEach
    void setUp() {
        token = TestAccounts.accessToken();
    }

    @Test
    void get_withoutAvatar_returnsNotFound() {
        as(token).when().get(AVATAR)
                .then().statusCode(404)
                .body(MESSAGE, equalTo("Du hast noch keinen Avatar."));
    }

    @Test
    void get_withoutToken_returnsUnauthorized() {
        given().when().get(AVATAR).then().statusCode(401);
        given().when().get(COSMETICS).then().statusCode(401);
    }

    @Test
    void put_firstAvatar_savesPartsAndGives25Xp() {
        put(starterParts()).statusCode(200)
                .body(PARTS + "." + HAIR, equalTo(WAVY_BROWN))
                .body(XP_AWARDED, equalTo(25));

        as(token).when().get(AVATAR).then().statusCode(200).body(PARTS + ".BODY", equalTo("body_3"));
        assertEquals(25, xp());
    }

    @Test
    void put_changedAgain_givesXpOnlyOnce() {
        put(starterParts()).statusCode(200);
        Map<String, String> changed = starterParts();
        changed.put(HAIR, "hair_quiff_black");

        put(changed).statusCode(200).body(XP_AWARDED, equalTo(0)).body(PARTS + "." + HAIR, equalTo("hair_quiff_black"));
        assertEquals(25, xp());
    }

    @Test
    void put_withoutFace_usesMiddleSteps() {
        put(starterParts()).statusCode(200)
                .body(face(EYE_HEIGHT), equalTo(2))
                .body(face(EYE_SPACING), equalTo(2))
                .body(face(EYE_SIZE), equalTo(2))
                .body(face(NOSE_HEIGHT), equalTo(2))
                .body(face(NOSE_SIZE), equalTo(2))
                .body(face(MOUTH_HEIGHT), equalTo(2))
                .body(face(MOUTH_SIZE), equalTo(2));
    }

    @Test
    void put_faceSteps_areSavedIndependently() {
        Map<String, Integer> face = Map.of(EYE_HEIGHT, 3, EYE_SPACING, 1, NOSE_SIZE, 1, MOUTH_SIZE, 3);
        putWithFace(face).statusCode(200);

        as(token).when().get(AVATAR).then().statusCode(200)
                .body(face(EYE_HEIGHT), equalTo(3))
                .body(face(EYE_SPACING), equalTo(1))
                .body(face(EYE_SIZE), equalTo(2))
                .body(face(NOSE_HEIGHT), equalTo(2))
                .body(face(NOSE_SIZE), equalTo(1))
                .body(face(MOUTH_HEIGHT), equalTo(2))
                .body(face(MOUTH_SIZE), equalTo(3));
    }

    @Test
    void put_faceStepOutOfRange_returnsBadRequest() {
        putWithFace(Map.of(EYE_HEIGHT, 4)).statusCode(400);
        putWithFace(Map.of(MOUTH_SIZE, 0)).statusCode(400);
        putWithFace(Map.of(NOSE_HEIGHT, 4)).statusCode(400);
        assertEquals(0, xp());
    }

    @Test
    void put_missingCategory_returnsBadRequest() {
        Map<String, String> parts = starterParts();
        parts.remove("FACE");

        put(parts).statusCode(400).body(MESSAGE, equalTo("Bitte wähle für jede Kategorie ein Teil."));
        assertEquals(0, xp());
    }

    @Test
    void put_withoutOptionalLayers_isAllowed() {
        Map<String, String> parts = starterParts();
        parts.remove(FRAME);

        put(parts).statusCode(200).body(PARTS + "." + FRAME, nullValue());
    }

    @Test
    void put_optionalStarterLayers_savesEveryLayer() {
        Map<String, String> parts = starterParts();
        parts.put(HAIR, PARTED_BROWN);
        parts.put(HAIR_BACK, LONG_BACK);
        parts.put("FACE_ACCESSORY", "glasses_round");

        put(parts).statusCode(200)
                .body(PARTS + "." + HAIR_BACK, equalTo(LONG_BACK))
                .body(PARTS + ".FACE_ACCESSORY", equalTo("glasses_round"));
    }

    @Test
    void put_bodyInHairLayer_returnsBadRequest() {
        Map<String, String> parts = starterParts();
        parts.put(HAIR_BACK, "body_2");

        put(parts).statusCode(400).body(MESSAGE, equalTo("Dieses Teil passt nicht in diese Kategorie."));
    }

    @Test
    void put_unknownPart_returnsBadRequest() {
        Map<String, String> parts = starterParts();
        parts.put(HAIR, "hair_unbekannt");

        put(parts).statusCode(400).body(MESSAGE, equalTo("Dieses Teil gibt es nicht."));
    }

    @Test
    void put_disabledPlaceholderHair_isLocked() {
        Map<String, String> parts = starterParts();
        parts.put(HAIR, "hair_curly");

        put(parts).statusCode(400).body(MESSAGE, equalTo(LOCKED));
    }

    @Test
    void cosmetics_studioBackgroundsAndHairInEveryColor_areStarterParts() {
        given().auth().oauth2(token).when().get(COSMETICS)
                .then().statusCode(200)
                .body("findAll { it.key.startsWith('background_studio_') }.size()", equalTo(5))
                .body("findAll { it.key ==~ /hair_(shaggy|quiff|swept|wavy)_.+/ && it.unlocked }.size()", equalTo(20))
                .body("find { it.key == 'hair_curly' }", nullValue())
                .body("findAll { it.category == 'BACKGROUND' }[0].key", equalTo("background_studio_cream"));
    }

    @Test
    void cosmetics_shortHairBlocksHairBackAndLongHairBackComesInEveryColor() {
        given().auth().oauth2(token).when().get(COSMETICS)
                .then().statusCode(200)
                .body("findAll { it.key ==~ /hair_(shaggy|quiff|swept|wavy)_.+/ && !it.blocksHairBack }", hasSize(0))
                .body("findAll { it.key.startsWith('hair_parted_') && it.unlocked && !it.blocksHairBack }", hasSize(5))
                .body("findAll { it.key.startsWith('hair_back_long_') && it.unlocked }.size()", equalTo(5))
                .body("find { it.key == 'hair_back_long' }", nullValue())
                .body("findAll { it.category == 'HAIR_BACK' }[0].key", equalTo("hair_back_long_blond"));
    }

    @Test
    void put_shortHairWithHairBack_isRejected() {
        Map<String, String> parts = starterParts();
        parts.put(HAIR_BACK, LONG_BACK);

        put(parts).statusCode(400).body(MESSAGE, equalTo("Zu dieser Frisur passen keine Haare hinten."));
    }

    @Test
    void put_hairBackWithFrontThatAllowsIt_isSaved() {
        Map<String, String> parts = starterParts();
        parts.put(HAIR, PARTED_BROWN);
        parts.put(HAIR_BACK, LONG_BACK);

        put(parts).statusCode(200).body(PARTS + "." + HAIR_BACK, equalTo(LONG_BACK));
    }

    @Test
    void put_partInWrongCategory_returnsBadRequest() {
        Map<String, String> parts = starterParts();
        parts.put(HAIR, "frame_simple");

        put(parts).statusCode(400).body(MESSAGE, equalTo("Dieses Teil passt nicht in diese Kategorie."));
    }

    @Test
    void put_lockedPart_returnsBadRequest() {
        Map<String, String> parts = starterParts();
        parts.put(HAIR, POPCORN_BUN);

        put(parts).statusCode(400).body(MESSAGE, equalTo(LOCKED));
    }

    @Test
    void put_levelRewardAfterReachingLevel_isAllowed() {
        long userId = as(token).when().get("/api/me").then().statusCode(200).extract().<Integer>path("id");
        xpService.awardOnce(userId, XpSource.ENTRY_WATCHED, "test", 1000);
        Map<String, String> parts = starterParts();
        parts.put(HAIR, POPCORN_BUN);

        put(parts).statusCode(200).body(PARTS + "." + HAIR, equalTo(POPCORN_BUN));
    }

    @Test
    void cosmetics_newAccount_showsStarterSetUnlockedAndRewardsLocked() {
        List<Map<String, Object>> list = as(token).when().get(COSMETICS)
                .then().statusCode(200).body("$", hasSize(96))
                .extract().path("$");

        long unlocked = list.stream().filter(cosmetic -> Boolean.TRUE.equals(cosmetic.get("unlocked"))).count();
        assertEquals(77, unlocked);
    }

    @Test
    void cosmetics_badgeReward_namesItsBadgeAndIsLockedWithoutIt() {
        as(token).when().get(COSMETICS)
                .then().statusCode(200)
                .body("find { it.key == 'hand_ticket_stub' }.unlockType", equalTo("MILESTONE"))
                .body("find { it.key == 'hand_ticket_stub' }.milestone.key", equalTo("FIRST_MOVIE"))
                .body("find { it.key == 'hand_ticket_stub' }.milestone.type", equalTo("MOVIES_WATCHED"))
                .body("find { it.key == 'hand_ticket_stub' }.nameDe", equalTo("Kinokarte"))
                .body("find { it.key == 'hand_ticket_stub' }.unlocked", equalTo(false))
                .body("find { it.key == 'hair_popcorn_bun' }.milestone.key", equalTo("LEVEL_5"))
                .body("find { it.key == 'hair_popcorn_bun' }.milestone.target", equalTo(5))
                .body("find { it.key == 'body_1' }.milestone", nullValue())
                .body("find { it.key == 'body_1' }.imageUrl", nullValue());
    }

    @Test
    void put_badgeRewardWithoutBadge_isRejected() {
        Map<String, String> parts = starterParts();
        parts.put(HAND_ITEM, TICKET_STUB);

        put(parts).statusCode(400).body(MESSAGE, equalTo(LOCKED));
    }

    @Test
    void put_badgeRewardAfterEarningBadge_isAllowed() {
        as(token).contentType(ContentType.JSON).body(Map.of("tmdbId", TmdbWireMock.MOVIE_ID, "status", "WATCHED"))
                .when().post("/api/me/entries").then().statusCode(201);
        Map<String, String> parts = starterParts();
        parts.put(HAND_ITEM, TICKET_STUB);

        put(parts).statusCode(200).body(PARTS + "." + HAND_ITEM, equalTo(TICKET_STUB));
        as(token).when().get(COSMETICS)
                .then().statusCode(200).body("find { it.key == 'hand_ticket_stub' }.unlocked", equalTo(true));
    }

    private Map<String, String> starterParts() {
        Map<String, String> parts = new HashMap<>();
        parts.put("BACKGROUND", "background_cinema");
        parts.put("BODY", "body_3");
        parts.put("FACE", "eyes_dot");
        parts.put("MOUTH", "mouth_smile");
        parts.put("OUTFIT", "outfit_hoodie");
        parts.put(HAIR, WAVY_BROWN);
        parts.put(FRAME, "frame_simple");
        return parts;
    }

    private static String face(String setting) {
        return FACE + "." + setting;
    }

    private ValidatableResponse putWithFace(Map<String, Integer> face) {
        Map<String, Object> body = Map.of(PARTS, starterParts(), FACE, face);
        return as(token).contentType(ContentType.JSON).body(body).when().put(AVATAR).then();
    }

    private ValidatableResponse put(Map<String, String> parts) {
        return as(token).contentType(ContentType.JSON).body(Map.of(PARTS, parts)).when().put(AVATAR).then();
    }

    private int xp() {
        return as(token).when().get(PROGRESS).then().statusCode(200).extract().path("xp");
    }

    private static RequestSpecification as(String token) {
        return given().auth().oauth2(token);
    }
}
