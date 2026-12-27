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
     * Reserviert einen Anmeldeversuch, bevor das Passwort geprüft wird: zählt den Versuch in einer einzigen
     * Anweisung hoch, aber nur, wenn das Konto nicht gesperrt ist und noch nicht so viele Versuche laufen oder
     * gescheitert sind, wie bis zur Sperre erlaubt sind. Gleichzeitige Versuche warten dafür nur kurz auf die
     * Zeilensperre dieses Updates, nicht auf den Passwortvergleich.
     *
     * @param userId      Konto
     * @param maxFailures Fehlversuche bis zur Sperre
     * @param now         jetzt
     * @return {@code true}, wenn der Versuch das Passwort prüfen darf
     */
    public boolean reserveLoginAttempt(long userId, int maxFailures, Instant now) {
        return update("failedLogins = failedLogins + 1 where id = ?1 and failedLogins < ?2 "
                + "and (lockedUntil is null or lockedUntil <= ?3)", userId, maxFailures, now) == 1;
    }

    /**
     * Sperrt das Konto nach einem Fehlversuch, wenn die reservierten Versuche die Grenze erreicht haben. Der
     * Zähler beginnt dann wieder bei 0.
     *
     * @param userId      Konto
     * @param maxFailures Fehlversuche bis zur Sperre
     * @param lockedUntil Ende der Sperre
     * @return {@code true}, wenn dieser Fehlversuch das Konto gesperrt hat
     */
    public boolean lockIfLimitReached(long userId, int maxFailures, Instant lockedUntil) {
        return update("failedLogins = 0, lockedUntil = ?3 where id = ?1 and failedLogins >= ?2",
                userId, maxFailures, lockedUntil) == 1;
    }

    /**
     * Setzt nach einer erfolgreichen Anmeldung den Zähler zurück, aber nur, wenn das Konto nicht inzwischen von
     * gleichzeitigen Fehlversuchen gesperrt wurde. Eine Sperre wird so nie überschrieben.
     *
     * @param userId Konto
     * @param now    Beginn der Anmeldung
     * @return {@code true}, wenn die Anmeldung gilt
     */
    public boolean resetFailedLogins(long userId, Instant now) {
        return update("failedLogins = 0 where id = ?1 and (lockedUntil is null or lockedUntil <= ?2)",
                userId, now) == 1;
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
