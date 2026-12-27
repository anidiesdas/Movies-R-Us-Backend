package de.htw.kbe.gamification.entity;

import de.htw.kbe.gamification.dto.BadgeCategory;
import de.htw.kbe.gamification.dto.MilestoneType;
import de.htw.kbe.gamification.dto.SheetMilestone;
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
 * Ein Meilenstein: eine Regel mit Zielwert, z. B. „100 Filme gesehen“. Ist er ein Abzeichen, hat er Namen
 * und eine Gruppe; er kann außerdem Avatar-Teile freischalten. Das Team pflegt die Liste in der Verwaltung.
 */
@Entity
@Table(name = "milestones")
public class Milestone {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, updatable = false)
    private String key;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MilestoneType type;

    @Column(nullable = false)
    private int target;

    @Column(nullable = false)
    private boolean badge;

    @Enumerated(EnumType.STRING)
    @Column(name = "badge_category")
    private BadgeCategory badgeCategory;

    @Column(name = "name_de")
    private String nameDe;

    @Column(name = "name_en")
    private String nameEn;

    @Column(nullable = false)
    private boolean enabled;

    @Column(nullable = false)
    private boolean hidden;

    @Column(name = "from_sheet", nullable = false)
    private boolean fromSheet;

    @Column(name = "description_de")
    private String descriptionDe;

    @Column(name = "description_en")
    private String descriptionEn;

    @Column(name = "sort_order", nullable = false)
    private int sortOrder;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    /**
     * Für Hibernate.
     */
    protected Milestone() {
        // für Hibernate
    }

    /**
     * Neuer Meilenstein; die übrigen Felder setzt {@link #update}.
     *
     * @param key       Schlüssel, z. B. {@code MOVIES_250}
     * @param sortOrder Stelle in der Anzeige
     * @param now       Zeitpunkt
     */
    public Milestone(String key, int sortOrder, Instant now) {
        this.key = key;
        this.sortOrder = sortOrder;
        this.createdAt = now;
        this.updatedAt = now;
    }

    /**
     * Ändert Regel, Ziel, Abzeichen und Namen.
     *
     * @param type          Regel
     * @param target        Zielwert ab 1
     * @param badgeCategory Gruppe, wenn der Meilenstein ein Abzeichen ist, sonst {@code null}
     * @param nameDe        deutscher Name oder {@code null}
     * @param nameEn        englischer Name oder {@code null}
     * @param enabled       ob er gilt
     * @param now           Zeitpunkt
     */
    public void update(MilestoneType type, int target, BadgeCategory badgeCategory, String nameDe, String nameEn,
            boolean enabled, Instant now) {
        this.type = type;
        this.target = target;
        this.badge = badgeCategory != null;
        this.badgeCategory = badgeCategory;
        this.nameDe = nameDe;
        this.nameEn = nameEn;
        this.enabled = enabled;
        this.updatedAt = now;
    }

    /**
     * Übernimmt einen Meilenstein aus dem Google Sheet. War er noch nicht aus dem Sheet, wird er eingeschaltet;
     * sonst bleibt er so, wie ihn die Verwaltung geschaltet hat.
     *
     * @param sheet Zeile aus dem Sheet mit ihrer Regel
     * @param now   Zeitpunkt
     */
    public void applySheet(SheetMilestone sheet, Instant now) {
        update(sheet.type(), sheet.target(), sheet.category(), sheet.titleDe(), sheet.titleEn(),
                enabled || !fromSheet, now);
        this.fromSheet = true;
        this.hidden = sheet.hidden();
        this.descriptionDe = sheet.requirementDe();
        this.descriptionEn = sheet.requirementEn();
    }

    /**
     * Schaltet einen Meilenstein aus, der nicht mehr im Google Sheet steht.
     *
     * @param now Zeitpunkt
     */
    public void leaveSheet(Instant now) {
        this.fromSheet = false;
        this.enabled = false;
        this.updatedAt = now;
    }

    /**
     * Setzt die Stelle in der Anzeige.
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

    public MilestoneType getType() {
        return type;
    }

    public int getTarget() {
        return target;
    }

    public boolean isBadge() {
        return badge;
    }

    public BadgeCategory getBadgeCategory() {
        return badgeCategory;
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

    public boolean isHidden() {
        return hidden;
    }

    public boolean isFromSheet() {
        return fromSheet;
    }

    public String getDescriptionDe() {
        return descriptionDe;
    }

    public String getDescriptionEn() {
        return descriptionEn;
    }

    public int getSortOrder() {
        return sortOrder;
    }
}
