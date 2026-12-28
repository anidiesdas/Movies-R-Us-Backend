package de.htw.kbe.gamification.repository;

import de.htw.kbe.gamification.entity.BadgeCategory;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;
import java.util.Optional;

/**
 * Zugriff auf die Kategorien der Abzeichen.
 */
@ApplicationScoped
public class BadgeCategoryRepository implements PanacheRepository<BadgeCategory> {

    /**
     * Alle Kategorien in der Reihenfolge der Anzeige.
     *
     * @return Liste
     */
    public List<BadgeCategory> listSorted() {
        return listAll(Sort.by("sortOrder").and("id"));
    }

    /**
     * Kategorie zu einem Schlüssel.
     *
     * @param key Schlüssel
     * @return Kategorie, falls vorhanden
     */
    public Optional<BadgeCategory> findByKey(String key) {
        return find("key", key).firstResultOptional();
    }

    /**
     * Kategorie zu einem deutschen Namen; Groß- und Kleinschreibung zählt nicht.
     *
     * @param nameDe deutscher Name
     * @return Kategorie, falls vorhanden
     */
    public Optional<BadgeCategory> findByNameDe(String nameDe) {
        return find("lower(nameDe) = lower(?1)", nameDe).firstResultOptional();
    }

    /**
     * Kategorie, die im Google Sheet so heißt, auch wenn die Verwaltung sie umbenannt hat.
     *
     * @param sheetName Name im Sheet
     * @return Kategorie, falls vorhanden
     */
    public Optional<BadgeCategory> findBySheetName(String sheetName) {
        return find("lower(sheetName) = lower(?1)", Sort.by("id"), sheetName).firstResultOptional();
    }
}
