package de.htw.kbe.gamification.entity;

import de.htw.kbe.gamification.dto.CosmeticCategory;
import de.htw.kbe.gamification.dto.CosmeticPlacement;
import de.htw.kbe.gamification.dto.HairLength;
import de.htw.kbe.gamification.dto.HairShape;
import de.htw.kbe.gamification.dto.HairTexture;
import de.htw.kbe.gamification.dto.HairTraits;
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

    @Enumerated(EnumType.STRING)
    @Column(name = "hair_length")
    private HairLength hairLength;

    @Enumerated(EnumType.STRING)
    @Column(name = "hair_texture")
    private HairTexture hairTexture;

    @Enumerated(EnumType.STRING)
    @Column(name = "hair_shape")
    private HairShape hairShape;

    @Column(name = "placement_height", nullable = false)
    private int placementHeight;

    @Column(name = "placement_size", nullable = false)
    private int placementSize = CosmeticPlacement.AS_DRAWN.size();

    @Column(name = "placement_spacing", nullable = false)
    private int placementSpacing;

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

    /**
     * Merkmale der Frisur zum Filtern.
     *
     * @return Länge, Struktur und Form; {@code null} bei anderen Ebenen oder wenn noch keine gesetzt sind
     */
    public HairTraits getHairTraits() {
        return hairLength == null || hairShape == null ? null : new HairTraits(hairLength, hairTexture, hairShape);
    }

    /**
     * Setzt die Merkmale der Frisur. Gilt nur für {@link CosmeticCategory#HAIR_FRONT}.
     *
     * @param traits Länge, Struktur und Form; {@code null} entfernt sie
     */
    public void describeHair(HairTraits traits) {
        boolean hair = traits != null && category == CosmeticCategory.HAIR_FRONT;
        this.hairLength = hair ? traits.length() : null;
        this.hairTexture = hair ? traits.texture() : null;
        this.hairShape = hair ? traits.shape() : null;
    }

    /**
     * Feinjustierung für Stufe 2 der Regler.
     *
     * @return Höhe, Größe und Abstand; bei Ebenen ohne Regler wie gezeichnet
     */
    public CosmeticPlacement getPlacement() {
        return new CosmeticPlacement(placementHeight, placementSize, placementSpacing);
    }

    /**
     * Setzt die Feinjustierung. Gilt nur für Ebenen mit Reglern, der Abstand nur für Augen und Augenbrauen.
     *
     * @param placement Höhe, Größe und Abstand; {@code null} lässt alles, wie es ist
     */
    public void place(CosmeticPlacement placement) {
        if (placement == null || !CosmeticPlacement.ADJUSTABLE.contains(category)) {
            return;
        }
        this.placementHeight = placement.height();
        this.placementSize = placement.size();
        this.placementSpacing = CosmeticPlacement.WITH_SPACING.contains(category) ? placement.spacing() : 0;
    }

    public int getSortOrder() {
        return sortOrder;
    }
}
