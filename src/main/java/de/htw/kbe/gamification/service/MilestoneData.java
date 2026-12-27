package de.htw.kbe.gamification.service;

import de.htw.kbe.catalog.dto.CollectionFacts;
import de.htw.kbe.catalog.dto.MovieFacts;
import de.htw.kbe.entry.dto.EntryStatus;
import de.htw.kbe.entry.dto.ListedMovie;
import de.htw.kbe.group.dto.GroupFacts;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Alles, woraus {@link SpecialRules} den Fortschritt einer Person berechnet.
 *
 * @param list               ganze Filmliste
 * @param facts              Merkmale der gesehenen Filme nach TMDB-ID; einzelne können fehlen
 * @param collections        Filmreihen, zu denen mindestens ein gesehener Film gehört
 * @param groups             Kennzahlen der eigenen Gruppen
 * @param dislikedByOthers   Filme, die jemand aus den Gruppen mit höchstens vier Punkten bewertet hat
 * @param avatarSaved        ob es einen Avatar gibt
 * @param fromWatchlist      ob gerade ein Film von der Watchlist gesehen wurde
 * @param today              heutiger Tag
 */
record MilestoneData(
        List<ListedMovie> list,
        Map<Long, MovieFacts> facts,
        List<CollectionFacts> collections,
        GroupFacts groups,
        Set<Long> dislikedByOthers,
        boolean avatarSaved,
        boolean fromWatchlist,
        LocalDate today) {

    /**
     * Ein gesehener Film mit seinen Merkmalen.
     *
     * @param entry Eintrag in der Liste
     * @param facts Merkmale
     */
    record Seen(ListedMovie entry, MovieFacts facts) {
    }

    /**
     * Gesehene Einträge.
     *
     * @return Einträge mit Status {@code WATCHED}
     */
    List<ListedMovie> watched() {
        return list.stream().filter(entry -> entry.status() == EntryStatus.WATCHED).toList();
    }

    /**
     * Gesehene Filme, deren Merkmale bekannt sind.
     *
     * @return Filme mit Merkmalen
     */
    List<Seen> seen() {
        return watched().stream()
                .filter(entry -> facts.containsKey(entry.tmdbId()))
                .map(entry -> new Seen(entry, facts.get(entry.tmdbId())))
                .toList();
    }
}
