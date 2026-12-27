package de.htw.kbe.gamification.entity;

import de.htw.kbe.gamification.dto.BadgeKey;
import de.htw.kbe.gamification.dto.CosmeticCategory;
import de.htw.kbe.gamification.dto.Rarity;
import de.htw.kbe.gamification.dto.UnlockType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Ein Teil für den Avatar. Die Liste steht als Seed in den Flyway-Migrationen und wird nur gelesen.
 */
@Entity
@Table(name = "cosmetics")
public class Cosmetic {

    @Id
    private Long id;

    @Column(nullable = false, updatable = false)
    private String key;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false)
    private CosmeticCategory category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false)
    private Rarity rarity;

    @Enumerated(EnumType.STRING)
    @Column(name = "unlock_type", nullable = false, updatable = false)
    private UnlockType unlockType;

    @Column(name = "unlock_value", updatable = false)
    private Integer unlockValue;

    @Enumerated(EnumType.STRING)
    @Column(name = "unlock_badge", updatable = false)
    private BadgeKey unlockBadge;

    /**
     * Leerer Konstruktor für Hibernate.
     */
    protected Cosmetic() {
        // für Hibernate
    }

    /**
     * Schlüssel.
     *
     * @return z. B. {@code hair_popcorn_bun}
     */
    public String getKey() {
        return key;
    }

    /**
     * Kategorie.
     *
     * @return Kategorie
     */
    public CosmeticCategory getCategory() {
        return category;
    }

    /**
     * Seltenheit.
     *
     * @return Seltenheit
     */
    public Rarity getRarity() {
        return rarity;
    }

    /**
     * Art der Freischaltung.
     *
     * @return Art
     */
    public UnlockType getUnlockType() {
        return unlockType;
    }

    /**
     * Wert der Freischaltung, z. B. das Level.
     *
     * @return Wert oder {@code null}
     */
    public Integer getUnlockValue() {
        return unlockValue;
    }

    /**
     * Abzeichen, das dieses Teil freischaltet.
     *
     * @return Abzeichen oder {@code null}, wenn das Teil nicht von einem Abzeichen kommt
     */
    public BadgeKey getUnlockBadge() {
        return unlockBadge;
    }
}
