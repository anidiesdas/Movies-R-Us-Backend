package de.htw.kbe.group.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import org.hibernate.annotations.CreationTimestamp;

/**
 * Ein Film, den die Gruppe gemeinsam schauen will. Die TMDB-ID hat bewusst keinen Fremdschlüssel auf
 * den Zwischenspeicher {@code movies}.
 */
@Entity
@Table(name = "group_movies")
public class GroupMovie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "group_id", nullable = false)
    private long groupId;

    @Column(name = "tmdb_id", nullable = false)
    private long tmdbId;

    @Column(name = "added_by")
    private Long addedBy;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    /**
     * Leerer Konstruktor für Hibernate.
     */
    protected GroupMovie() {
        // für Hibernate
    }

    /**
     * Erstellt einen Gruppenfilm.
     *
     * @param groupId Gruppe
     * @param tmdbId  TMDB-ID des Films
     * @param addedBy Person, die ihn hinzugefügt hat
     */
    public GroupMovie(long groupId, long tmdbId, Long addedBy) {
        this.groupId = groupId;
        this.tmdbId = tmdbId;
        this.addedBy = addedBy;
    }

    public long getGroupId() {
        return groupId;
    }

    public long getTmdbId() {
        return tmdbId;
    }

    public Long getAddedBy() {
        return addedBy;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
