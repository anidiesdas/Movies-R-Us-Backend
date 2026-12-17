package de.htw.kbe.group.repository;

import de.htw.kbe.group.entity.Group;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.Optional;

/**
 * Zugriff auf die Gruppen.
 */
@ApplicationScoped
public class GroupRepository implements PanacheRepository<Group> {

    /**
     * Sucht eine Gruppe über den Einladungscode.
     *
     * @param inviteCode Einladungscode in Großbuchstaben
     * @return die Gruppe, falls vorhanden
     */
    public Optional<Group> findByInviteCode(String inviteCode) {
        return find("inviteCode", inviteCode).firstResultOptional();
    }
}
