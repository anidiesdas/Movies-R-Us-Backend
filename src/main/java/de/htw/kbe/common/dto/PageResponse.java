package de.htw.kbe.common.dto;

import java.util.List;
import java.util.function.Function;

/**
 * Eine Seite einer Liste nach KONVENTIONEN.md, Abschnitt 5.
 *
 * @param items Einträge dieser Seite
 * @param page  Seite, beginnt bei 0
 * @param size  gewünschte Größe einer Seite
 * @param total Anzahl aller Einträge
 * @param <T>   Typ der Einträge
 */
public record PageResponse<T>(List<T> items, int page, int size, long total) {

    /**
     * Leere erste Seite.
     *
     * @param size gewünschte Größe einer Seite
     * @param <T>  Typ der Einträge
     * @return leere Seite
     */
    public static <T> PageResponse<T> empty(int size) {
        return new PageResponse<>(List.of(), 0, size, 0);
    }

    /**
     * Wandelt die Einträge um und behält die Seitenangaben.
     *
     * @param mapper Umwandlung je Eintrag
     * @param <R>    neuer Typ
     * @return neue Seite
     */
    public <R> PageResponse<R> map(Function<T, R> mapper) {
        return new PageResponse<>(items.stream().map(mapper).toList(), page, size, total);
    }
}
