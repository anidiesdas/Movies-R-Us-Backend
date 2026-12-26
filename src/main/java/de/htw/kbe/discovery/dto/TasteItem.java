package de.htw.kbe.discovery.dto;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Ein Merkmal des Geschmacksprofils zum Anzeigen.
 *
 * @param key      Schlüssel: TMDB-ID oder bei Jahrzehnten das erste Jahr, z. B. {@code 1990}
 * @param name     Name zum Anzeigen
 * @param weight   Gewicht auf zwei Stellen; positiv heißt „mag“, negativ „mag nicht“
 * @param affinity Gewicht im Verhältnis zum stärksten Merkmal derselben Art, von −1 bis 1
 */
@Schema(description = "Merkmal des Geschmacksprofils", example = """
        {"key": "878", "name": "Science Fiction", "weight": 2.4, "affinity": 1.0}""")
public record TasteItem(String key, String name, double weight, double affinity) {
}
