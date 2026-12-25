package de.htw.kbe.gamification.repository;

import de.htw.kbe.gamification.entity.CosmeticImage;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Hochgeladene Bilder der Cosmetics.
 */
@ApplicationScoped
public class CosmeticImageRepository implements PanacheRepository<CosmeticImage> {

    /**
     * Bild eines Teils.
     *
     * @param cosmeticId Teil
     * @return Bild, falls hochgeladen
     */
    public Optional<CosmeticImage> findByCosmetic(long cosmeticId) {
        return find("cosmeticId", cosmeticId).firstResultOptional();
    }

    /**
     * Wann die Bilder zuletzt geändert wurden, ohne die Bilddaten zu laden.
     *
     * @return Zeitpunkt je Teil mit Bild
     */
    public Map<Long, Instant> versions() {
        Map<Long, Instant> versions = new HashMap<>();
        getEntityManager()
                .createQuery("select i.cosmeticId, i.updatedAt from CosmeticImage i", Object[].class)
                .getResultList()
                .forEach(row -> versions.put((Long) row[0], (Instant) row[1]));
        return versions;
    }

    /**
     * Löscht das Bild eines Teils.
     *
     * @param cosmeticId Teil
     * @return {@code true}, wenn es eines gab
     */
    public boolean deleteByCosmetic(long cosmeticId) {
        return delete("cosmeticId", cosmeticId) > 0;
    }
}
