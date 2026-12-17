package de.htw.kbe.catalog.client;

import de.htw.kbe.common.config.MoviesRusConfig;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.client.ClientRequestContext;
import jakarta.ws.rs.client.ClientRequestFilter;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.UriBuilder;

/**
 * Meldet jede Anfrage bei TMDB an.
 *
 * <p>TMDB kennt zwei Arten von Zugangsdaten: das Lesezugriffs-Token (v4, ein JWT mit Punkten) geht als
 * Bearer-Header, der kurze API-Schlüssel (v3) als Query-Parameter {@code api_key}. So funktioniert
 * jeder vorhandene Schlüssel in {@code TMDB_API_TOKEN}.
 */
@ApplicationScoped
public class TmdbAuthFilter implements ClientRequestFilter {

    private final MoviesRusConfig config;

    /**
     * Erstellt den Filter; Quarkus übergibt die Konfiguration.
     *
     * @param config Einstellungen mit dem TMDB-Token
     */
    public TmdbAuthFilter(MoviesRusConfig config) {
        this.config = config;
    }

    @Override
    public void filter(ClientRequestContext request) {
        String token = config.tmdb().apiToken().map(String::trim).orElse("");
        if (token.isEmpty()) {
            return;
        }
        if (isReadAccessToken(token)) {
            request.getHeaders().putSingle(HttpHeaders.AUTHORIZATION, "Bearer " + token);
        } else {
            request.setUri(UriBuilder.fromUri(request.getUri()).queryParam("api_key", token).build());
        }
    }

    /**
     * Prüft, ob es sich um ein Lesezugriffs-Token (v4) handelt.
     *
     * @param token Zugangsdaten
     * @return {@code true} für ein JWT, {@code false} für einen API-Schlüssel (v3)
     */
    static boolean isReadAccessToken(String token) {
        return token.chars().filter(c -> c == '.').count() == 2;
    }
}
