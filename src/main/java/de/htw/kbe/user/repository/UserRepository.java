package de.htw.kbe.user.repository;

import de.htw.kbe.user.entity.User;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.Optional;

/**
 * Zugriff auf die Konten.
 */
@ApplicationScoped
public class UserRepository implements PanacheRepository<User> {

    /**
     * Sucht ein Konto über die E-Mail-Adresse.
     *
     * @param email E-Mail-Adresse, bereits klein geschrieben
     * @return das Konto, falls vorhanden
     */
    public Optional<User> findByEmail(String email) {
        return find("email", email).firstResultOptional();
    }

    /**
     * Sucht ein Konto über den Nutzernamen.
     *
     * @param username Nutzername, bereits klein geschrieben
     * @return das Konto, falls vorhanden
     */
    public Optional<User> findByUsername(String username) {
        return find("username", username).firstResultOptional();
    }
}
