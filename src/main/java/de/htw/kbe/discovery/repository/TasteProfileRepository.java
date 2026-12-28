package de.htw.kbe.discovery.repository;

import de.htw.kbe.discovery.entity.TasteProfile;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import java.time.Instant;
import java.util.Optional;

/**
 * Gespeicherte Geschmacksprofile.
 */
@ApplicationScoped
public class TasteProfileRepository implements PanacheRepository<TasteProfile> {

    /**
     * Profil einer Person.
     *
     * @param userId Person
     * @return Profil, falls schon einmal berechnet
     */
    public Optional<TasteProfile> findByUser(long userId) {
        return find("userId", userId).firstResultOptional();
    }

    /**
     * Legt ein leeres Profil an, falls die Person noch keins hat. Zwei gleichzeitige erste Abrufe warten so
     * aufeinander, statt an {@code unique (user_id)} zu scheitern.
     *
     * @param userId    Person
     * @param createdAt Zeitpunkt
     */
    public void insertIfMissing(long userId, Instant createdAt) {
        getEntityManager().createNativeQuery("""
                insert into taste_profiles (user_id, weights, updated_at, created_at)
                values (:userId, cast('{}' as jsonb), :createdAt, :createdAt)
                on conflict (user_id) do nothing""")
                .setParameter("userId", userId)
                .setParameter("createdAt", createdAt)
                .executeUpdate();
    }
}
