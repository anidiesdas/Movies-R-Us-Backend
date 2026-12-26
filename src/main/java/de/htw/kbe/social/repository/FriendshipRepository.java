package de.htw.kbe.social.repository;

import de.htw.kbe.social.dto.FriendshipStatus;
import de.htw.kbe.social.entity.Friendship;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;
import java.util.Optional;

/**
 * Zugriff auf Freundschaften und Anfragen.
 */
@ApplicationScoped
public class FriendshipRepository implements PanacheRepository<Friendship> {

    /**
     * Freundschaft oder Anfrage zwischen zwei Personen, egal wer gefragt hat.
     *
     * @param first  eine Person
     * @param second die andere
     * @return Freundschaft, falls es eine gibt
     */
    public Optional<Friendship> findPair(long first, long second) {
        return find("(requesterId = ?1 and addresseeId = ?2) or (requesterId = ?2 and addresseeId = ?1)",
                first, second).firstResultOptional();
    }

    /**
     * Alle Freundschaften und Anfragen einer Person, neueste zuerst.
     *
     * @param userId Person
     * @return Freundschaften, in denen sie fragt oder gefragt wird
     */
    public List<Friendship> listByUser(long userId) {
        return list("requesterId = ?1 or addresseeId = ?1",
                Sort.descending("acceptedAt").and("createdAt", Sort.Direction.Descending), userId);
    }

    /**
     * Zahl der angenommenen Freundschaften einer Person.
     *
     * @param userId Person
     * @return Zahl der Freunde
     */
    public long countFriends(long userId) {
        return count("(requesterId = ?1 or addresseeId = ?1) and state = ?2", userId, FriendshipStatus.ACCEPTED);
    }
}
