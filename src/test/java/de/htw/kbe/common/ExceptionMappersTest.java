package de.htw.kbe.common;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ExceptionMappersTest {

    @Test
    void messageFor_knownStatus_returnsGermanMessage() {
        String message = ExceptionMappers.messageFor(404);

        assertEquals("Nicht gefunden.", message);
    }

    @Test
    void messageFor_unknownStatus_returnsFallback() {
        String message = ExceptionMappers.messageFor(418);

        assertEquals("Die Anfrage konnte nicht bearbeitet werden.", message);
    }
}
