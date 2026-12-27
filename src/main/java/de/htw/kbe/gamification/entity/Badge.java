package de.htw.kbe.gamification.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

/**
 * Ein Meilenstein, den eine Person erreicht hat. Die Tabelle heißt weiter {@code badges}; sie enthält auch
 * Meilensteine, die kein Abzeichen sind, außer „Level erreicht“, das aus dem Level folgt.
 */
@Entity
@Table(name = "badges")
public class Badge {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false, updatable = false)
    private long userId;

    @Column(name = "badge_key", nullable = false, updatable = false)
    private String key;

    @Column(name = "earned_at", nullable = false, updatable = false)
    private Instant earnedAt;

    @Column(name = "pin_position")
    private Integer pinPosition;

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
     * @param key      Schlüssel des Meilensteins
     * @param earnedAt Zeitpunkt
     */
    public Badge(long userId, String key, Instant earnedAt) {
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

    public String getKey() {
        return key;
    }

    public Instant getEarnedAt() {
        return earnedAt;
    }

    public Integer getPinPosition() {
        return pinPosition;
    }
}
