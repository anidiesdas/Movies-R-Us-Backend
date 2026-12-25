package de.htw.kbe.gamification.entity;

import de.htw.kbe.gamification.dto.CosmeticCategory;
import de.htw.kbe.gamification.dto.Rarity;
import de.htw.kbe.gamification.dto.UnlockType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;

/**
 * Ein Teil für den Avatar. Das Starter-Set steht als Seed in den Flyway-Migrationen; das Team ändert Teile,
 * legt neue an, schaltet sie an oder aus und sortiert sie in der Verwaltung. Schlüssel und Kategorie bleiben
 * fest, weil gespeicherte Avatare sie benutzen.
 */
@Entity
@Table(name = "cosmetics")
public class Cosmetic {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, updatable = false)
    private String key;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false)
    private CosmeticCategory category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Rarity rarity;

    @Enumerated(EnumType.STRING)
    @Column(name = "unlock_type", nullable = false)
    private UnlockType unlockType;

    @ManyToOne
    @JoinColumn(name = "milestone_id")
    private Milestone milestone;

    @Column(name = "name_de", nullable = false)
    private String nameDe;

    @Column(name = "name_en", nullable = false)
    private String nameEn;

    @Column(nullable = false)
    private boolean enabled;

    @Column(name = "blocks_hair_back", nullable = false)
    private boolean blocksHairBack;

    @Column(name = "sort_order", nullable = false)
    private int sortOrder;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    /**
     * Leerer Konstruktor für Hibernate.
     */
    protected Cosmetic() {
        // für Hibernate
    }

    /**
     * Neues Teil; die übrigen Felder setzt {@link #update}.
     *
     * @param key       Schlüssel, z. B. {@code hair_popcorn_bun}
     * @param category  Ebene
     * @param sortOrder Stelle in der Kategorie
     * @param now       Zeitpunkt
     */
    public Cosmetic(String key, CosmeticCategory category, int sortOrder, Instant now) {
        this.key = key;
        this.category = category;
        this.sortOrder = sortOrder;
        this.createdAt = now;
        this.updatedAt = now;
    }

    /**
     * Ändert Seltenheit, Freischaltung, Namen und ob das Teil angeboten wird.
     *
     * @param rarity     Seltenheit
     * @param unlockType Art der Freischaltung
     * @param milestone  Meilenstein bei {@link UnlockType#MILESTONE}, sonst {@code null}
     * @param nameDe     deutscher Name
     * @param nameEn     englischer Name
     * @param enabled    ob das Teil angeboten wird
     * @param now        Zeitpunkt
     */
    public void update(Rarity rarity, UnlockType unlockType, Milestone milestone, String nameDe, String nameEn,
            boolean enabled, Instant now) {
        this.rarity = rarity;
        this.unlockType = unlockType;
        this.milestone = milestone;
        this.nameDe = nameDe;
        this.nameEn = nameEn;
        this.enabled = enabled;
        this.updatedAt = now;
    }

    /**
     * Setzt die Stelle in der Kategorie.
     *
     * @param sortOrder Stelle, kleinere zuerst
     * @param now       Zeitpunkt
     */
    public void moveTo(int sortOrder, Instant now) {
        this.sortOrder = sortOrder;
        this.updatedAt = now;
    }

    public Long getId() {
        return id;
    }

    public String getKey() {
        return key;
    }

    public CosmeticCategory getCategory() {
        return category;
    }

    public Rarity getRarity() {
        return rarity;
    }

    public UnlockType getUnlockType() {
        return unlockType;
    }

    /**
     * Meilenstein, der das Teil freischaltet.
     *
     * @return Meilenstein oder {@code null}, wenn das Teil nicht von einem Meilenstein kommt
     */
    public Milestone getMilestone() {
        return milestone;
    }

    public String getNameDe() {
        return nameDe;
    }

    public String getNameEn() {
        return nameEn;
    }

    public boolean isEnabled() {
        return enabled;
    }

    /**
     * Ob die Frisur keine Haare hinten zulässt, z. B. eine kurze Frisur.
     *
     * @return {@code true}, wenn die Ebene Haare hinten dazu leer bleiben muss
     */
    public boolean isBlockingHairBack() {
        return blocksHairBack;
    }

    /**
     * Legt fest, ob die Frisur Haare hinten sperrt. Gilt nur für {@link CosmeticCategory#HAIR_FRONT}.
     *
     * @param blocksHairBack ob die Ebene Haare hinten dazu leer bleiben muss
     */
    public void blockHairBack(boolean blocksHairBack) {
        this.blocksHairBack = blocksHairBack && category == CosmeticCategory.HAIR_FRONT;
    }

    public int getSortOrder() {
        return sortOrder;
    }
}
