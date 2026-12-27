package de.htw.kbe.discovery.repository;

import de.htw.kbe.discovery.entity.TasteProfile;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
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
}
