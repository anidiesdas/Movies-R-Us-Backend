package de.htw.kbe.gamification.repository;

import de.htw.kbe.gamification.entity.MilestoneImage;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Hochgeladene Icons der Meilensteine.
 */
@ApplicationScoped
public class MilestoneImageRepository implements PanacheRepository<MilestoneImage> {

    /**
     * Icon eines Meilensteins.
     *
     * @param milestoneId Meilenstein
     * @return Icon, falls hochgeladen
     */
    public Optional<MilestoneImage> findByMilestone(long milestoneId) {
        return find("milestoneId", milestoneId).firstResultOptional();
    }

    /**
     * Wann die Icons zuletzt geändert wurden, ohne die Bilddaten zu laden.
     *
     * @return Zeitpunkt je Meilenstein mit Icon
     */
    public Map<Long, Instant> versions() {
        Map<Long, Instant> versions = new HashMap<>();
        getEntityManager()
                .createQuery("select i.milestoneId, i.updatedAt from MilestoneImage i", Object[].class)
                .getResultList()
                .forEach(row -> versions.put((Long) row[0], (Instant) row[1]));
        return versions;
    }

    /**
     * Löscht das Icon eines Meilensteins.
     *
     * @param milestoneId Meilenstein
     * @return {@code true}, wenn es eines gab
     */
    public boolean deleteByMilestone(long milestoneId) {
        return delete("milestoneId", milestoneId) > 0;
    }
}
