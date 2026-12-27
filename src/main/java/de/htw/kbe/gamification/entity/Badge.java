package de.htw.kbe.gamification.entity;

import de.htw.kbe.gamification.dto.BadgeKey;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

/**
 * Ein Abzeichen, das eine Person bekommen hat.
 */
@Entity
@Table(name = "badges")
public class Badge {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false, updatable = false)
    private long userId;

    @Enumerated(EnumType.STRING)
    @Column(name = "badge_key", nullable = false, updatable = false)
    private BadgeKey key;

    @Column(name = "earned_at", nullable = false, updatable = false)
    private Instant earnedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    /**
     * Für Hibernate.
     */
    protected Badge() {
        // für Hibernate
    }

    /**
     * Neues Abzeichen.
     *
     * @param userId   Person
     * @param key      Abzeichen
     * @param earnedAt Zeitpunkt
     */
    public Badge(long userId, BadgeKey key, Instant earnedAt) {
        this.userId = userId;
        this.key = key;
        this.earnedAt = earnedAt;
        this.createdAt = earnedAt;
    }

    public Long getId() {
        return id;
    }

    public long getUserId() {
        return userId;
    }

    public BadgeKey getKey() {
        return key;
    }

    public Instant getEarnedAt() {
        return earnedAt;
    }
}
