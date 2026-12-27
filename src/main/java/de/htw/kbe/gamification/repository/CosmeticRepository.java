package de.htw.kbe.gamification.repository;

import de.htw.kbe.gamification.dto.CosmeticCategory;
import de.htw.kbe.gamification.entity.Cosmetic;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Zugriff auf die Cosmetics.
 */
@ApplicationScoped
public class CosmeticRepository implements PanacheRepository<Cosmetic> {

    private static final String SORT_ORDER = "sortOrder";
    private static final String ID = "id";

    /**
     * Alle Cosmetics, nach Ebene (Reihenfolge von {@link CosmeticCategory}) und Stelle in der Ebene.
     *
     * @return Liste
     */
    public List<Cosmetic> listSorted() {
        return listAll(order()).stream()
                .sorted(Comparator.comparing(Cosmetic::getCategory))
                .toList();
    }

    /**
     * Teil zu einem Schlüssel.
     *
     * @param key Schlüssel
     * @return Teil, falls vorhanden
     */
    public Optional<Cosmetic> findByKey(String key) {
        return find("key", key).firstResultOptional();
    }

    /**
     * Cosmetics zu mehreren Schlüsseln.
     *
     * @param keys Schlüssel
     * @return gefundene Cosmetics; unbekannte Schlüssel fehlen
     */
    public List<Cosmetic> findByKeys(Collection<String> keys) {
        return list("key in ?1", keys);
    }

    /**
     * Teile einer Ebene in ihrer Reihenfolge.
     *
     * @param category Ebene
     * @return Teile
     */
    public List<Cosmetic> findByCategory(CosmeticCategory category) {
        return list("category", order(), category);
    }

    /**
     * Teile, die ein Meilenstein freischaltet.
     *
     * @param milestoneId Meilenstein
     * @return Teile
     */
    public List<Cosmetic> findByMilestone(long milestoneId) {
        return list("milestone.id", order(), milestoneId);
    }

    /**
     * Höchste Stelle in einer Ebene, damit neue Teile hinten landen.
     *
     * @param category Ebene
     * @return höchste Stelle oder 0
     */
    public int maxSortOrder(CosmeticCategory category) {
        Integer max = getEntityManager()
                .createQuery("select max(c.sortOrder) from Cosmetic c where c.category = :category", Integer.class)
                .setParameter("category", category)
                .getSingleResult();
        return max == null ? 0 : max;
    }

    private static Sort order() {
        return Sort.by(SORT_ORDER).and(ID);
    }
}
