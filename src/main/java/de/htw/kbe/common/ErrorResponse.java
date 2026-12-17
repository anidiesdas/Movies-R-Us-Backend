package de.htw.kbe.common;

import java.util.List;

/**
 * Einheitliches Fehlerformat aller Endpunkte.
 *
 * @param status HTTP-Statuscode
 * @param error  Name des Status, z. B. {@code CONFLICT}
 * @param message verständliche Meldung auf Deutsch
 * @param path   aufgerufener Pfad
 * @param fields fehlerhafte Eingabefelder, sonst leer
 */
public record ErrorResponse(int status, String error, String message, String path, List<FieldError> fields) {

    /**
     * Ein fehlerhaftes Eingabefeld.
     *
     * @param field   Name des Feldes
     * @param message Meldung zu diesem Feld
     */
    public record FieldError(String field, String message) {
    }

    /**
     * Erzeugt eine Fehlerantwort ohne Feldfehler.
     *
     * @param status  HTTP-Statuscode
     * @param error   Name des Status
     * @param message Meldung auf Deutsch
     * @param path    aufgerufener Pfad
     * @return die Fehlerantwort
     */
    public static ErrorResponse of(int status, String error, String message, String path) {
        return new ErrorResponse(status, error, message, path, List.of());
    }
}
