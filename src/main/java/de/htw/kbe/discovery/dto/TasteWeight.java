package de.htw.kbe.discovery.dto;

/**
 * Gewicht eines Merkmals im gespeicherten Geschmacksprofil.
 *
 * @param name   Name zum Anzeigen, z. B. „Science Fiction“ oder „Christopher Nolan“
 * @param weight Summe der gewichteten Signale; positiv heißt „mag“, negativ „mag nicht“
 */
public record TasteWeight(String name, double weight) {
}
