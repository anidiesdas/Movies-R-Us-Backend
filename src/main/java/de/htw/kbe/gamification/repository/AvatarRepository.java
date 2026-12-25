package de.htw.kbe.gamification.repository;

import de.htw.kbe.gamification.entity.Avatar;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.Optional;

/**
 * Zugriff auf die Avatare.
 */
@ApplicationScoped
public class AvatarRepository implements PanacheRepository<Avatar> {

    /**
     * Avatar einer Person.
     *
     * @param userId Person
     * @return Avatar, falls schon einer gespeichert ist
     */
    public Optional<Avatar> findByUser(long userId) {
        return find("userId", userId).firstResultOptional();
    }
}
