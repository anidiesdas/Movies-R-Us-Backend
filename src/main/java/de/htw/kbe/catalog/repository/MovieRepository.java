package de.htw.kbe.catalog.repository;

import de.htw.kbe.catalog.entity.Movie;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.LockModeType;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Zugriff auf die zwischengespeicherten Filme von TMDB.
 */
@ApplicationScoped
public class MovieRepository implements PanacheRepository<Movie> {

    /**
     * Sucht einen Film über seine TMDB-ID.
     *
     * @param tmdbId TMDB-ID
     * @return der Film, falls zwischengespeichert
     */
    public Optional<Movie> findByTmdbId(long tmdbId) {
        return find("tmdbId", tmdbId).firstResultOptional();
    }

    /**
     * Sperrt den Film bis zum Ende der Transaktion und legt ihn vorher leer an, wenn er noch fehlt. Öffnen zwei
     * Personen gleichzeitig denselben Film, wartet die zweite und findet danach den fertigen Film vor.
     *
     * @param tmdbId TMDB-ID
     * @return der gesperrte Film mit dem neuesten Stand; frisch angelegt mit {@code fetchedAt} 1970
     */
    public Movie lockOrCreate(long tmdbId) {
        getEntityManager().createNativeQuery("""
                insert into movies (tmdb_id, title, payload, fetched_at)
                values (:tmdbId, '', '{}', :never)
                on conflict (tmdb_id) do nothing""")
                .setParameter("tmdbId", tmdbId)
                .setParameter("never", Instant.EPOCH)
                .executeUpdate();
        Movie movie = findByTmdbId(tmdbId).orElseThrow();
        getEntityManager().refresh(movie, LockModeType.PESSIMISTIC_WRITE);
        return movie;
    }

    /**
     * Gespeicherte Filme zu mehreren TMDB-IDs.
     *
     * @param tmdbIds TMDB-IDs
     * @return gefundene Filme
     */
    public List<Movie> findByTmdbIds(Collection<Long> tmdbIds) {
        return list("tmdbId in ?1", tmdbIds);
    }
}
