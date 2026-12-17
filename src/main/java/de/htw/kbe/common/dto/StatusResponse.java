package de.htw.kbe.common.dto;

import java.time.Instant;

/**
 * Antwort von {@code GET /api/status}.
 *
 * @param name    Name der Anwendung
 * @param version Version aus der {@code pom.xml}
 * @param time    aktuelle Serverzeit
 */
public record StatusResponse(String name, String version, Instant time) {
}
