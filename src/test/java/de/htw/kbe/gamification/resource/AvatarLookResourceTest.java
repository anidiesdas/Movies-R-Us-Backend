package de.htw.kbe.gamification.resource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;

import de.htw.kbe.support.TestAccounts;
import de.htw.kbe.support.TmdbWireMock;
import io.quarkus.test.common.TestResourceScope;
import io.quarkus.test.common.WithTestResource;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import io.restassured.response.ValidatableResponse;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@QuarkusTest
@WithTestResource(value = TmdbWireMock.class, scope = TestResourceScope.GLOBAL)
class AvatarLookResourceTest {

    private static final String LOOKS = "/api/me/avatar/looks";
    private static final String NAME = "name";
    private static final String PARTS = "parts";
    private static final String HAIR_COLOR = "hairColor";
    private static final String MESSAGE = "message";
    private static final String HAIR_FRONT = "HAIR_FRONT";
    private static final String HAIR_BACK = "HAIR_BACK";
    private static final String OUTFIT = "OUTFIT";
    private static final String SHOES = "SHOES";
    private static final String MEDIUM = "hair_medium";
    private static final String DRESS = "outfit_dress_red";
    private static final String CHESTNUT = "CHESTNUT";
    private static final String CINEMA_NIGHT = "Kinoabend";
    private static final String ID = "id";

    private String token;

    @BeforeEach
    void setUp() {
        token = TestAccounts.accessToken();
    }

    @Test
    void looks_withoutToken_returnsUnauthorized() {
        given().when().get(LOOKS).then().statusCode(401);
    }

    @Test
    void create_withoutToken_returnsUnauthorized() {
        Map<String, Object> body = Map.of(NAME, CINEMA_NIGHT, PARTS, look(), HAIR_COLOR, CHESTNUT);

        given().contentType(ContentType.JSON).body(body).when().post(LOOKS).then().statusCode(401);
    }

    @Test
    void delete_withoutToken_returnsUnauthorized() {
        int id = post(CINEMA_NIGHT, look()).statusCode(201).extract().path(ID);

        given().when().delete(LOOKS + "/" + id).then().statusCode(401);

        given().auth().oauth2(token).when().get(LOOKS).then().statusCode(200).body("", hasSize(1));
    }

    @Test
    void create_nameWithThirtyCharacters_isAllowed() {
        String name = "x".repeat(30);

        post(name, look()).statusCode(201).body(NAME, equalTo(name));
    }

    @Test
    void create_savesLookAndListsNewestFirst() {
        post("  " + CINEMA_NIGHT + "  ", look()).statusCode(201)
                .header("Location", containsString(LOOKS + "/"))
                .body(NAME, equalTo(CINEMA_NIGHT))
                .body(PARTS + "." + OUTFIT, equalTo(DRESS))
                .body(PARTS + "." + SHOES, equalTo("shoes_canvas_black"))
                .body(HAIR_COLOR, equalTo(CHESTNUT));
        Map<String, String> second = look();
        second.put(OUTFIT, "outfit_suit_navy");
        post("Hochzeit", second).statusCode(201);

        given().auth().oauth2(token).when().get(LOOKS).then().statusCode(200)
                .body("", hasSize(2))
                .body("[0]." + NAME, equalTo("Hochzeit"))
                .body("[1]." + NAME, equalTo(CINEMA_NIGHT));
    }

    @Test
    void create_withBodyOrBackground_returnsBadRequest() {
        Map<String, String> parts = look();
        parts.put("BODY", "body_base");

        post(CINEMA_NIGHT, parts).statusCode(400)
                .body(MESSAGE, equalTo("Zu einem Outfit gehören nur Haare, Kleidung, Schuhe und Zubehör."));
    }

    @Test
    void create_withoutOutfit_returnsBadRequest() {
        Map<String, String> parts = look();
        parts.remove(OUTFIT);

        post(CINEMA_NIGHT, parts).statusCode(400)
                .body(MESSAGE, equalTo("Ein Outfit braucht Kleidung."));
    }

    @Test
    void create_withLockedPart_returnsBadRequest() {
        Map<String, String> parts = look();
        parts.put(HAIR_FRONT, "hair_popcorn_bun");

        post(CINEMA_NIGHT, parts).statusCode(400)
                .body(MESSAGE, equalTo("Dieses Teil ist noch nicht freigeschaltet."));
    }

    @Test
    void create_withHairBack_returnsBadRequest() {
        Map<String, String> parts = look();
        parts.put(HAIR_BACK, "hair_back_long");

        post(CINEMA_NIGHT, parts).statusCode(400)
                .body(MESSAGE, equalTo("Dieses Teil ist noch nicht freigeschaltet."));
    }

    @Test
    void create_withoutHairstyle_isAllowed() {
        Map<String, String> parts = look();
        parts.remove(HAIR_FRONT);

        post(CINEMA_NIGHT, parts).statusCode(201).body(PARTS + "." + HAIR_FRONT, nullValue());
    }

    @Test
    void create_withoutNameOrTooLong_returnsBadRequest() {
        post(" ", look()).statusCode(400);
        post("x".repeat(31), look()).statusCode(400);
    }

    @Test
    void create_moreThanTwenty_returnsConflict() {
        for (int i = 0; i < 20; i++) {
            post(CINEMA_NIGHT + i, look()).statusCode(201);
        }

        post(CINEMA_NIGHT, look()).statusCode(409)
                .body(MESSAGE, equalTo("Du kannst höchstens 20 Outfits speichern."));
    }

    @Test
    void delete_ownLook_removesItAndForeignLookIsNotFound() {
        int id = post(CINEMA_NIGHT, look()).statusCode(201).extract().path(ID);
        String other = TestAccounts.accessToken();

        given().auth().oauth2(other).when().delete(LOOKS + "/" + id).then().statusCode(404)
                .body(MESSAGE, equalTo("Dieses Outfit gibt es nicht."));
        given().auth().oauth2(token).when().delete(LOOKS + "/" + id).then().statusCode(204);
        given().auth().oauth2(token).when().get(LOOKS).then().statusCode(200).body("", hasSize(0));
    }

    private static Map<String, String> look() {
        Map<String, String> parts = new HashMap<>();
        parts.put(HAIR_FRONT, MEDIUM);
        parts.put(OUTFIT, DRESS);
        parts.put(SHOES, "shoes_canvas_black");
        return parts;
    }

    private ValidatableResponse post(String name, Map<String, String> parts) {
        Map<String, Object> body = Map.of(NAME, name, PARTS, parts, HAIR_COLOR, CHESTNUT);
        return given().auth().oauth2(token).contentType(ContentType.JSON).body(body).when().post(LOOKS).then();
    }
}
