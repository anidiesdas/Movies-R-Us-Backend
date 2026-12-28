package de.htw.kbe.catalog.dto;

import java.util.List;

/**
 * Merkmale eines gespeicherten Films für das Geschmacksprofil.
 *
 * @param tmdbId    TMDB-ID
 * @param year      Erscheinungsjahr oder {@code null}
 * @param genres    Genres
 * @param keywords  Stichwörter, die wichtigsten zuerst
 * @param directors Regie
 * @param cast      Hauptrollen, die wichtigste zuerst
 */
public record MovieFeatures(long tmdbId, Integer year, List<Feature> genres, List<Feature> keywords,
        List<Feature> directors, List<Feature> cast) {

    /**
     * Ein Merkmal mit TMDB-ID und Namen.
     *
     * @param id   TMDB-ID
     * @param name Name
     */
    public record Feature(long id, String name) {
    }
}
