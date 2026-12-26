package de.htw.kbe.support;

import static io.restassured.RestAssured.given;

import io.restassured.http.ContentType;
import io.restassured.response.ExtractableResponse;
import io.restassured.response.Response;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Legt in {@code @QuarkusTest}s Konten über die echte API an.
 */
public final class TestAccounts {

    /** Passwort aller Testkonten. */
    public static final String PASSWORD = "geheim-genug-123";

    private static final AtomicInteger COUNTER = new AtomicInteger();

    private TestAccounts() {
    }

    /**
     * Eine noch nicht vergebene E-Mail-Adresse.
     *
     * @return E-Mail-Adresse
     */
    public static String uniqueEmail() {
        return "test" + System.nanoTime() + "-" + COUNTER.incrementAndGet() + "@example.org";
    }

    /**
     * Ein noch nicht vergebener Nutzername.
     *
     * @return Nutzername
     */
    public static String uniqueUsername() {
        return "test_" + System.nanoTime() + "_" + COUNTER.incrementAndGet();
    }

    /**
     * Registriert ein neues Konto.
     *
     * @return Antwort mit Tokens und Profil
     */
    public static ExtractableResponse<Response> register() {
        return register(uniqueEmail());
    }

    /**
     * Registriert ein neues Konto mit der angegebenen E-Mail-Adresse.
     *
     * @param email E-Mail-Adresse
     * @return Antwort mit Tokens und Profil
     */
    public static ExtractableResponse<Response> register(String email) {
        return given().contentType(ContentType.JSON)
                .body(Map.of("email", email, "password", PASSWORD, "username", uniqueUsername()))
                .when().post("/api/auth/register")
                .then().statusCode(201).extract();
    }

    /**
     * Registriert ein neues Konto und gibt nur das Zugangs-Token zurück.
     *
     * @return Zugangs-Token
     */
    public static String accessToken() {
        return register().path("accessToken");
    }

    /**
     * Löscht das Konto zum Zugangs-Token; das Token selbst bleibt bis zu seinem Ablauf gültig.
     *
     * @param accessToken Zugangs-Token des Kontos
     */
    public static void deleteAccount(String accessToken) {
        given().header("Authorization", "Bearer " + accessToken).contentType(ContentType.JSON)
                .body(Map.of("password", PASSWORD))
                .when().delete("/api/me")
                .then().statusCode(204);
    }
}
