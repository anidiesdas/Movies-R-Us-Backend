package de.htw.kbe.catalog.dto;

import java.util.Arrays;
import java.util.Optional;

/**
 * Feste Filmlisten für die Startseite, im Pfad als {@code kebab-case} angegeben.
 */
public enum MovieListType {

    /** Diese Woche im Trend. */
    TRENDING("trending"),

    /** Gerade beliebt. */
    POPULAR("popular"),

    /** Am besten bewertet. */
    TOP_RATED("top-rated"),

    /** Bald im Kino. */
    UPCOMING("upcoming"),

    /** Jetzt im Kino. */
    NOW_PLAYING("now-playing");

    private final String path;

    MovieListType(String path) {
        this.path = path;
    }

    /**
     * Name im Pfad, z. B. {@code top-rated}.
     *
     * @return Name im Pfad
     */
    public String path() {
        return path;
    }

    /**
     * Findet eine Liste über ihren Namen im Pfad.
     *
     * @param path Name im Pfad
     * @return die Liste, falls es sie gibt
     */
    public static Optional<MovieListType> fromPath(String path) {
        return Arrays.stream(values()).filter(type -> type.path.equals(path)).findFirst();
    }
}
