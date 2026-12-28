package de.htw.kbe.gamification.entity;

import de.htw.kbe.gamification.dto.AvatarFace;
import de.htw.kbe.gamification.dto.EyeColor;
import de.htw.kbe.gamification.dto.HairColor;
import de.htw.kbe.gamification.dto.SkinTone;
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
 * Avatar einer Person: nur die Auswahl der Teile je Kategorie und die Haut- und Haarfarbe, gezeichnet und
 * gefärbt wird im Frontend.
 *
 * <p>Eine Person kann mehrere Avatare speichern; genau einer ist aktiv und ihr Profilbild.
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

    @Enumerated(EnumType.STRING)
    @Column(name = "skin_tone", nullable = false)
    private SkinTone skinTone = SkinTone.SKIN_3;

    @Enumerated(EnumType.STRING)
    @Column(name = "hair_color", nullable = false)
    private HairColor hairColor = HairColor.DARK_BROWN;

    @Enumerated(EnumType.STRING)
    @Column(name = "eye_color", nullable = false)
    private EyeColor eyeColor = EyeColor.DARK_BROWN;

    @Column(name = "eye_height", nullable = false)
    private int eyeHeight;

    @Column(name = "eye_spacing", nullable = false)
    private int eyeSpacing;

    @Column(name = "eye_size", nullable = false)
    private int eyeSize;

    @Column(name = "brow_height", nullable = false)
    private int browHeight;

    @Column(name = "brow_spacing", nullable = false)
    private int browSpacing;

    @Column(name = "brow_size", nullable = false)
    private int browSize;

    @Column(name = "nose_height", nullable = false)
    private int noseHeight;

    @Column(name = "nose_size", nullable = false)
    private int noseSize;

    @Column(name = "mouth_height", nullable = false)
    private int mouthHeight;

    @Column(name = "mouth_size", nullable = false)
    private int mouthSize;

    @Column(name = "glasses_height", nullable = false)
    private int glassesHeight;

    @Column(name = "glasses_size", nullable = false)
    private int glassesSize;

    @Column(nullable = false)
    private boolean active;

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
     * ID des Avatars.
     *
     * @return ID, {@code null} vor dem ersten Speichern
     */
    public Long getId() {
        return id;
    }

    /**
     * Person, der der Avatar gehört.
     *
     * @return ID der Person
     */
    public long getUserId() {
        return userId;
    }

    /**
     * Ob der Avatar das Profilbild ist.
     *
     * @return {@code true} für den aktiven Avatar
     */
    public boolean isActive() {
        return active;
    }

    /**
     * Macht den Avatar zum Profilbild oder nimmt ihm diese Rolle.
     *
     * @param active {@code true} für das Profilbild
     */
    public void setActive(boolean active) {
        this.active = active;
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
     * Wählt Haut-, Haar- und Augenfarbe.
     *
     * @param skinTone  Hautfarbe für Körper und Nase
     * @param hairColor Haarfarbe für Frisur und Haare hinten
     * @param eyeColor  Augenfarbe für die Iris der Augen
     */
    public void color(SkinTone skinTone, HairColor hairColor, EyeColor eyeColor) {
        this.skinTone = skinTone;
        this.hairColor = hairColor;
        this.eyeColor = eyeColor;
    }

    /**
     * Hautfarbe.
     *
     * @return Hautfarbe für Körper und Nase
     */
    public SkinTone getSkinTone() {
        return skinTone;
    }

    /**
     * Haarfarbe.
     *
     * @return Haarfarbe für Frisur und Haare hinten
     */
    public HairColor getHairColor() {
        return hairColor;
    }

    /**
     * Augenfarbe.
     *
     * @return Augenfarbe für die Iris der Augen
     */
    public EyeColor getEyeColor() {
        return eyeColor;
    }

    /**
     * Stellt Augen, Augenbrauen, Nase, Mund und Brille ein.
     *
     * @param face vollständige Einstellungen, je Stufe 1 bis 3
     */
    public void adjustFace(AvatarFace face) {
        this.eyeHeight = face.eyeHeight();
        this.eyeSpacing = face.eyeSpacing();
        this.eyeSize = face.eyeSize();
        this.browHeight = face.browHeight();
        this.browSpacing = face.browSpacing();
        this.browSize = face.browSize();
        this.noseHeight = face.noseHeight();
        this.noseSize = face.noseSize();
        this.mouthHeight = face.mouthHeight();
        this.mouthSize = face.mouthSize();
        this.glassesHeight = face.glassesHeight();
        this.glassesSize = face.glassesSize();
    }

    /**
     * Einstellungen von Augen, Augenbrauen, Nase, Mund und Brille.
     *
     * @return je Stufe 1 bis 3
     */
    public AvatarFace getFace() {
        return new AvatarFace(eyeHeight, eyeSpacing, eyeSize, browHeight, browSpacing, browSize, noseHeight, noseSize,
                mouthHeight, mouthSize, glassesHeight, glassesSize);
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
