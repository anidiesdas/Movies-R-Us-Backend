package de.htw.kbe.gamification.service;

import de.htw.kbe.common.InvalidInputException;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.function.ObjIntConsumer;

/**
 * Reihenfolge aus der Verwaltung: Stellen in Zehnerschritten, damit Neues ohne Umsortieren hinten landet.
 */
final class SortOrder {

    /** Abstand zwischen zwei Stellen. */
    static final int STEP = 10;

    private SortOrder() {
    }

    /**
     * Setzt die Stellen in der Reihenfolge der Schlüssel.
     *
     * @param keys    alle Schlüssel in der neuen Reihenfolge
     * @param byKey   alle Einträge je Schlüssel
     * @param message Meldung, wenn ein Schlüssel fehlt, doppelt oder fremd ist
     * @param move    setzt die Stelle eines Eintrags
     * @param <T>     Art der Einträge
     * @throws InvalidInputException wenn {@code keys} nicht genau die Schlüssel von {@code byKey} enthält
     */
    static <T> void apply(List<String> keys, Map<String, T> byKey, String message, ObjIntConsumer<T> move) {
        if (keys.size() != byKey.size() || !new HashSet<>(keys).equals(byKey.keySet())) {
            throw new InvalidInputException(message);
        }
        for (int i = 0; i < keys.size(); i++) {
            move.accept(byKey.get(keys.get(i)), (i + 1) * STEP);
        }
    }
}
