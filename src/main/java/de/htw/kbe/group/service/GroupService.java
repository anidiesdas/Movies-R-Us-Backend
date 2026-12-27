package de.htw.kbe.group.service;

import de.htw.kbe.catalog.dto.MovieSummaryResponse;
import de.htw.kbe.catalog.service.CatalogService;
import de.htw.kbe.common.ConflictException;
import de.htw.kbe.common.ExternalServiceException;
import de.htw.kbe.common.ForbiddenActionException;
import de.htw.kbe.common.ResourceNotFoundException;
import de.htw.kbe.group.dto.GroupFacts;
import de.htw.kbe.group.dto.GroupMovieResponse;
import de.htw.kbe.group.dto.GroupResponse;
import de.htw.kbe.group.dto.GroupRole;
import de.htw.kbe.group.dto.MemberResponse;
import de.htw.kbe.group.dto.ScoringMode;
import de.htw.kbe.group.entity.Group;
import de.htw.kbe.group.entity.GroupMember;
import de.htw.kbe.group.entity.GroupMovie;
import de.htw.kbe.group.repository.GroupMemberRepository;
import de.htw.kbe.group.repository.GroupMovieRepository;
import de.htw.kbe.group.repository.GroupRepository;
import de.htw.kbe.user.event.UserDeletionRequestedEvent;
import de.htw.kbe.user.service.UserService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.persistence.LockModeType;
import jakarta.transaction.Transactional;
import java.time.Clock;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import org.jboss.logging.Logger;

/**
 * Gruppen: gründen, beitreten, Mitglieder, Rollen, Wertungsmodus und Gruppenfilme.
 *
 * <p>Rechte: Fremde Gruppen antworten mit {@code 404} (nicht verraten, dass es sie gibt). Admin-Aktionen
 * ohne Admin-Rolle antworten mit {@code 403}.
 */
@ApplicationScoped
public class GroupService {

    private static final Logger LOG = Logger.getLogger(GroupService.class);
    private static final String GROUP_NOT_FOUND = "Diese Gruppe gibt es nicht.";
    private static final String ADMIN_ONLY = "Das dürfen nur Admins der Gruppe.";

    private final GroupRepository groups;
    private final GroupMemberRepository members;
    private final GroupMovieRepository groupMovies;
    private final InviteCodeGenerator inviteCodes;
    private final UserService users;
    private final CatalogService catalog;
    private final Clock clock;

    /**
     * Erstellt den Service; Quarkus übergibt die Abhängigkeiten.
     *
     * @param groups      Gruppen
     * @param members     Mitgliedschaften
     * @param groupMovies Gruppenfilme
     * @param inviteCodes Einladungscodes
     * @param users       Konten (für Nutzernamen)
     * @param catalog     Katalog (für Filme)
     * @param clock       Uhr
     */
    public GroupService(GroupRepository groups, GroupMemberRepository members, GroupMovieRepository groupMovies,
            InviteCodeGenerator inviteCodes, UserService users, CatalogService catalog, Clock clock) {
        this.groups = groups;
        this.members = members;
        this.groupMovies = groupMovies;
        this.inviteCodes = inviteCodes;
        this.users = users;
        this.catalog = catalog;
        this.clock = clock;
    }

    /**
     * Gründet eine Gruppe; die gründende Person wird Admin.
     *
     * @param userId angemeldete Person
     * @param name   Name der Gruppe
     * @return die neue Gruppe
     */
    @Transactional
    public GroupResponse create(long userId, String name) {
        String code = inviteCodes.generate(candidate -> groups.findByInviteCode(candidate).isEmpty());
        Group group = new Group(name.trim(), code, userId);
        groups.persist(group);
        members.persist(new GroupMember(group.getId(), userId, GroupRole.ADMIN, clock.instant()));
        LOG.infof("User %d created group %d", userId, group.getId());
        return toResponse(group, userId, members.listByGroup(group.getId()));
    }

    /**
     * Alle Gruppen der angemeldeten Person, älteste Mitgliedschaft zuerst.
     *
     * @param userId angemeldete Person
     * @return Gruppen mit Mitgliedern
     */
    @Transactional
    public List<GroupResponse> listMine(long userId) {
        List<Long> groupIds = members.listByUser(userId).stream().map(GroupMember::getGroupId).toList();
        if (groupIds.isEmpty()) {
            return List.of();
        }
        Map<Long, List<GroupMember>> membersByGroup = members.listByGroups(groupIds).stream()
                .collect(Collectors.groupingBy(GroupMember::getGroupId));
        Map<Long, String> names = users.findUsernames(membersByGroup.values().stream()
                .flatMap(List::stream).map(GroupMember::getUserId).collect(Collectors.toSet()));
        Map<Long, Group> groupsById = groups.list("id in ?1", groupIds).stream()
                .collect(Collectors.toMap(Group::getId, group -> group));
        return groupIds.stream()
                .map(groupsById::get)
                .filter(Objects::nonNull)
                .map(group -> toResponse(group, userId, membersByGroup.getOrDefault(group.getId(), List.of()), names))
                .toList();
    }

    /**
     * Kennzahlen zu den Gruppen einer Person, z. B. für Meilensteine.
     *
     * @param userId Person
     * @return Kennzahlen
     */
    @Transactional
    public GroupFacts facts(long userId) {
        List<Long> groupIds = members.listByUser(userId).stream().map(GroupMember::getGroupId).toList();
        if (groupIds.isEmpty()) {
            return GroupFacts.NONE;
        }
        List<GroupMember> all = members.listByGroups(groupIds);
        Map<Long, Long> sizes = all.stream()
                .collect(Collectors.groupingBy(GroupMember::getGroupId, Collectors.counting()));
        boolean founded = groups.list("id in ?1", groupIds).stream()
                .filter(group -> Objects.equals(group.getFoundedBy(), userId))
                .anyMatch(group -> sizes.getOrDefault(group.getId(), 0L) > 1);
        Set<Long> others = all.stream().map(GroupMember::getUserId).filter(id -> id != userId)
                .collect(Collectors.toSet());
        int largest = sizes.values().stream().mapToInt(Long::intValue).max().orElse(0);
        return new GroupFacts(largest, founded, others);
    }

    /**
     * Eine Gruppe, nur für Mitglieder.
     *
     * @param userId  angemeldete Person
     * @param groupId Gruppe
     * @return die Gruppe mit Mitgliedern
     * @throws ResourceNotFoundException wenn es die Gruppe nicht gibt oder die Person kein Mitglied ist
     */
    @Transactional
    public GroupResponse get(long userId, long groupId) {
        Group group = findGroupOfMember(userId, groupId);
        return toResponse(group, userId, members.listByGroup(groupId));
    }

    /**
     * Tritt einer Gruppe per Einladungscode bei.
     *
     * @param userId     angemeldete Person
     * @param inviteCode Einladungscode, Groß- und Kleinschreibung egal
     * @return die Gruppe
     * @throws ResourceNotFoundException wenn es keine Gruppe mit diesem Code gibt
     * @throws ConflictException         wenn die Person schon Mitglied ist
     */
    @Transactional
    public GroupResponse join(long userId, String inviteCode) {
        String normalized = inviteCode.replaceAll("[\\s-]", "").toUpperCase(Locale.ROOT);
        Group group = groups.findByInviteCode(normalized)
                .orElseThrow(() -> new ResourceNotFoundException("Zu diesem Code gibt es keine Gruppe."));
        if (members.findMembership(group.getId(), userId).isPresent()) {
            throw new ConflictException("Du bist schon Mitglied dieser Gruppe.");
        }
        members.persist(new GroupMember(group.getId(), userId, GroupRole.MEMBER, clock.instant()));
        LOG.infof("User %d joined group %d", userId, group.getId());
        return toResponse(group, userId, members.listByGroup(group.getId()));
    }

    /**
     * Entfernt ein Mitglied. Admins dürfen andere entfernen, jede Person darf selbst austreten.
     * Tritt die letzte Admin aus, wird das älteste Mitglied Admin; ist die Gruppe danach leer, wird sie
     * gelöscht.
     *
     * @param actorId  angemeldete Person
     * @param groupId  Gruppe
     * @param memberId Person, die entfernt werden soll
     */
    @Transactional
    public void removeMember(long actorId, long groupId, long memberId) {
        GroupMember actor = findMembership(actorId, groupId);
        if (actorId != memberId && actor.getRole() != GroupRole.ADMIN) {
            throw new ForbiddenActionException(ADMIN_ONLY);
        }
        GroupMember target = members.findMembership(groupId, memberId)
                .orElseThrow(() -> new ResourceNotFoundException("Diese Person ist kein Mitglied der Gruppe."));
        leave(target);
    }

    /**
     * Ändert die Einstellungen einer Gruppe (nur Admin).
     *
     * @param userId      angemeldete Person
     * @param groupId     Gruppe
     * @param scoringMode neuer Wertungsmodus
     * @return die geänderte Gruppe
     */
    @Transactional
    public GroupResponse updateSettings(long userId, long groupId, ScoringMode scoringMode) {
        Group group = findGroupOfAdmin(userId, groupId);
        group.setScoringMode(scoringMode);
        return toResponse(group, userId, members.listByGroup(groupId));
    }

    /**
     * Gruppenfilme, neueste zuerst. Ist TMDB nicht erreichbar und ein Film nicht zwischengespeichert, fehlt
     * nur dessen Kurzform ({@code movie = null}).
     *
     * @param userId  angemeldete Person
     * @param groupId Gruppe
     * @return Gruppenfilme
     */
    @Transactional
    public List<GroupMovieResponse> listMovies(long userId, long groupId) {
        findMembership(userId, groupId);
        List<GroupMovie> movies = groupMovies.listByGroup(groupId);
        Set<Long> adderIds = movies.stream().map(GroupMovie::getAddedBy).filter(Objects::nonNull)
                .collect(Collectors.toCollection(HashSet::new));
        Map<Long, String> names = users.findUsernames(adderIds);
        return movies.stream().map(movie -> toMovieResponse(movie, names, summaryOrNull(movie.getTmdbId())))
                .toList();
    }

    /**
     * Fügt einen Film zur Gruppe hinzu (nur Admin).
     *
     * @param userId  angemeldete Person
     * @param groupId Gruppe
     * @param tmdbId  TMDB-ID des Films
     * @return der neue Gruppenfilm
     * @throws ConflictException wenn der Film schon in der Gruppe ist
     */
    @Transactional
    public GroupMovieResponse addMovie(long userId, long groupId, long tmdbId) {
        findGroupOfAdmin(userId, groupId);
        if (groupMovies.findByGroupAndMovie(groupId, tmdbId).isPresent()) {
            throw new ConflictException("Dieser Film ist schon in der Gruppe.");
        }
        MovieSummaryResponse summary = catalog.getSummary(tmdbId);
        GroupMovie movie = new GroupMovie(groupId, tmdbId, userId);
        groupMovies.persist(movie);
        return toMovieResponse(movie, users.findUsernames(Set.of(userId)), summary);
    }

    /**
     * Entfernt einen Film aus der Gruppe (nur Admin).
     *
     * @param userId  angemeldete Person
     * @param groupId Gruppe
     * @param tmdbId  TMDB-ID des Films
     */
    @Transactional
    public void removeMovie(long userId, long groupId, long tmdbId) {
        findGroupOfAdmin(userId, groupId);
        GroupMovie movie = groupMovies.findByGroupAndMovie(groupId, tmdbId)
                .orElseThrow(() -> new ResourceNotFoundException("Dieser Film ist nicht in der Gruppe."));
        groupMovies.delete(movie);
    }

    /**
     * Räumt auf, bevor ein Konto gelöscht wird: Admin-Rolle weitergeben, leere Gruppen löschen.
     *
     * @param event Konto wird gelöscht
     */
    @Transactional
    public void onUserDeletionRequested(@Observes UserDeletionRequestedEvent event) {
        members.listByUser(event.userId()).forEach(this::leave);
    }

    private void leave(GroupMember leaving) {
        long groupId = leaving.getGroupId();
        // Austritte nacheinander, damit immer ein Admin bleibt und die letzte Person die Gruppe löscht
        groups.findById(groupId, LockModeType.PESSIMISTIC_WRITE);
        members.delete(leaving);
        members.flush();
        List<GroupMember> remaining = members.listByGroup(groupId);
        if (remaining.isEmpty()) {
            groups.deleteById(groupId);
            LOG.infof("Deleted empty group %d", groupId);
            return;
        }
        boolean hasAdmin = remaining.stream().anyMatch(member -> member.getRole() == GroupRole.ADMIN);
        if (!hasAdmin) {
            GroupMember oldest = remaining.get(0);
            oldest.setRole(GroupRole.ADMIN);
            LOG.infof("User %d is now admin of group %d", oldest.getUserId(), groupId);
        }
    }

    private MovieSummaryResponse summaryOrNull(long tmdbId) {
        try {
            return catalog.getSummary(tmdbId);
        } catch (ExternalServiceException | ResourceNotFoundException e) {
            LOG.debugf("No summary for movie %d: %s", tmdbId, e.getMessage());
            return null;
        }
    }

    private Group findGroupOfMember(long userId, long groupId) {
        findMembership(userId, groupId);
        return groups.findByIdOptional(groupId).orElseThrow(() -> new ResourceNotFoundException(GROUP_NOT_FOUND));
    }

    private Group findGroupOfAdmin(long userId, long groupId) {
        GroupMember membership = findMembership(userId, groupId);
        if (membership.getRole() != GroupRole.ADMIN) {
            throw new ForbiddenActionException(ADMIN_ONLY);
        }
        return groups.findByIdOptional(groupId).orElseThrow(() -> new ResourceNotFoundException(GROUP_NOT_FOUND));
    }

    private GroupMember findMembership(long userId, long groupId) {
        return members.findMembership(groupId, userId)
                .orElseThrow(() -> new ResourceNotFoundException(GROUP_NOT_FOUND));
    }

    private GroupResponse toResponse(Group group, long userId, List<GroupMember> groupMembers) {
        Map<Long, String> names = users.findUsernames(
                groupMembers.stream().map(GroupMember::getUserId).collect(Collectors.toSet()));
        return toResponse(group, userId, groupMembers, names);
    }

    private static GroupResponse toResponse(Group group, long userId, List<GroupMember> groupMembers,
            Map<Long, String> names) {
        List<MemberResponse> memberResponses = groupMembers.stream()
                .sorted(Comparator.comparing(GroupMember::getJoinedAt))
                .map(member -> new MemberResponse(member.getUserId(), names.get(member.getUserId()),
                        member.getRole(), member.getJoinedAt()))
                .toList();
        GroupRole myRole = groupMembers.stream().filter(member -> member.getUserId() == userId)
                .map(GroupMember::getRole).findFirst().orElse(GroupRole.MEMBER);
        return new GroupResponse(group.getId(), group.getName(), group.getInviteCode(), group.getScoringMode(),
                myRole, memberResponses, group.getCreatedAt());
    }

    private static GroupMovieResponse toMovieResponse(GroupMovie movie, Map<Long, String> names,
            MovieSummaryResponse summary) {
        Long addedBy = movie.getAddedBy();
        return new GroupMovieResponse(movie.getTmdbId(), addedBy, addedBy == null ? null : names.get(addedBy),
                movie.getCreatedAt(), summary);
    }
}
