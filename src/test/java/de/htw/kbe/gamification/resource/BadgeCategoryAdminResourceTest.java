package de.htw.kbe.gamification.resource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;

import de.htw.kbe.support.AdminAccount;
import de.htw.kbe.support.TestAccounts;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import io.restassured.response.ValidatableResponse;
import io.restassured.specification.RequestSpecification;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Jeder Test räumt seine Kategorien wieder weg, damit andere Tests die ursprünglichen sehen. */
@QuarkusTest
class BadgeCategoryAdminResourceTest {

    private static final String CATEGORIES = "/api/admin/badge-categories";
    private static final String ONE = CATEGORIES + "/{key}";
    private static final String KEY = "key";
    private static final String NAME_DE = "nameDe";
    private static final String NAME_EN = "nameEn";
    private static final String MESSAGE = "message";
    private static final String SERIES = "SERIES";
    private static final String SAGAS = "Sagas";
    private static final String NEW_KEY = "CULT_CLASSICS";

    private String admin;

    @BeforeEach
    void setUp() {
        admin = AdminAccount.accessToken();
    }

    @Test
    void list_seededCategories_countMilestones() {
        as(admin).when().get(CATEGORIES)
                .then().statusCode(200)
                .body("[0].key", equalTo("PROGRESS"))
                .body("find { it.key == 'SERIES' }.nameEn", equalTo("Movie series"))
                .body("find { it.key == 'SERIES' }.milestones", greaterThan(0));
    }

    @Test
    void create_newCategory_getsKeyFromNameAndStandsAtTheEnd() {
        create("Kultklassiker", " Cult classics! ").statusCode(201)
                .header("Location", endsWith(CATEGORIES + "/CULT_CLASSICS"))
                .body(KEY, equalTo(NEW_KEY))
                .body(NAME_EN, equalTo("Cult classics!"))
                .body("milestones", equalTo(0));
        try {
            List<String> keys = keys();
            assertEquals(NEW_KEY, keys.get(keys.size() - 1));
            create("KULTKLASSIKER", "Other").statusCode(409)
                    .body(MESSAGE, equalTo("Diese Kategorie gibt es schon."));
            create("Kult 2", "Cult classics").statusCode(201).body(KEY, equalTo("CULT_CLASSICS_2"));
            delete("CULT_CLASSICS_2").statusCode(204);
        } finally {
            delete(NEW_KEY).statusCode(204);
        }
        as(admin).when().get(CATEGORIES).then().body("find { it.key == 'CULT_CLASSICS' }", nullValue());
    }

    @Test
    void create_nameWithoutLetters_getsFallbackKey() {
        create("映画", "映画").statusCode(201).body(KEY, equalTo("CATEGORY"));
        delete("CATEGORY").statusCode(204);
    }

    @Test
    void create_missingNameOrHidden_isRejected() {
        create(" ", "Empty").statusCode(400);
        create("versteckt", "Secret").statusCode(400)
                .body(MESSAGE, equalTo("Versteckte Abzeichen bilden von selbst eine eigene Kategorie."));
    }

    @Test
    void update_renamesButKeepsKey() {
        try {
            update(SERIES, SAGAS, SAGAS).statusCode(200).body(KEY, equalTo(SERIES)).body(NAME_DE, equalTo(SAGAS));
            as(TestAccounts.accessToken()).when().get("/api/me/badges/categories")
                    .then().statusCode(200).body("categories.find { it.key == 'SERIES' }.nameDe", equalTo(SAGAS));
        } finally {
            update(SERIES, "Filmreihen", "Movie series").statusCode(200);
        }
        update(SERIES, "Genres", "Genres").statusCode(409);
        update("GIBT_ES_NICHT", "Neu", "New").statusCode(404);
    }

    @Test
    void delete_categoryWithMilestones_returnsConflict() {
        delete(SERIES).statusCode(409).body(MESSAGE,
                equalTo("In dieser Kategorie sind noch Meilensteine. Verschiebe sie zuerst."));
    }

    @Test
    void reorder_allKeys_changesOrder() {
        List<String> original = keys();
        List<String> reversed = new ArrayList<>(original);
        Collections.reverse(reversed);
        try {
            assertEquals(reversed, reorder(reversed).statusCode(200).extract().path(KEY));
        } finally {
            reorder(original).statusCode(200);
        }
        reorder(List.of(SERIES)).statusCode(400);
    }

    @Test
    void anyRequest_withoutAdminToken_isRejected() {
        given().when().get(CATEGORIES).then().statusCode(401);
        as(TestAccounts.accessToken()).when().get(CATEGORIES).then().statusCode(403);
    }

    private List<String> keys() {
        return as(admin).when().get(CATEGORIES).then().extract().path(KEY);
    }

    private ValidatableResponse create(String nameDe, String nameEn) {
        return as(admin).contentType(ContentType.JSON).body(Map.of(NAME_DE, nameDe, NAME_EN, nameEn))
                .when().post(CATEGORIES).then();
    }

    private ValidatableResponse update(String key, String nameDe, String nameEn) {
        return as(admin).contentType(ContentType.JSON).body(Map.of(NAME_DE, nameDe, NAME_EN, nameEn))
                .when().put(ONE, key).then();
    }

    private ValidatableResponse delete(String key) {
        return as(admin).when().delete(ONE, key).then();
    }

    private ValidatableResponse reorder(List<String> keys) {
        return as(admin).contentType(ContentType.JSON).body(Map.of("keys", keys))
                .when().put(CATEGORIES + "/order").then();
    }

    private static RequestSpecification as(String token) {
        return given().auth().oauth2(token);
    }
}
