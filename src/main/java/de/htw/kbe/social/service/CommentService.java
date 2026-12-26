package de.htw.kbe.social.service;

import de.htw.kbe.common.ForbiddenActionException;
import de.htw.kbe.common.InvalidInputException;
import de.htw.kbe.common.ResourceNotFoundException;
import de.htw.kbe.common.dto.PageResponse;
import de.htw.kbe.gamification.dto.AvatarResponse;
import de.htw.kbe.gamification.service.AvatarService;
import de.htw.kbe.social.dto.CommentResponse;
import de.htw.kbe.social.dto.FriendshipState;
import de.htw.kbe.social.entity.ProfileComment;
import de.htw.kbe.social.repository.ProfileCommentRepository;
import de.htw.kbe.user.dto.UserPublicResponse;
import de.htw.kbe.user.service.UserService;
import io.quarkus.hibernate.orm.panache.PanacheQuery;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.jboss.logging.Logger;

/**
 * Kommentare auf Profilen. Lesen darf jede angemeldete Person; schreiben dürfen wie bei Steam nur Freunde und die
 * Person selbst; löschen darf, wer den Kommentar geschrieben hat oder wem das Profil gehört.
 */
@ApplicationScoped
public class CommentService {

    /** Kommentare je Seite. */
    public static final int PAGE_SIZE = 20;

    private static final Logger LOG = Logger.getLogger(CommentService.class);

    private static final String ONLY_FRIENDS = "Nur Freunde können auf diesem Profil kommentieren.";
    private static final String NOT_FOUND = "Diesen Kommentar gibt es nicht.";
    private static final String NOT_YOURS =
            "Du kannst nur eigene Kommentare und Kommentare auf deinem Profil löschen.";

    private final ProfileCommentRepository comments;
    private final UserService users;
    private final AvatarService avatars;
    private final FriendService friends;

    /**
     * Erstellt den Service.
     *
     * @param comments Kommentare
     * @param users    Konten
     * @param avatars  Avatare
     * @param friends  Freundschaften
     */
    public CommentService(ProfileCommentRepository comments, UserService users, AvatarService avatars,
            FriendService friends) {
        this.comments = comments;
        this.users = users;
        this.avatars = avatars;
        this.friends = friends;
    }

    /**
     * Kommentare auf einem Profil, neueste zuerst.
     *
     * @param viewerId angemeldete Person
     * @param username Nutzername der Person, deren Profil es ist
     * @param page     Seite, beginnt bei 0
     * @return Seite mit Kommentaren
     * @throws ResourceNotFoundException wenn es den Nutzernamen nicht gibt
     */
    @Transactional
    public PageResponse<CommentResponse> list(long viewerId, String username, int page) {
        if (page < 0) {
            throw new InvalidInputException("Die Seite darf nicht negativ sein.");
        }
        UserPublicResponse owner = users.findPublic(username);
        PanacheQuery<ProfileComment> query = comments.findByProfile(owner.id()).page(page, PAGE_SIZE);
        List<ProfileComment> items = query.list();
        Set<Long> authorIds = items.stream().map(ProfileComment::getAuthorId).collect(Collectors.toSet());
        Map<Long, String> names = users.findUsernames(authorIds);
        Map<Long, AvatarResponse> faces = avatars.findAll(authorIds);
        List<CommentResponse> responses = items.stream()
                .map(comment -> toResponse(comment, names.get(comment.getAuthorId()),
                        faces.get(comment.getAuthorId()), viewerId))
                .toList();
        return new PageResponse<>(responses, page, PAGE_SIZE, query.count());
    }

    /**
     * Zahl der Kommentare auf einem Profil.
     *
     * @param profileUserId Person, deren Profil es ist
     * @return Zahl der Kommentare
     */
    @Transactional
    public long count(long profileUserId) {
        return comments.count("profileUserId", profileUserId);
    }

    /**
     * Schreibt einen Kommentar.
     *
     * @param viewerId angemeldete Person
     * @param username Nutzername der Person, deren Profil es ist
     * @param body     Text
     * @return gespeicherter Kommentar
     * @throws ResourceNotFoundException wenn es den Nutzernamen nicht gibt
     * @throws ForbiddenActionException  wenn die Person weder befreundet ist noch auf dem eigenen Profil schreibt
     */
    @Transactional
    public CommentResponse create(long viewerId, String username, String body) {
        UserPublicResponse owner = users.findPublic(username);
        FriendshipState relation = friends.relation(viewerId, owner.id());
        if (relation != FriendshipState.SELF && relation != FriendshipState.FRIENDS) {
            throw new ForbiddenActionException(ONLY_FRIENDS);
        }
        ProfileComment comment = new ProfileComment(owner.id(), viewerId, body.strip());
        comments.persist(comment);
        comments.flush();
        LOG.debugf("User %d commented on the profile of user %d", viewerId, owner.id());
        String author = users.findUsernames(List.of(viewerId)).get(viewerId);
        return toResponse(comment, author, avatars.findAll(List.of(viewerId)).get(viewerId), viewerId);
    }

    /**
     * Löscht einen Kommentar.
     *
     * @param viewerId  angemeldete Person
     * @param username  Nutzername der Person, deren Profil es ist
     * @param commentId ID des Kommentars
     * @throws ResourceNotFoundException wenn es den Kommentar auf diesem Profil nicht gibt
     * @throws ForbiddenActionException  wenn er weder von der Person stammt noch auf ihrem Profil steht
     */
    @Transactional
    public void delete(long viewerId, String username, long commentId) {
        UserPublicResponse owner = users.findPublic(username);
        ProfileComment comment = comments.findByIdOptional(commentId)
                .filter(found -> found.getProfileUserId() == owner.id())
                .orElseThrow(() -> new ResourceNotFoundException(NOT_FOUND));
        if (!deletable(comment, viewerId)) {
            throw new ForbiddenActionException(NOT_YOURS);
        }
        comments.delete(comment);
        LOG.debugf("User %d deleted comment %d", viewerId, commentId);
    }

    private static boolean deletable(ProfileComment comment, long viewerId) {
        return comment.getAuthorId() == viewerId || comment.getProfileUserId() == viewerId;
    }

    private static CommentResponse toResponse(ProfileComment comment, String author, AvatarResponse avatar,
            long viewerId) {
        return new CommentResponse(comment.getId(), comment.getAuthorId(), author, avatar, comment.getBody(),
                comment.getCreatedAt(), deletable(comment, viewerId));
    }
}
