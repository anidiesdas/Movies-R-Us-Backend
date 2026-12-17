package de.htw.kbe;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

@QuarkusTest
class ApplicationStartupTest {

    @Test
    void health_whenStarted_isUp() {
        given()
                .when().get("/q/health")
                .then()
                .statusCode(200)
                .body("status", equalTo("UP"));
    }

    @Test
    void unknownPath_returnsErrorResponseFormat() {
        given()
                .when().get("/api/does-not-exist")
                .then()
                .statusCode(404)
                .body("status", equalTo(404))
                .body("error", equalTo("NOT_FOUND"))
                .body("message", equalTo("Nicht gefunden."))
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
}
