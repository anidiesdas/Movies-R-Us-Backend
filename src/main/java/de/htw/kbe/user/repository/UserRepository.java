package de.htw.kbe.user.repository;

import de.htw.kbe.user.entity.User;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import java.time.Instant;
import java.util.List;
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

    /**
     * Zählt einen Fehlversuch in einer einzigen Anweisung in der Datenbank hoch, statt den gelesenen Wert
     * zurückzuschreiben. So gehen bei gleichzeitigen Anmeldeversuchen keine Fehlversuche verloren. Erreicht der
     * Zähler die Grenze, wird das Konto gesperrt und der Zähler beginnt wieder bei 0. Danach ist {@code user}
     * auf dem Stand der Datenbank.
     *
     * @param user        Konto, wird neu geladen
     * @param maxFailures Fehlversuche bis zur Sperre
     * @param lockedUntil Ende der Sperre, falls sie jetzt beginnt
     */
    public void registerFailedLogin(User user, int maxFailures, Instant lockedUntil) {
        update("failedLogins = case when failedLogins + 1 >= ?1 then 0 else failedLogins + 1 end, "
                + "lockedUntil = case when failedLogins + 1 >= ?1 then ?2 else lockedUntil end "
                + "where id = ?3", maxFailures, lockedUntil, user.getId());
        getEntityManager().refresh(user);
    }

    /**
     * Sucht Konten, deren Nutzername den Suchbegriff enthält. Zuerst kommen Namen, die damit beginnen, dann
     * kürzere vor längeren.
     *
     * @param term  Suchbegriff, bereits klein geschrieben und nur aus erlaubten Zeichen
     * @param limit höchstens so viele Treffer
     * @return Treffer
     */
    public List<User> searchByUsername(String term, int limit) {
        // Der Unterstrich ist in LIKE ein Platzhalter und wird deshalb maskiert
        String escaped = term.replace("_", "!_");
        return getEntityManager().createQuery("select u from User u where u.username like :contains escape '!' "
                        + "order by case when u.username like :prefix escape '!' then 0 else 1 end, "
                        + "length(u.username), u.username", User.class)
                .setParameter("contains", "%" + escaped + "%")
                .setParameter("prefix", escaped + "%")
                .setMaxResults(limit)
                .getResultList();
    }
}
