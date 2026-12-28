package de.htw.kbe.common;

import io.quarkus.security.AuthenticationFailedException;
import io.quarkus.security.ForbiddenException;
import io.quarkus.security.UnauthorizedException;
import jakarta.persistence.OptimisticLockException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import java.util.Comparator;
import java.util.List;
import org.hibernate.PessimisticLockException;
import org.hibernate.StaleStateException;
import org.hibernate.exception.DataException;
import org.hibernate.exception.LockAcquisitionException;
import org.jboss.logging.Logger;
import org.jboss.resteasy.reactive.server.ServerExceptionMapper;

/**
 * Wandelt alle Ausnahmen in das einheitliche {@link ErrorResponse}-Format um.
 */
public class ExceptionMappers {

    private static final Logger LOG = Logger.getLogger(ExceptionMappers.class);

    /** So viele Ursachen einer Ausnahme werden höchstens durchsucht. */
    private static final int MAX_CAUSES = 10;

    /**
     * Fachliche Fehler aus den Services.
     *
     * @param exception der Fehler
     * @param uriInfo   Informationen zur Anfrage
     * @return Antwort mit dem Status des Fehlers
     */
    @ServerExceptionMapper
    public Response mapApiException(ApiException exception, UriInfo uriInfo) {
        Response.Status status = exception.getStatus();
        if (exception.getCause() != null) {
            LOG.warnf(exception.getCause(), "%s on %s", status.name(), uriInfo.getPath());
        }
        return build(status.getStatusCode(), ErrorResponse.of(status.getStatusCode(), status.name(),
                exception.getMessage(), uriInfo.getPath()));
    }

    /**
     * Fehlendes oder ungültiges JWT bei geschützten Endpunkten.
     *
     * @param exception der Fehler
     * @param uriInfo   Informationen zur Anfrage
     * @return Antwort {@code 401}
     */
    @ServerExceptionMapper({UnauthorizedException.class, AuthenticationFailedException.class})
    public Response mapUnauthorized(RuntimeException exception, UriInfo uriInfo) {
        return mapStatus(Response.Status.UNAUTHORIZED, uriInfo);
    }

    /**
     * Angemeldet, aber ohne die nötige Rolle.
     *
     * @param exception der Fehler
     * @param uriInfo   Informationen zur Anfrage
     * @return Antwort {@code 403}
     */
    @ServerExceptionMapper
    public Response mapForbidden(ForbiddenException exception, UriInfo uriInfo) {
        return mapStatus(Response.Status.FORBIDDEN, uriInfo);
    }

    /**
     * Ungültige Eingaben aus der Bean Validation.
     *
     * @param exception der Fehler mit allen verletzten Regeln
     * @param uriInfo   Informationen zur Anfrage
     * @return Antwort {@code 400} mit den betroffenen Feldern
     */
    @ServerExceptionMapper
    public Response mapValidation(ConstraintViolationException exception, UriInfo uriInfo) {
        List<ErrorResponse.FieldError> fields = exception.getConstraintViolations().stream()
                .map(ExceptionMappers::toFieldError)
                .sorted(Comparator.comparing(ErrorResponse.FieldError::field))
                .toList();
        ErrorResponse body = new ErrorResponse(Response.Status.BAD_REQUEST.getStatusCode(),
                Response.Status.BAD_REQUEST.name(), "Die Eingabe ist ungültig.", uriInfo.getPath(), fields);
        return build(Response.Status.BAD_REQUEST.getStatusCode(), body);
    }

    /**
     * Standardfehler von JAX-RS, z. B. {@code 404} für unbekannte Pfade oder {@code 401}.
     *
     * @param exception der Fehler
     * @param uriInfo   Informationen zur Anfrage
     * @return Antwort mit dem ursprünglichen Status
     */
    @ServerExceptionMapper
    public Response mapWebApplication(WebApplicationException exception, UriInfo uriInfo) {
        int code = exception.getResponse().getStatus();
        Response.Status status = Response.Status.fromStatusCode(code);
        String error = status != null ? status.name() : String.valueOf(code);
        return build(code, ErrorResponse.of(code, error, messageFor(code), uriInfo.getPath()));
    }

    /**
     * Alle übrigen Fehler. Lehnt die Datenbank eine Änderung ab, weil eine andere Anfrage schneller war, ist
     * das ein Konflikt ({@code 409}); nicht speicherbare Zeichen sind eine ungültige Eingabe ({@code 400}).
     * Alles andere ist unerwartet: Details landen nur im Log, nie in der Antwort.
     *
     * @param exception der Fehler
     * @param uriInfo   Informationen zur Anfrage
     * @return Antwort {@code 400}, {@code 409} oder {@code 500}
     */
    @ServerExceptionMapper
    public Response mapUnexpected(Exception exception, UriInfo uriInfo) {
        Response.Status status = databaseStatus(exception);
        if (status != null) {
            LOG.infof("%s on %s: %s", status.name(), uriInfo.getPath(), exception.getClass().getSimpleName());
            return mapStatus(status, uriInfo);
        }
        LOG.errorf(exception, "Unexpected error on %s", uriInfo.getPath());
        int code = Response.Status.INTERNAL_SERVER_ERROR.getStatusCode();
        return build(code, ErrorResponse.of(code, Response.Status.INTERNAL_SERVER_ERROR.name(),
                "Ein unerwarteter Fehler ist aufgetreten.", uriInfo.getPath()));
    }

    private static Response.Status databaseStatus(Throwable exception) {
        Throwable cause = exception;
        for (int depth = 0; cause != null && depth < MAX_CAUSES; depth++) {
            if (cause instanceof org.hibernate.exception.ConstraintViolationException
                    || cause instanceof OptimisticLockException || cause instanceof StaleStateException
                    || cause instanceof LockAcquisitionException || cause instanceof PessimisticLockException) {
                return Response.Status.CONFLICT;
            }
            if (cause instanceof DataException) {
                return Response.Status.BAD_REQUEST;
            }
            cause = cause.getCause();
        }
        return null;
    }

    private static Response mapStatus(Response.Status status, UriInfo uriInfo) {
        int code = status.getStatusCode();
        return build(code, ErrorResponse.of(code, status.name(), messageFor(code), uriInfo.getPath()));
    }

    static String messageFor(int code) {
        return switch (code) {
            case 400 -> "Die Anfrage ist ungültig.";
            case 401 -> "Bitte melde dich an.";
            case 403 -> "Dafür fehlt dir die Berechtigung.";
            case 404 -> "Nicht gefunden.";
            case 405 -> "Diese Methode ist hier nicht erlaubt.";
            case 409 -> "Das steht im Konflikt mit vorhandenen Daten.";
            case 415 -> "Dieses Format wird nicht unterstützt.";
            case 429 -> "Zu viele Anfragen. Bitte versuche es gleich noch einmal.";
            case 501 -> "Diese Funktion ist noch nicht umgesetzt.";
            case 503 -> "Ein externer Dienst ist gerade nicht erreichbar.";
            default -> "Die Anfrage konnte nicht bearbeitet werden.";
        };
    }

    private static ErrorResponse.FieldError toFieldError(ConstraintViolation<?> violation) {
        String path = violation.getPropertyPath().toString();
        String field = path.contains(".") ? path.substring(path.lastIndexOf('.') + 1) : path;
        return new ErrorResponse.FieldError(field, violation.getMessage());
    }

    private static Response build(int status, ErrorResponse body) {
        return Response.status(status).type(MediaType.APPLICATION_JSON).entity(body).build();
    }
}
