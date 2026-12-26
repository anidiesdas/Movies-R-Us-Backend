package de.htw.kbe.social.service;

import de.htw.kbe.common.ConflictException;
import de.htw.kbe.common.InvalidInputException;
import de.htw.kbe.common.ResourceNotFoundException;
import de.htw.kbe.gamification.dto.AvatarResponse;
import de.htw.kbe.gamification.service.AvatarService;
import de.htw.kbe.social.dto.FriendResponse;
import de.htw.kbe.social.dto.FriendsResponse;
import de.htw.kbe.social.dto.FriendshipResponse;
import de.htw.kbe.social.dto.FriendshipState;
import de.htw.kbe.social.dto.FriendshipStatus;
import de.htw.kbe.social.entity.Friendship;
import de.htw.kbe.social.repository.FriendshipRepository;
import de.htw.kbe.user.dto.UserPublicResponse;
import de.htw.kbe.user.service.UserService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import org.jboss.logging.Logger;

/**
 * Freundschaften wie bei Steam: Eine Person fragt an, die andere nimmt an; danach gilt die Freundschaft für beide.
 * Entfernen beendet eine Freundschaft, lehnt eine Anfrage ab oder zieht die eigene zurück.
 */
@ApplicationScoped
public class FriendService {

    private static final Logger LOG = Logger.getLogger(FriendService.class);

    private static final String SELF = "Du kannst dich nicht selbst als Freund hinzufügen.";
    private static final String ALREADY_FRIENDS = "Ihr seid schon befreundet.";
    private static final String ALREADY_SENT = "Deine Anfrage ist schon unterwegs.";
    private static final String NOT_FOUND = "Diese Freundschaft gibt es nicht.";

    private final FriendshipRepository friendships;
    private final UserService users;
    private final AvatarService avatars;
    private final Clock clock;

    /**
     * Erstellt den Service.
     *
     * @param friendships Freundschaften
     * @param users       Konten
     * @param avatars     Avatare
     * @param clock       Uhr
     */
    public FriendService(FriendshipRepository friendships, UserService users, AvatarService avatars, Clock clock) {
        this.friendships = friendships;
        this.users = users;
        this.avatars = avatars;
        this.clock = clock;
    }

    /**
     * Eigene Freunde und offene Anfragen.
     *
     * @param userId angemeldete Person
     * @return Freunde, Anfragen an sie und eigene Anfragen
     */
    @Transactional
    public FriendsResponse list(long userId) {
        List<Friendship> all = friendships.listByUser(userId);
        Map<Long, String> names = users.findUsernames(all.stream().map(f -> f.otherThan(userId)).toList());
        Map<Long, AvatarResponse> faces = avatars.findAll(names.keySet());
        return new FriendsResponse(
                toResponses(all, userId, f -> f.getState() == FriendshipStatus.ACCEPTED, names, faces),
                toResponses(all, userId, f -> isPending(f) && f.getAddresseeId() == userId, names, faces),
                toResponses(all, userId, f -> isPending(f) && f.getRequesterId() == userId, names, faces));
    }

    /**
     * Zuletzt gewonnene Freunde einer Person, z. B. für ihr Profil.
     *
     * @param userId Person
     * @param limit  höchstens so viele
     * @return Freunde, zuletzt angenommene zuerst
     */
    @Transactional
    public List<FriendResponse> friends(long userId, int limit) {
        List<Friendship> accepted = friendships.listByUser(userId).stream()
                .filter(f -> f.getState() == FriendshipStatus.ACCEPTED).limit(limit).toList();
        Map<Long, String> names = users.findUsernames(accepted.stream().map(f -> f.otherThan(userId)).toList());
        return toResponses(accepted, userId, f -> true, names, avatars.findAll(names.keySet()));
    }

    /**
     * Zahl der Freunde einer Person.
     *
     * @param userId Person
     * @return Zahl der angenommenen Freundschaften
     */
    @Transactional
    public long countFriends(long userId) {
        return friendships.countFriends(userId);
    }

    /**
     * Beziehung der angemeldeten Person zu einer anderen.
     *
     * @param viewerId angemeldete Person
     * @param otherId  andere Person
     * @return Beziehung aus Sicht der angemeldeten Person
     */
    @Transactional
    public FriendshipState relation(long viewerId, long otherId) {
        if (viewerId == otherId) {
            return FriendshipState.SELF;
        }
        return friendships.findPair(viewerId, otherId).map(f -> stateOf(f, viewerId)).orElse(FriendshipState.NONE);
    }

    /**
     * Fragt eine Person an. Hat sie selbst schon angefragt, nimmt das ihre Anfrage an.
     *
     * @param userId   angemeldete Person
     * @param username Nutzername der anderen Person
     * @return neue Beziehung
     * @throws ResourceNotFoundException wenn es den Nutzernamen nicht gibt
     * @throws InvalidInputException     bei der eigenen Person
     * @throws ConflictException         wenn ihr schon befreundet seid oder die eigene Anfrage schon offen ist
     */
    @Transactional
    public FriendshipResponse request(long userId, String username) {
        UserPublicResponse other = users.findPublic(username);
        if (other.id() == userId) {
            throw new InvalidInputException(SELF);
        }
        Friendship friendship = friendships.findPair(userId, other.id()).orElse(null);
        if (friendship == null) {
            friendships.persist(new Friendship(userId, other.id()));
            LOG.debugf("User %d sent a friend request to user %d", userId, other.id());
            return new FriendshipResponse(other.id(), FriendshipState.REQUEST_SENT);
        }
        switch (stateOf(friendship, userId)) {
            case FRIENDS -> throw new ConflictException(ALREADY_FRIENDS);
            case REQUEST_SENT -> throw new ConflictException(ALREADY_SENT);
            default -> {
                friendship.accept(Instant.now(clock));
                LOG.debugf("User %d accepted the friend request of user %d", userId, other.id());
                return new FriendshipResponse(other.id(), FriendshipState.FRIENDS);
            }
        }
    }

    /**
     * Beendet eine Freundschaft, lehnt eine Anfrage ab oder zieht die eigene zurück.
     *
     * @param userId  angemeldete Person
     * @param otherId andere Person
     * @throws ResourceNotFoundException wenn es weder Freundschaft noch Anfrage gibt
     */
    @Transactional
    public void remove(long userId, long otherId) {
        Friendship friendship = friendships.findPair(userId, otherId)
                .orElseThrow(() -> new ResourceNotFoundException(NOT_FOUND));
        friendships.delete(friendship);
        LOG.debugf("User %d removed friendship with user %d", userId, otherId);
    }

    private static boolean isPending(Friendship friendship) {
        return friendship.getState() == FriendshipStatus.PENDING;
    }

    private static FriendshipState stateOf(Friendship friendship, long viewerId) {
        if (friendship.getState() == FriendshipStatus.ACCEPTED) {
            return FriendshipState.FRIENDS;
        }
        return friendship.getRequesterId() == viewerId ? FriendshipState.REQUEST_SENT
                : FriendshipState.REQUEST_RECEIVED;
    }

    private static List<FriendResponse> toResponses(List<Friendship> all, long userId, Predicate<Friendship> filter,
            Map<Long, String> names, Map<Long, AvatarResponse> faces) {
        return all.stream()
                .filter(filter)
                .filter(f -> names.containsKey(f.otherThan(userId)))
                .map(f -> {
                    long other = f.otherThan(userId);
                    Instant since = f.getAcceptedAt() == null ? f.getCreatedAt() : f.getAcceptedAt();
                    return new FriendResponse(other, names.get(other), faces.get(other), since);
                })
                .toList();
    }
}
