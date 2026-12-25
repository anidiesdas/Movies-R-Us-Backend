package de.htw.kbe.support;

import static io.restassured.RestAssured.given;

import io.restassured.http.ContentType;
import java.util.Map;

/**
 * Zugang zur Verwaltung im Testprofil ({@code %test.moviesrus.admin.*} in {@code application.properties}).
 * Das Passwort gilt nur für Tests.
 */
public final class AdminAccount {

    /** E-Mail-Adresse des Test-Zugangs. */
    public static final String EMAIL = "admin@example.org";
    /** Passwort des Test-Zugangs. */
    public static final String PASSWORD = "admin-nur-fuer-tests-123";

    private AdminAccount() {
    }

    /**
     * Meldet zur Verwaltung an.
     *
     * @return JWT mit der Rolle {@code admin}
     */
    public static String accessToken() {
        return given().contentType(ContentType.JSON)
                .body(Map.of("email", EMAIL, "password", PASSWORD))
                .when().post("/api/admin/auth/login")
                .then().statusCode(200).extract().path("accessToken");
    }
}
