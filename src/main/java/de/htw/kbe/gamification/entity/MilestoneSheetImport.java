package de.htw.kbe.gamification.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

/**
 * Eine Übertragung des Meilenstein-Sheets in die Datenbank.
 */
@Entity
@Table(name = "milestone_sheet_imports")
public class MilestoneSheetImport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, updatable = false)
    private String checksum;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    /**
     * Für Hibernate.
     */
    protected MilestoneSheetImport() {
        // für Hibernate
    }

    /**
     * Neue Übertragung.
     *
     * @param checksum Prüfsumme der übertragenen Dateien
     * @param now      Zeitpunkt
     */
    public MilestoneSheetImport(String checksum, Instant now) {
        this.checksum = checksum;
        this.createdAt = now;
    }

    public Long getId() {
        return id;
    }

    public String getChecksum() {
        return checksum;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
