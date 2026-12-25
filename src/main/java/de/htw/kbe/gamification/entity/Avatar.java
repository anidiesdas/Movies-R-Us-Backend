package de.htw.kbe.gamification.entity;

import de.htw.kbe.gamification.dto.AvatarFace;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
 * Avatar einer Person: nur die Auswahl der Teile je Kategorie, gezeichnet wird im Frontend.
 */
@Entity
@Table(name = "avatars")
public class Avatar {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false, updatable = false)
    private long userId;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false, columnDefinition = "jsonb")
    private Map<String, String> parts = new HashMap<>();

    @Column(name = "eye_height", nullable = false)
    private int eyeHeight;

    @Column(name = "eye_spacing", nullable = false)
    private int eyeSpacing;

    @Column(name = "eye_size", nullable = false)
    private int eyeSize;

    @Column(name = "nose_height", nullable = false)
    private int noseHeight;

    @Column(name = "nose_size", nullable = false)
    private int noseSize;

    @Column(name = "mouth_height", nullable = false)
    private int mouthHeight;

    @Column(name = "mouth_size", nullable = false)
    private int mouthSize;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    /**
     * Leerer Konstruktor für Hibernate.
     */
    protected Avatar() {
        // für Hibernate
    }

    /**
     * Erstellt einen Avatar.
     *
     * @param userId Person
     */
    public Avatar(long userId) {
        this.userId = userId;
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
     * Ersetzt die Teile.
     *
     * @param parts     Schlüssel des Cosmetics je Name der Kategorie
     * @param updatedAt Zeitpunkt der Änderung
     */
    public void replaceParts(Map<String, String> parts, Instant updatedAt) {
        this.parts = new HashMap<>(parts);
        this.updatedAt = updatedAt;
    }

    /**
     * Stellt Augen, Nase und Mund ein.
     *
     * @param face vollständige Einstellungen, je Stufe 1 bis 3
     */
    public void adjustFace(AvatarFace face) {
        this.eyeHeight = face.eyeHeight();
        this.eyeSpacing = face.eyeSpacing();
        this.eyeSize = face.eyeSize();
        this.noseHeight = face.noseHeight();
        this.noseSize = face.noseSize();
        this.mouthHeight = face.mouthHeight();
        this.mouthSize = face.mouthSize();
    }

    /**
     * Einstellungen von Augen, Nase und Mund.
     *
     * @return je Stufe 1 bis 3
     */
    public AvatarFace getFace() {
        return new AvatarFace(eyeHeight, eyeSpacing, eyeSize, noseHeight, noseSize, mouthHeight, mouthSize);
    }

    /**
     * Zuletzt geändert.
     *
     * @return Zeitpunkt
     */
    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
