package de.htw.kbe.support;

import io.restassured.response.ExtractableResponse;
import io.restassured.response.Response;

/**
 * Ein neu registriertes Testkonto mit Token, Nutzername und ID.
 *
 * @param token    Zugangs-Token
 * @param username Nutzername
 * @param id       Nutzer-ID
 */
public record TestPerson(String token, String username, long id) {

    /**
     * Registriert ein neues Konto.
     *
     * @return Testkonto
     */
    public static TestPerson create() {
        ExtractableResponse<Response> account = TestAccounts.register();
        return new TestPerson(account.path("accessToken"), account.path("user.username"),
                ((Number) account.path("user.id")).longValue());
    }
}
