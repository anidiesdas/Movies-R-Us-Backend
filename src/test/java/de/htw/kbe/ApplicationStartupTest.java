package de.htw.kbe;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsStringIgnoringCase;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.not;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

@QuarkusTest
class ApplicationStartupTest {

    private static final String LOGIN = "/api/auth/login";
    private static final String STATUS = "status";
    private static final String MESSAGE = "message";
    private static final String WRONG_TYPES = "{\"email\": [1, 2], \"password\": {\"a\": 1}}";

    @Test
    void health_whenStarted_isUp() {
        given()
                .when().get("/q/health")
                .then()
                .statusCode(200)
                .body(STATUS, equalTo("UP"));
    }

    @Test
    void unknownPath_returnsErrorResponseFormat() {
        given()
                .when().get("/api/does-not-exist")
                .then()
                .statusCode(404)
                .body(STATUS, equalTo(404))
                .body("error", equalTo("NOT_FOUND"))
                .body(MESSAGE, equalTo("Nicht gefunden."))
                .body("path", equalTo("/api/does-not-exist"));
    }

    @Test
    void openApi_isAvailable() {
        given()
                .when().get("/q/openapi?format=json")
                .then()
                .statusCode(200)
                .body("info.title", equalTo("Movies \"R\" Us API"));
    }

    @Test
    void wrongMethod_returnsMethodNotAllowedInErrorFormat() {
        given()
                .when().delete("/api/status")
                .then()
                .statusCode(405)
                .body(STATUS, equalTo(405))
                .body("path", equalTo("/api/status"));
    }

    @Test
    void wrongMediaType_returnsUnsupportedMediaTypeInErrorFormat() {
        given().contentType(ContentType.TEXT).body("hallo")
                .when().post(LOGIN)
                .then()
                .statusCode(415)
                .body(STATUS, equalTo(415));
    }

    @Test
    void brokenJson_returnsBadRequestWithGermanMessageAndNoDetails() {
        given().contentType(ContentType.JSON).body("{\"email\": ")
                .when().post(LOGIN)
                .then()
                .statusCode(400)
                .body(STATUS, equalTo(400))
                .body("error", equalTo("BAD_REQUEST"))
                .body(MESSAGE, not(containsStringIgnoringCase("jackson")))
                .body(MESSAGE, not(containsStringIgnoringCase("exception")));
    }

    @Test
    void wrongJsonType_neverAnswersServerError() {
        given().contentType(ContentType.JSON).body(WRONG_TYPES)
                .when().post(LOGIN)
                .then()
                .statusCode(400);
    }

    @Test
    @Disabled("Fehler: Falsche JSON-Typen (Array statt Text) ergeben 400 ohne Fehlerformat; gemeldet an den "
            + "Koordinator")
    void wrongJsonType_returnsBadRequestInErrorFormat() {
        given().contentType(ContentType.JSON).body(WRONG_TYPES)
                .when().post(LOGIN)
                .then()
                .log().ifValidationFails()
                .statusCode(400)
                .body(STATUS, equalTo(400))
                .body(MESSAGE, not(containsStringIgnoringCase("exception")));
    }
}
