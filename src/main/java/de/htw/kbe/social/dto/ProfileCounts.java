package de.htw.kbe.social.dto;

/**
 * Zahlen auf einen Blick.
 *
 * @param watched   gesehene Filme
 * @param watchlist Filme auf der Watchlist
 * @param rated     bewertete Filme
 * @param badges    erhaltene Abzeichen
 * @param friends   Freunde
 * @param comments  Kommentare auf dem Profil
 */
public record ProfileCounts(long watched, long watchlist, long rated, long badges, long friends, long comments) {
}
