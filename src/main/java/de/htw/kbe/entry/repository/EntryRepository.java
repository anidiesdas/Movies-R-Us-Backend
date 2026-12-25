package de.htw.kbe.entry.repository;

import de.htw.kbe.entry.dto.EntryStatus;
import de.htw.kbe.entry.entity.Entry;
import io.quarkus.hibernate.orm.panache.PanacheQuery;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Zugriff auf die Einträge der Filmlisten.
 */
@ApplicationScoped
public class EntryRepository implements PanacheRepository<Entry> {

    /** Neueste zuerst: gesehene Filme nach Gesehen-Datum, alle anderen nach dem Tag des Speicherns. */
    private static final String NEWEST_FIRST =
            " order by coalesce(watchedOn, cast(createdAt as LocalDate)) desc, createdAt desc, id desc";

    /**
     * Einträge einer Person, neueste zuerst.
     *
     * @param userId Person
     * @param status nur Einträge mit diesem Status, oder {@code null} für alle
     * @return Abfrage zum Blättern
     */
    public PanacheQuery<Entry> findByUser(long userId, EntryStatus status) {
        if (status == null) {
            return find("userId = ?1" + NEWEST_FIRST, userId);
        }
        return find("userId = ?1 and status = ?2" + NEWEST_FIRST, userId, status);
    }

    /**
     * Der Eintrag einer Person zu einem Film.
     *
     * @param userId Person
     * @param tmdbId TMDB-ID
     * @return Eintrag, falls vorhanden
     */
    public Optional<Entry> findByUserAndMovie(long userId, long tmdbId) {
        return find("userId = ?1 and tmdbId = ?2", userId, tmdbId).firstResultOptional();
    }

    /**
     * Gesehene Filme mehrerer Personen mit höchstens dieser Bewertung.
     *
     * @param userIds Personen
     * @param rating  höchste Bewertung
     * @return Einträge
     */
    public List<Entry> findRatedAtMost(Collection<Long> userIds, BigDecimal rating) {
        return list("userId in ?1 and rating <= ?2", userIds, rating);
    }

    /**
     * Ein Eintrag, nur wenn er der Person gehört.
     *
     * @param userId Person
     * @param id     ID des Eintrags
     * @return Eintrag, falls vorhanden und eigen
     */
    public Optional<Entry> findOwned(long userId, long id) {
        return find("id = ?1 and userId = ?2", id, userId).firstResultOptional();
    }
}
