package de.htw.kbe.support;

import static io.restassured.RestAssured.given;

import io.restassured.http.ContentType;
import io.restassured.response.ExtractableResponse;
import io.restassured.response.Response;
import java.util.HashMap;
import java.util.List;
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

    /** Vorname aller Testkonten. */
    public static final String FIRST_NAME = "Ani";

    /** Nachname aller Testkonten. */
    public static final String LAST_NAME = "Kino";

    /** Geburtsdatum aller Testkonten. */
    public static final String BIRTH_DATE = "2002-05-17";

    /**
     * Alle Felder einer Registrierung; die Map ist veränderbar, damit Tests einzelne Felder ersetzen können.
     *
     * @param email    E-Mail-Adresse
     * @param username Nutzername
     * @return Felder der Registrierung
     */
    public static Map<String, Object> registration(String email, String username) {
        Map<String, Object> body = new HashMap<>();
        body.put("email", email);
        body.put("password", PASSWORD);
        body.put("username", username);
        body.put("firstName", FIRST_NAME);
        body.put("lastName", LAST_NAME);
        body.put("birthDate", BIRTH_DATE);
        return body;
    }

    /**
     * Alle Felder für {@code PUT /api/me}; die Map ist veränderbar, damit Tests einzelne Felder ersetzen können.
     *
     * @param username          Nutzername
     * @param country           Land
     * @param streamingServices Streamingdienste
     * @return Felder des Profils
     */
    public static Map<String, Object> profile(String username, String country, List<Integer> streamingServices) {
        Map<String, Object> body = new HashMap<>();
        body.put("username", username);
        body.put("country", country);
        body.put("streamingServices", streamingServices);
        body.put("firstName", FIRST_NAME);
        body.put("lastName", LAST_NAME);
        body.put("birthDate", BIRTH_DATE);
        return body;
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
                .body(registration(email, uniqueUsername()))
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
