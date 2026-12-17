package de.htw.kbe.group.repository;

import de.htw.kbe.group.entity.GroupMember;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Zugriff auf die Mitgliedschaften.
 */
@ApplicationScoped
public class GroupMemberRepository implements PanacheRepository<GroupMember> {

    private static final String JOINED_AT = "joinedAt";

    /**
     * Mitgliedschaft einer Person in einer Gruppe.
     *
     * @param groupId Gruppe
     * @param userId  Person
     * @return Mitgliedschaft, falls die Person Mitglied ist
     */
    public Optional<GroupMember> findMembership(long groupId, long userId) {
        return find("groupId = ?1 and userId = ?2", groupId, userId).firstResultOptional();
    }

    /**
     * Mitglieder mehrerer Gruppen, älteste Mitgliedschaft zuerst.
     *
     * @param groupIds Gruppen
     * @return Mitgliedschaften
     */
    public List<GroupMember> listByGroups(Collection<Long> groupIds) {
        return list("groupId in ?1", Sort.by(JOINED_AT).and("id"), groupIds);
    }

    /**
     * Mitglieder einer Gruppe, älteste Mitgliedschaft zuerst.
     *
     * @param groupId Gruppe
     * @return Mitgliedschaften
     */
    public List<GroupMember> listByGroup(long groupId) {
        return list("groupId", Sort.by(JOINED_AT).and("id"), groupId);
    }

    /**
     * Alle Mitgliedschaften einer Person.
     *
     * @param userId Person
     * @return Mitgliedschaften
     */
    public List<GroupMember> listByUser(long userId) {
        return list("userId", Sort.by(JOINED_AT), userId);
    }
}
