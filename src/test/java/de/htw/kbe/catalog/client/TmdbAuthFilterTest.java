package de.htw.kbe.catalog.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import de.htw.kbe.common.config.MoviesRusConfig;
import jakarta.ws.rs.client.ClientRequestContext;
import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;
import java.net.URI;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class TmdbAuthFilterTest {

    private static final URI SEARCH = URI.create("https://api.themoviedb.org/3/search/movie?query=dune");

    private MoviesRusConfig config;
    private ClientRequestContext request;
    private MultivaluedMap<String, Object> headers;

    @BeforeEach
    void setUp() {
        config = mock(MoviesRusConfig.class, RETURNS_DEEP_STUBS);
        request = mock(ClientRequestContext.class);
        headers = new MultivaluedHashMap<>();
        when(request.getHeaders()).thenReturn(headers);
        when(request.getUri()).thenReturn(SEARCH);
    }

    @Test
    void filter_withReadAccessToken_sendsBearerHeader() {
        when(config.tmdb().apiToken()).thenReturn(Optional.of(" aaa.bbb.ccc "));

        new TmdbAuthFilter(config).filter(request);

        assertEquals("Bearer aaa.bbb.ccc", headers.getFirst("Authorization"));
        verify(request, never()).setUri(SEARCH);
    }

    @Test
    void filter_withApiKey_addsQueryParameter() {
        when(config.tmdb().apiToken()).thenReturn(Optional.of("0123456789abcdef"));
        ArgumentCaptor<URI> uri = ArgumentCaptor.forClass(URI.class);

        new TmdbAuthFilter(config).filter(request);

        verify(request).setUri(uri.capture());
        assertTrue(uri.getValue().getQuery().contains("api_key=0123456789abcdef"));
        assertTrue(uri.getValue().getQuery().contains("query=dune"));
        assertFalse(headers.containsKey("Authorization"));
    }

    @Test
    void filter_withoutToken_changesNothing() {
        when(config.tmdb().apiToken()).thenReturn(Optional.empty());

        new TmdbAuthFilter(config).filter(request);

        assertTrue(headers.isEmpty());
    }
}
