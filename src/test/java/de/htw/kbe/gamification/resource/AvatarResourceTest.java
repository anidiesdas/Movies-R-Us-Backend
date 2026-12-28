package de.htw.kbe.gamification.resource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;

import de.htw.kbe.support.TestAccounts;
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
    private static final String BROW_HEIGHT = "browHeight";
    private static final String BROW_SPACING = "browSpacing";
    private static final String BROW_SIZE = "browSize";
    private static final String NOSE_HEIGHT = "noseHeight";
    private static final String NOSE_SIZE = "noseSize";
    private static final String MOUTH_HEIGHT = "mouthHeight";
    private static final String MOUTH_SIZE = "mouthSize";
    private static final String GLASSES_HEIGHT = "glassesHeight";
    private static final String GLASSES_SIZE = "glassesSize";
    private static final String PET = "PET";
    private static final String MESSAGE = "message";
    private static final String LOGIN_REQUIRED = "Bitte melde dich an.";
    private static final String XP_AWARDED = "xpAwarded";
    private static final String POPCORN_BUN = "hair_popcorn_bun";
    private static final String LOCKED = "Dieses Teil ist noch nicht freigeschaltet.";
    private static final String SHAGGY = "hair_shaggy";
    private static final String QUIFF = "hair_quiff";
    private static final String BUN = "hair_bun";
    private static final String CURLS_SHORT = "hair_curls_short";
    private static final String HAIR_BACK = "HAIR_BACK";
    private static final String LONG_BACK = "hair_back_long";
    private static final String MEDIUM = "hair_medium";
    private static final String SKIN_TONE = "skinTone";
    private static final String HAIR_COLOR = "hairColor";
    private static final String EYE_COLOR = "eyeColor";
    private static final String LIGHT_BLUE = "LIGHT_BLUE";
    private static final String SKIN_4 = "SKIN_4";
    private static final String TEAL = "TEAL";
    private static final String EYEBROWS = "EYEBROWS";
    private static final String SOFT_BROWS = "brows_soft";
    private static final String BODY = "body_base";
    private static final String ROUND_GLASSES = "glasses_round";
    private static final String AVIATOR = "glasses_aviator";
    private static final String GRID_STUDIO = "background_grid_studio";
    private static final String YETI_BALL = "pet_yeti_ball";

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
                .body(PARTS + "." + HAIR, equalTo(SHAGGY))
                .body(XP_AWARDED, equalTo(25));

        as(token).when().get(AVATAR).then().statusCode(200)
                .body(PARTS + ".BODY", equalTo(BODY))
                .body(SKIN_TONE, equalTo(SKIN_4))
                .body(HAIR_COLOR, equalTo(TEAL))
                .body(EYE_COLOR, equalTo(LIGHT_BLUE));
        assertEquals(25, xp());
    }

    @Test
    void put_changedAgain_givesXpOnlyOnce() {
        put(starterParts()).statusCode(200);
        Map<String, String> changed = starterParts();
        changed.put(HAIR, QUIFF);

        put(changed).statusCode(200).body(XP_AWARDED, equalTo(0)).body(PARTS + "." + HAIR, equalTo(QUIFF));
        assertEquals(25, xp());
    }

    @Test
    void put_withoutFace_usesMiddleSteps() {
        put(starterParts()).statusCode(200)
                .body(face(EYE_HEIGHT), equalTo(2))
                .body(face(EYE_SPACING), equalTo(2))
                .body(face(EYE_SIZE), equalTo(2))
                .body(face(BROW_HEIGHT), equalTo(2))
                .body(face(BROW_SPACING), equalTo(2))
                .body(face(BROW_SIZE), equalTo(2))
                .body(face(NOSE_HEIGHT), equalTo(2))
                .body(face(NOSE_SIZE), equalTo(2))
                .body(face(MOUTH_HEIGHT), equalTo(2))
                .body(face(MOUTH_SIZE), equalTo(2))
                .body(face(GLASSES_HEIGHT), equalTo(2))
                .body(face(GLASSES_SIZE), equalTo(2));
    }

    @Test
    void put_glassesSteps_areSavedWithTheGlasses() {
        Map<String, String> parts = starterParts();
        parts.put("FACE_ACCESSORY", AVIATOR);
        Map<String, Object> body = Map.of(PARTS, parts, SKIN_TONE, SKIN_4, HAIR_COLOR, TEAL, EYE_COLOR, LIGHT_BLUE,
                FACE, Map.of(GLASSES_HEIGHT, 1, GLASSES_SIZE, 3));
        as(token).contentType(ContentType.JSON).body(body).when().put(AVATAR).then().statusCode(200);

        as(token).when().get(AVATAR).then().statusCode(200)
                .body(PARTS + ".FACE_ACCESSORY", equalTo(AVIATOR))
                .body(face(GLASSES_HEIGHT), equalTo(1))
                .body(face(GLASSES_SIZE), equalTo(3))
                .body(face(NOSE_SIZE), equalTo(2));
    }

    @Test
    void put_faceSteps_areSavedIndependently() {
        Map<String, Integer> face = Map.of(EYE_HEIGHT, 3, EYE_SPACING, 1, BROW_HEIGHT, 1, BROW_SIZE, 3, NOSE_SIZE, 1,
                MOUTH_SIZE, 3);
        putWithFace(face).statusCode(200);

        as(token).when().get(AVATAR).then().statusCode(200)
                .body(face(EYE_HEIGHT), equalTo(3))
                .body(face(EYE_SPACING), equalTo(1))
                .body(face(EYE_SIZE), equalTo(2))
                .body(face(BROW_HEIGHT), equalTo(1))
                .body(face(BROW_SPACING), equalTo(2))
                .body(face(BROW_SIZE), equalTo(3))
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
        putWithFace(Map.of(GLASSES_SIZE, 0)).statusCode(400);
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
        parts.remove(PET);

        put(parts).statusCode(200).body(PARTS + "." + PET, nullValue());
    }

    @Test
    void put_optionalStarterLayers_savesEveryLayer() {
        Map<String, String> parts = starterParts();
        parts.put(HAIR, MEDIUM);
        parts.put("FACE_ACCESSORY", ROUND_GLASSES);

        put(parts).statusCode(200)
                .body(PARTS + "." + HAIR, equalTo(MEDIUM))
                .body(PARTS + ".FACE_ACCESSORY", equalTo(ROUND_GLASSES));
    }

    @Test
    void put_bodyInHairLayer_returnsBadRequest() {
        Map<String, String> parts = starterParts();
        parts.put(HAIR_BACK, BODY);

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
    void cosmetics_onePartPerShapeWithoutColorVariants() {
        given().auth().oauth2(token).when().get(COSMETICS)
                .then().statusCode(200)
                .body("findAll { it.category == 'BODY' }.key", equalTo(List.of(BODY)))
                .body("findAll { it.category ==~ /HAIR_.+/ && it.key ==~ /.+_(blond|brown|black|red|grey)/ }",
                        hasSize(0))
                .body("findAll { it.key.startsWith('background_studio_') }", hasSize(0))
                .body("find { it.key == 'hair_curly' }", nullValue())
                .body("findAll { it.category == 'BACKGROUND' }[0].key", equalTo(GRID_STUDIO));
    }

    @Test
    void put_eyebrowsWithLightBrownHair_savesBoth() {
        Map<String, String> parts = starterParts();
        parts.put(EYEBROWS, SOFT_BROWS);
        Map<String, Object> body = Map.of(PARTS, parts, SKIN_TONE, SKIN_4, HAIR_COLOR, "LIGHT_BROWN",
                EYE_COLOR, LIGHT_BLUE);

        as(token).contentType(ContentType.JSON).body(body).when().put(AVATAR).then().statusCode(200)
                .body(PARTS + "." + EYEBROWS, equalTo(SOFT_BROWS))
                .body(HAIR_COLOR, equalTo("LIGHT_BROWN"));
    }

    @Test
    void cosmetics_tenEyebrowsInOrderOfTheDesignTeam() {
        given().auth().oauth2(token).when().get(COSMETICS)
                .then().statusCode(200)
                .body("findAll { it.category == 'EYEBROWS' }.key", equalTo(List.of("brows_block", SOFT_BROWS,
                        "brows_thin", "brows_angry", "brows_raised", "brows_worried", "brows_stern", "brows_flat",
                        "brows_skeptical", "brows_bushy")))
                .body("findAll { it.category == 'EYEBROWS' && !it.unlocked }", hasSize(0));
    }

    @Test
    void cosmetics_tenEyesInOrderOfTheDesignSheet() {
        given().auth().oauth2(token).when().get(COSMETICS)
                .then().statusCode(200)
                .body("findAll { it.category == 'FACE' }.key", equalTo(List.of("eyes_annoyed", "eyes_lashes",
                        "eyes_happy", "eyes_wink", "eyes_sparkle", "eyes_sleepy", "eyes_bored", "eyes_wide",
                        "eyes_skeptical", "eyes_fierce")))
                .body("findAll { it.category == 'FACE' && !it.unlocked }", hasSize(0));
    }

    @Test
    void cosmetics_fiveNosesInOrderOfTheDesignTeam() {
        given().auth().oauth2(token).when().get(COSMETICS)
                .then().statusCode(200)
                .body("findAll { it.category == 'NOSE' }.key",
                        equalTo(List.of("nose_hook", "nose_dot", "nose_arch", "nose_u", "nose_curve")))
                .body("findAll { it.category == 'NOSE' && !it.unlocked }", hasSize(0));
    }

    @Test
    void cosmetics_twentyHairstylesSortedByLength() {
        given().auth().oauth2(token).when().get(COSMETICS)
                .then().statusCode(200)
                .body("findAll { it.category == 'HAIR_FRONT' && it.unlockType == 'STARTER' }.key", equalTo(List.of(
                        "hair_crew_cut", "hair_curls_tight", "hair_swept_up", "hair_pompadour", QUIFF, "hair_messy",
                        SHAGGY, CURLS_SHORT, BUN, "hair_afro", "hair_bob", "hair_shoulder", "hair_curls_medium", MEDIUM,
                        "hair_layered", "hair_locs", "hair_curls_long", "hair_pigtails", "hair_straight",
                        "hair_wavy")))
                .body("findAll { it.category == 'HAIR_FRONT' && it.blocksHairBack }.key", equalTo(List.of(
                        "hair_crew_cut", "hair_curls_tight", "hair_swept_up", "hair_pompadour", QUIFF, "hair_messy",
                        SHAGGY, CURLS_SHORT, BUN)))
                .body("find { it.key == 'hair_swept' }", nullValue())
                .body("findAll { it.category == 'HAIR_BACK' }", hasSize(0));
    }

    @Test
    void cosmetics_hairstylesHaveTraitsForFilters() {
        given().auth().oauth2(token).when().get(COSMETICS)
                .then().statusCode(200)
                .body("findAll { it.category == 'HAIR_FRONT' && it.hair == null }", hasSize(0))
                .body("find { it.key == '" + POPCORN_BUN + "' }.hair.shape", equalTo("UPDO"))
                .body("find { it.key == 'hair_crew_cut' }.hair.length", equalTo("SHORT"))
                .body("find { it.key == 'hair_wavy' }.hair.texture", equalTo("WAVY"))
                .body("find { it.key == 'hair_pigtails' }.hair.shape", equalTo("UPDO"))
                .body("find { it.key == 'hair_locs' }.hair.texture", nullValue())
                .body("findAll { it.category != 'HAIR_FRONT' && it.hair != null }", hasSize(0));
    }

    @Test
    void cosmetics_glassesFromTheDesignTeamAreStarterParts() {
        given().auth().oauth2(token).when().get(COSMETICS)
                .then().statusCode(200)
                .body("findAll { it.category == 'FACE_ACCESSORY' && it.unlockType == 'STARTER' }.key", equalTo(List.of(
                        ROUND_GLASSES, "glasses_wayfarer", "glasses_clear_square", "glasses_octagon",
                        "glasses_half_rim", "glasses_round_shades", AVIATOR, "glasses_cat_eye", "glasses_visor")))
                .body("findAll { it.category == 'FACE_ACCESSORY' && it.unlockType == 'STARTER' && !it.unlocked }",
                        hasSize(0));
    }

    @Test
    void cosmetics_handItemsAuraFramesAndStatus_areGone() {
        given().auth().oauth2(token).when().get(COSMETICS)
                .then().statusCode(200)
                .body("findAll { it.category in ['HAND_ITEM', 'AURA', 'FRAME', 'STATUS'] }", hasSize(0))
                .body("find { it.key == 'mouth_dimple' }", nullValue());
    }

    @Test
    void cosmetics_petsOfTheDesignTeamAreStarterParts() {
        given().auth().oauth2(token).when().get(COSMETICS)
                .then().statusCode(200)
                .body("findAll { it.category == 'PET' && it.unlockType == 'STARTER' }.key", equalTo(List.of(
                        "pet_bat_goggles", YETI_BALL, "pet_yeti_angel", "pet_yeti_head", "pet_yeti_sitting")));
    }

    @Test
    void put_handItem_isLocked() {
        Map<String, String> parts = starterParts();
        parts.put("HAND_ITEM", "hand_phone");

        put(parts).statusCode(400).body(MESSAGE, equalTo(LOCKED));
    }

    @Test
    void cosmetics_newBackgroundsFromTheDesignTeam() {
        given().auth().oauth2(token).when().get(COSMETICS)
                .then().statusCode(200)
                .body("findAll { it.category == 'BACKGROUND' && it.unlockType == 'STARTER' }.key", equalTo(List.of(
                        GRID_STUDIO, "background_grid_studio_mint", "background_grid_studio_lavender",
                        "background_grid_studio_rose", "background_grid_studio_peach", "background_grid_studio_grey",
                        "background_graffiti", "background_desert_suns", "background_server_room",
                        "background_town_square_storm", "background_jungle_gate", "background_city_rooftop",
                        "background_city_corner", "background_classroom", "background_park", "background_beach",
                        "background_space_station", "background_enchanted_forest", "background_candy_land",
                        "background_neon_alley", "background_underwater")));
    }

    @Test
    void cosmetics_headwearInFiveColorsEach_isInTheStarterSet() {
        given().auth().oauth2(token).when().get(COSMETICS)
                .then().statusCode(200)
                .body("findAll { it.category == 'HEADWEAR' }", hasSize(25))
                .body("findAll { it.category == 'HEADWEAR' }.key.take(5)", equalTo(List.of("headwear_cap",
                        "headwear_cap_red", "headwear_cap_black", "headwear_cap_green", "headwear_cap_pink")))
                .body("findAll { it.category == 'HEADWEAR' }.unlockType", everyItem(equalTo("STARTER")))
                .body("findAll { it.category == 'HEADWEAR' }.unlocked", everyItem(equalTo(true)))
                .body("findAll { it.key.startsWith('headwear_crown') }.rarity", everyItem(equalTo("LEGENDARY")))
                .body("findAll { it.key.startsWith('headwear_beanie') }.rarity", everyItem(equalTo("RARE")))
                .body("findAll { it.key.startsWith('headwear_cap') }.placement.height", everyItem(equalTo(25)))
                .body("findAll { it.key.startsWith('headwear_crown') }.placement.height", everyItem(equalTo(-15)))
                .body("find { it.key == 'headwear_bucket_hat_denim' }.placement.height", equalTo(0));
    }

    @Test
    void cosmetics_logoShirtBlackSneakersAndNosePlacements() {
        given().auth().oauth2(token).when().get(COSMETICS)
                .then().statusCode(200)
                .body("find { it.key == 'outfit_tshirt_logo_blue_jeans' }.unlocked", equalTo(true))
                .body("find { it.key == 'shoes_trainer_black' }.unlocked", equalTo(true))
                .body("find { it.key == 'nose_hook' }.placement.size", equalTo(81))
                .body("find { it.key == 'nose_u' }.placement.height", equalTo(-4))
                .body("find { it.key == 'nose_u' }.placement.size", equalTo(65));
    }

    @Test
    void cosmetics_outfitsOfTheDesignTeamWithOnePartPerColor() {
        given().auth().oauth2(token).when().get(COSMETICS)
                .then().statusCode(200)
                .body("findAll { it.category == 'OUTFIT' && it.unlockType == 'STARTER' }.key", equalTo(List.of(
                        "outfit_tshirt_blue_jeans", "outfit_tshirt_light_blue_jeans", "outfit_tshirt_grey_jeans",
                        "outfit_tshirt_black_jeans", "outfit_tshirt_logo_blue_jeans",
                        "outfit_dress_red", "outfit_dress_black", "outfit_dress_blue",
                        "outfit_dress_pink", "outfit_sweater_blue_jeans", "outfit_sweater_light_blue_jeans",
                        "outfit_sweater_grey_jeans", "outfit_sweater_black_jeans", "outfit_suit_navy",
                        "outfit_suit_white", "outfit_suit_black", "outfit_bee")))
                .body("findAll { it.category == 'OUTFIT' && it.unlockType == 'STARTER' }.unlocked",
                        everyItem(equalTo(true)))
                .body("find { it.key == 'outfit_hoodie' }", nullValue());
    }

    @Test
    void cosmetics_shoesOfTheDesignTeamWithOnePartPerColor() {
        given().auth().oauth2(token).when().get(COSMETICS)
                .then().statusCode(200)
                .body("findAll { it.category == 'SHOES' }.key", equalTo(List.of(
                        "shoes_trainer_white", "shoes_trainer_black",
                        "shoes_canvas_black", "shoes_boot_wheat", "shoes_boot_black",
                        "shoes_loafer_brown", "shoes_loafer_black", "shoes_slip_on_checker_black",
                        "shoes_slip_on_checker_pink", "shoes_slip_on_black", "shoes_slip_on_white", "shoes_fluffy")))
                .body("findAll { it.category == 'SHOES' }.unlocked", everyItem(equalTo(true)))
                .body("find { it.key == 'shoes_red_sneaker' }", nullValue())
                .body("find { it.key == 'shoes_high_top_red' }", nullValue())
                .body("find { it.key == 'shoes_runner_blue' }", nullValue());
    }

    @Test
    void put_withoutColors_returnsBadRequest() {
        as(token).contentType(ContentType.JSON).body(Map.of(PARTS, starterParts()))
                .when().put(AVATAR).then().statusCode(400);
        assertEquals(0, xp());
    }

    @Test
    void put_unknownColor_returnsBadRequest() {
        Map<String, Object> body = Map.of(PARTS, starterParts(), SKIN_TONE, "SKIN_7", HAIR_COLOR, TEAL,
                EYE_COLOR, LIGHT_BLUE);

        as(token).contentType(ContentType.JSON).body(body).when().put(AVATAR).then().statusCode(400);
    }

    @Test
    void put_withoutEyeColor_returnsBadRequest() {
        Map<String, Object> body = Map.of(PARTS, starterParts(), SKIN_TONE, SKIN_4, HAIR_COLOR, TEAL);

        as(token).contentType(ContentType.JSON).body(body).when().put(AVATAR).then().statusCode(400)
                .body("fields.message", hasItem("Bitte wähle eine Augenfarbe."));
    }

    @Test
    void put_otherColors_keepsPartsAndChangesOnlyColors() {
        put(starterParts()).statusCode(200);
        Map<String, Object> body = Map.of(PARTS, starterParts(), SKIN_TONE, "SKIN_1", HAIR_COLOR, "PINK",
                EYE_COLOR, "RED");

        as(token).contentType(ContentType.JSON).body(body).when().put(AVATAR).then().statusCode(200)
                .body(SKIN_TONE, equalTo("SKIN_1"))
                .body(HAIR_COLOR, equalTo("PINK"))
                .body(EYE_COLOR, equalTo("RED"))
                .body(PARTS + "." + HAIR, equalTo(SHAGGY));
    }

    @Test
    void put_hairBack_isNoLongerAvailable() {
        Map<String, String> parts = starterParts();
        parts.put(HAIR, MEDIUM);
        parts.put(HAIR_BACK, LONG_BACK);

        put(parts).statusCode(400).body(MESSAGE, equalTo("Dieses Teil ist noch nicht freigeschaltet."));
    }

    @Test
    void put_withoutHairstyle_savesBaldAvatarWithHairColor() {
        Map<String, String> parts = starterParts();
        parts.remove(HAIR);
        Map<String, Object> body = Map.of(PARTS, parts, SKIN_TONE, "SKIN_2", HAIR_COLOR, "BLOND",
                EYE_COLOR, "DARK_BROWN");

        as(token).contentType(ContentType.JSON).body(body).when().put(AVATAR).then().statusCode(200)
                .body(PARTS + "." + HAIR, nullValue())
                .body(HAIR_COLOR, equalTo("BLOND"));
    }

    @Test
    void put_partInWrongCategory_returnsBadRequest() {
        Map<String, String> parts = starterParts();
        parts.put(HAIR, YETI_BALL);

        put(parts).statusCode(400).body(MESSAGE, equalTo("Dieses Teil passt nicht in diese Kategorie."));
    }

    @Test
    void put_lockedPart_returnsBadRequest() {
        Map<String, String> parts = starterParts();
        parts.put(HAIR, POPCORN_BUN);

        put(parts).statusCode(400).body(MESSAGE, equalTo(LOCKED));
    }

    @Test
    void cosmetics_newAccount_showsStarterSetUnlockedAndRewardsLocked() {
        List<Map<String, Object>> list = as(token).when().get(COSMETICS)
                .then().statusCode(200).body("$", hasSize(150))
                .extract().path("$");

        long unlocked = list.stream().filter(cosmetic -> Boolean.TRUE.equals(cosmetic.get("unlocked"))).count();
        assertEquals(144, unlocked);
    }

    @Test
    void cosmetics_rewardWithoutMilestone_isListedAsLocked() {
        as(token).when().get(COSMETICS)
                .then().statusCode(200)
                .body("milestone.findAll { it != null }", hasSize(0))
                .body("find { it.key == 'hair_popcorn_bun' }.unlockType", equalTo("MILESTONE"))
                .body("find { it.key == 'hair_popcorn_bun' }.unlocked", equalTo(false))
                .body("find { it.key == 'body_base' }.imageUrl", nullValue());
    }

    @Test
    void put_rewardWithoutMilestoneAfterWatching_isStillLocked() {
        as(token).contentType(ContentType.JSON).body(Map.of("tmdbId", TmdbWireMock.MOVIE_ID, "status", "WATCHED"))
                .when().post("/api/me/entries").then().statusCode(201);
        Map<String, String> parts = starterParts();
        parts.put(HAIR, POPCORN_BUN);

        put(parts).statusCode(400).body(MESSAGE, equalTo(LOCKED));
    }

    @Test
    void save_afterAccountDeleted_returnsUnauthorized() {
        TestAccounts.deleteAccount(token);

        put(starterParts()).statusCode(401).body(MESSAGE, equalTo(LOGIN_REQUIRED));
    }

    private Map<String, String> starterParts() {
        Map<String, String> parts = new HashMap<>();
        parts.put("BACKGROUND", GRID_STUDIO);
        parts.put("BODY", BODY);
        parts.put("FACE", "eyes_wide");
        parts.put("MOUTH", "mouth_smile");
        parts.put("OUTFIT", "outfit_sweater_blue_jeans");
        parts.put(HAIR, SHAGGY);
        parts.put(PET, YETI_BALL);
        return parts;
    }

    private static String face(String setting) {
        return FACE + "." + setting;
    }

    private ValidatableResponse putWithFace(Map<String, Integer> face) {
        Map<String, Object> body = Map.of(PARTS, starterParts(), SKIN_TONE, SKIN_4, HAIR_COLOR, TEAL,
                EYE_COLOR, LIGHT_BLUE, FACE, face);
        return as(token).contentType(ContentType.JSON).body(body).when().put(AVATAR).then();
    }

    private ValidatableResponse put(Map<String, String> parts) {
        Map<String, Object> body = Map.of(PARTS, parts, SKIN_TONE, SKIN_4, HAIR_COLOR, TEAL, EYE_COLOR, LIGHT_BLUE);
        return as(token).contentType(ContentType.JSON).body(body).when().put(AVATAR).then();
    }

    private int xp() {
        return as(token).when().get(PROGRESS).then().statusCode(200).extract().path("xp");
    }

    private static RequestSpecification as(String token) {
        return given().auth().oauth2(token);
    }
}
