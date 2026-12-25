package de.htw.kbe.gamification.entity;

import de.htw.kbe.gamification.dto.XpSource;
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
 * Eine Gutschrift von Erfahrungspunkten. Je Person, Quelle und Referenz gibt es höchstens eine.
 */
@Entity
@Table(name = "xp_events")
public class XpEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false, updatable = false)
    private long userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false)
    private XpSource source;

    @Column(name = "source_ref", nullable = false, updatable = false)
    private String sourceRef;

    @Column(nullable = false, updatable = false)
    private int points;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    /**
     * Leerer Konstruktor für Hibernate.
     */
    protected XpEvent() {
        // für Hibernate
    }

    /**
     * Erstellt eine Gutschrift.
     *
     * @param userId    Person
     * @param source    Quelle
     * @param sourceRef Referenz innerhalb der Quelle, z. B. die ID eines Eintrags
     * @param points    Punkte, 0 wenn ein Tageslimit erreicht ist
     * @param createdAt Zeitpunkt der Gutschrift
     */
    public XpEvent(long userId, XpSource source, String sourceRef, int points, Instant createdAt) {
        this.userId = userId;
        this.source = source;
        this.sourceRef = sourceRef;
        this.points = points;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public long getUserId() {
        return userId;
    }

    public XpSource getSource() {
        return source;
    }

    public String getSourceRef() {
        return sourceRef;
    }

    public int getPoints() {
        return points;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
