package de.htw.kbe.gamification.repository;

import de.htw.kbe.gamification.entity.Milestone;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;
import java.util.Optional;

/**
 * Zugriff auf die Meilensteine.
 */
@ApplicationScoped
public class MilestoneRepository implements PanacheRepository<Milestone> {

    /**
     * Alle Meilensteine in der Reihenfolge der Anzeige.
     *
     * @return Liste
     */
    public List<Milestone> listSorted() {
        return listAll(Sort.by("sortOrder").and("id"));
    }

    /**
     * Meilenstein zu einem Schlüssel.
     *
     * @param key Schlüssel
     * @return Meilenstein, falls vorhanden
     */
    public Optional<Milestone> findByKey(String key) {
        return find("key", key).firstResultOptional();
    }

    /**
     * Anzahl der Meilensteine in einer Kategorie, auch ausgeschalteter.
     *
     * @param category Schlüssel der Kategorie
     * @return Anzahl
     */
    public long countByCategory(String category) {
        return count("badgeCategory", category);
    }

    /**
     * Höchste Stelle in der Anzeige, damit Neues hinten landet.
     *
     * @return höchste Stelle oder 0
     */
    public int maxSortOrder() {
        Integer max = getEntityManager().createQuery("select max(m.sortOrder) from Milestone m", Integer.class)
                .getSingleResult();
        return max == null ? 0 : max;
    }
}
