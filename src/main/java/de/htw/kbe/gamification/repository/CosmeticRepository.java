package de.htw.kbe.gamification.repository;

import de.htw.kbe.gamification.dto.BadgeKey;
import de.htw.kbe.gamification.dto.UnlockType;
import de.htw.kbe.gamification.entity.Cosmetic;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Zugriff auf die Liste der Cosmetics.
 */
@ApplicationScoped
public class CosmeticRepository implements PanacheRepository<Cosmetic> {

    /**
     * Alle Cosmetics in der Reihenfolge des Seeds (nach Kategorie gruppiert).
     *
     * @return Liste
     */
    public List<Cosmetic> listSorted() {
        return listAll(Sort.by("id"));
    }

    /**
     * Teile, die Abzeichen freischalten, nach Abzeichen.
     *
     * @return Schlüssel des Teils je Abzeichen
     */
    public Map<BadgeKey, String> keysByBadge() {
        return list("unlockType", UnlockType.BADGE).stream()
                .collect(Collectors.toMap(Cosmetic::getUnlockBadge, Cosmetic::getKey));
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
}
