package de.htw.kbe.common;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import jakarta.persistence.OptimisticLockException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Path;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import java.sql.SQLException;
import java.util.Set;
import org.hibernate.exception.DataException;
import org.hibernate.exception.LockAcquisitionException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ExceptionMappersTest {

    private static final String PATH = "/api/test";
    private static final String NOT_FOUND = "Nicht gefunden.";

    private final ExceptionMappers mappers = new ExceptionMappers();
    private UriInfo uriInfo;

    @BeforeEach
    void setUp() {
        uriInfo = mock(UriInfo.class);
        when(uriInfo.getPath()).thenReturn(PATH);
    }

    @Test
    void messageFor_knownStatus_returnsGermanMessage() {
        assertEquals(NOT_FOUND, ExceptionMappers.messageFor(404));
        assertEquals("Bitte melde dich an.", ExceptionMappers.messageFor(401));
        assertEquals("Ein externer Dienst ist gerade nicht erreichbar.",
                ExceptionMappers.messageFor(503));
    }

    @Test
    void messageFor_unknownStatus_returnsFallback() {
        assertEquals("Die Anfrage konnte nicht bearbeitet werden.",
                ExceptionMappers.messageFor(418));
    }

    @Test
    void mapApiException_withStatus_keepsStatusAndMessage() {
        try (Response response = mappers.mapApiException(
                    new ApiException(Response.Status.CONFLICT, "Film ist schon in der Liste."), uriInfo)) {

            ErrorResponse body = (ErrorResponse) response.getEntity();
            assertEquals(409, response.getStatus());
            assertEquals("CONFLICT", body.error());
            assertEquals("Film ist schon in der Liste.", body.message());
            assertEquals(PATH, body.path());
        }
    }

    @Test
    void mapApiException_notImplemented_returns501() {
        try (Response response = mappers.mapApiException(new NotImplementedYetException(), uriInfo)) {

            assertEquals(501, response.getStatus());
        }
    }

    @Test
    void mapValidation_withViolations_listsFieldsSorted() {
        ConstraintViolationException exception = new ConstraintViolationException(Set.of(
                violation("register.request.password", "zu kurz"),
                violation("email", "ungültig")));

        try (Response response = mappers.mapValidation(exception, uriInfo)) {

            ErrorResponse body = (ErrorResponse) response.getEntity();
            assertEquals(400, response.getStatus());
            assertEquals("email", body.fields().get(0).field());
            assertEquals("password", body.fields().get(1).field());
            assertEquals("zu kurz", body.fields().get(1).message());
        }
    }

    @Test
    void mapWebApplication_knownStatus_usesGermanMessage() {
        try (Response response = mappers.mapWebApplication(new NotFoundException(), uriInfo)) {

            ErrorResponse body = (ErrorResponse) response.getEntity();
            assertEquals(404, response.getStatus());
            assertEquals("NOT_FOUND", body.error());
            assertEquals(NOT_FOUND, body.message());
        }
    }

    @Test
    void mapWebApplication_unknownStatus_usesNumberAsError() {
        try (Response response = mappers.mapWebApplication(new WebApplicationException(499), uriInfo)) {

            ErrorResponse body = (ErrorResponse) response.getEntity();
            assertEquals(499, response.getStatus());
            assertEquals("499", body.error());
        }
    }

    @Test
    void mapUnexpected_anyException_hidesDetails() {
        try (Response response = mappers.mapUnexpected(new IllegalStateException("intern"), uriInfo)) {

            ErrorResponse body = (ErrorResponse) response.getEntity();
            assertEquals(500, response.getStatus());
            assertEquals("Ein unerwarteter Fehler ist aufgetreten.", body.message());
        }
    }

    @Test
    void mapUnexpected_databaseConflict_returns409() {
        SQLException sql = new SQLException("duplicate key");
        assertUnexpectedStatus(409, new org.hibernate.exception.ConstraintViolationException("x", sql, "unique"));
        assertUnexpectedStatus(409, new IllegalStateException(new OptimisticLockException()));
        assertUnexpectedStatus(409, new LockAcquisitionException("deadlock", sql));
    }

    @Test
    void mapUnexpected_unstorableCharacters_returns400() {
        assertUnexpectedStatus(400, new DataException("invalid byte sequence", new SQLException("0x00")));
    }

    private void assertUnexpectedStatus(int expected, Exception exception) {
        try (Response response = mappers.mapUnexpected(exception, uriInfo)) {
            assertEquals(expected, response.getStatus());
        }
    }

    @SuppressWarnings("unchecked")
    private static ConstraintViolation<Object> violation(String path, String message) {
        ConstraintViolation<Object> violation = mock(ConstraintViolation.class);
        Path propertyPath = mock(Path.class);
        when(propertyPath.toString()).thenReturn(path);
        when(violation.getPropertyPath()).thenReturn(propertyPath);
        when(violation.getMessage()).thenReturn(message);
        return violation;
    }
}
