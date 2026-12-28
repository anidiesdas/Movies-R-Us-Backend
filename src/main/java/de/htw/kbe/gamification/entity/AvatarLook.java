package de.htw.kbe.gamification.entity;

import de.htw.kbe.gamification.dto.HairColor;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/**
 * Gespeichertes Outfit einer Person: Haare, Kleidung, Schuhe und Zubehör mit Haarfarbe unter einem Namen.
 */
@Entity
@Table(name = "avatar_looks")
public class AvatarLook {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false, updatable = false)
    private long userId;

    @Column(nullable = false)
    private String name;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false, columnDefinition = "jsonb")
    private Map<String, String> parts = new HashMap<>();

    @Enumerated(EnumType.STRING)
    @Column(name = "hair_color", nullable = false)
    private HairColor hairColor;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    /**
     * Leerer Konstruktor für Hibernate.
     */
    protected AvatarLook() {
        // für Hibernate
    }

    /**
     * Erstellt ein Outfit.
     *
     * @param userId    Person
     * @param name      Name, schon getrimmt
     * @param parts     Schlüssel des Cosmetics je Name der Kategorie
     * @param hairColor Haarfarbe für Frisur, Haare hinten und Augenbrauen
     */
    public AvatarLook(long userId, String name, Map<String, String> parts, HairColor hairColor) {
        this.userId = userId;
        this.name = name;
        this.parts = new HashMap<>(parts);
        this.hairColor = hairColor;
    }

    /**
     * ID.
     *
     * @return ID
     */
    public Long getId() {
        return id;
    }

    /**
     * Name.
     *
     * @return Name
     */
    public String getName() {
        return name;
    }

    /**
     * Teile je Kategorie.
     *
     * @return Schlüssel des Cosmetics je Name der Kategorie
     */
    public Map<String, String> getParts() {
        return Map.copyOf(parts);
    }

    /**
     * Haarfarbe.
     *
     * @return Haarfarbe
     */
    public HairColor getHairColor() {
        return hairColor;
    }

    /**
     * Gespeichert am.
     *
     * @return Zeitpunkt
     */
    public Instant getCreatedAt() {
        return createdAt;
    }
}
