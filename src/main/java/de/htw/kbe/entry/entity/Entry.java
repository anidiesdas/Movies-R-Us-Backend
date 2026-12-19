package de.htw.kbe.entry.entity;

import de.htw.kbe.entry.dto.EntryStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

/**
 * Ein Film in der eigenen Liste. Je Person und Film gibt es höchstens einen Eintrag.
 */
@Entity
@Table(name = "entries")
public class Entry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false, updatable = false)
    private long userId;

    @Column(name = "tmdb_id", nullable = false, updatable = false)
    private long tmdbId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EntryStatus status;

    @Column(precision = 2, scale = 1)
    private BigDecimal rating;

    @Column(name = "watched_at")
    private Instant watchedAt;

    @Column(name = "rewatch_count", nullable = false)
    private int rewatchCount;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(nullable = false, columnDefinition = "text[]")
    private List<String> tags = new ArrayList<>();

    @Version
    @Column(nullable = false)
    private long version;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    /**
     * Leerer Konstruktor für Hibernate.
     */
    protected Entry() {
        // für Hibernate
    }

    /**
     * Erstellt einen Eintrag.
     *
     * @param userId Person
     * @param tmdbId TMDB-ID des Films
     */
    public Entry(long userId, long tmdbId) {
        this.userId = userId;
        this.tmdbId = tmdbId;
    }

    public Long getId() {
        return id;
    }

    public long getUserId() {
        return userId;
    }

    public long getTmdbId() {
        return tmdbId;
    }

    public EntryStatus getStatus() {
        return status;
    }

    public void setStatus(EntryStatus status) {
        this.status = status;
    }

    public BigDecimal getRating() {
        return rating;
    }

    public void setRating(BigDecimal rating) {
        this.rating = rating;
    }

    public Instant getWatchedAt() {
        return watchedAt;
    }

    public void setWatchedAt(Instant watchedAt) {
        this.watchedAt = watchedAt;
    }

    public int getRewatchCount() {
        return rewatchCount;
    }

    /**
     * Merkt, dass der Film nochmal gesehen wurde. Der Gesehen-Zeitpunkt ist danach das letzte Schauen.
     *
     * @param at Zeitpunkt des erneuten Schauens
     */
    public void markRewatched(Instant at) {
        rewatchCount++;
        if (watchedAt == null || at.isAfter(watchedAt)) {
            watchedAt = at;
        }
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = new ArrayList<>(tags);
    }

    public long getVersion() {
        return version;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
