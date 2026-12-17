package de.htw.kbe.common;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

@QuarkusTest
class StatusResourceTest {

    @Test
    void status_withoutLogin_returnsNameAndVersion() {
        given()
                .when().get("/api/status")
                .then()
                .statusCode(200)
                .body("name", equalTo("Movies \"R\" Us"))
                .body("version", notNullValue())
                .body("time", notNullValue());
    }

    @Test
    void status_fromAllowedOrigin_sendsCorsHeader() {
        given()
                .header("Origin", "http://localhost:5173")
                .when().get("/api/status")
                .then()
                .statusCode(200)
                .header("Access-Control-Allow-Origin", "http://localhost:5173");
    }
}
