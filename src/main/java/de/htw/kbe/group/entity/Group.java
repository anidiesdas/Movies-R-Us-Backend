package de.htw.kbe.group.entity;

import de.htw.kbe.group.dto.ScoringMode;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

/**
 * Eine Gruppe, der man per Einladungscode beitritt.
 */
@Entity
@Table(name = "groups")
public class Group {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(name = "invite_code", nullable = false, unique = true)
    private String inviteCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "scoring_mode", nullable = false)
    private ScoringMode scoringMode = ScoringMode.ALL_MOVIES;

    @Column(name = "founded_by", updatable = false)
    private Long foundedBy;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    /**
     * Leerer Konstruktor für Hibernate.
     */
    protected Group() {
        // für Hibernate
    }

    /**
     * Erstellt eine Gruppe.
     *
     * @param name       Name
     * @param inviteCode Einladungscode
     * @param foundedBy  Person, die sie gründet
     */
    public Group(String name, String inviteCode, long foundedBy) {
        this.name = name;
        this.inviteCode = inviteCode;
        this.foundedBy = foundedBy;
    }

    public Long getFoundedBy() {
        return foundedBy;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getInviteCode() {
        return inviteCode;
    }

    public ScoringMode getScoringMode() {
        return scoringMode;
    }

    public void setScoringMode(ScoringMode scoringMode) {
        this.scoringMode = scoringMode;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
