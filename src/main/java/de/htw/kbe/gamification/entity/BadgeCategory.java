package de.htw.kbe.gamification.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

/**
 * Kategorie, in der das Frontend Abzeichen als Sammlung anzeigt. Der Schlüssel bleibt fest, die Namen lassen
 * sich ändern.
 */
@Entity
@Table(name = "badge_categories")
public class BadgeCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, updatable = false)
    private String key;

    @Column(name = "name_de", nullable = false)
    private String nameDe;

    @Column(name = "name_en", nullable = false)
    private String nameEn;

    /** Name im Google Sheet; bleibt beim Umbenennen, damit das Sheet die Kategorie weiter findet. */
    @Column(name = "sheet_name", nullable = false, updatable = false)
    private String sheetName;

    @Column(name = "sort_order", nullable = false)
    private int sortOrder;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    /**
     * Für Hibernate.
     */
    protected BadgeCategory() {
        // für Hibernate
    }

    /**
     * Neue Kategorie.
     *
     * @param key       Schlüssel, z. B. {@code GENRES}
     * @param nameDe    deutscher Name
     * @param nameEn    englischer Name
     * @param sortOrder Stelle in der Anzeige
     * @param now       Zeitpunkt
     */
    public BadgeCategory(String key, String nameDe, String nameEn, int sortOrder, Instant now) {
        this.key = key;
        this.nameDe = nameDe;
        this.nameEn = nameEn;
        this.sheetName = nameDe;
        this.sortOrder = sortOrder;
        this.createdAt = now;
        this.updatedAt = now;
    }

    /**
     * Ändert die Namen.
     *
     * @param nameDe deutscher Name
     * @param nameEn englischer Name
     * @param now    Zeitpunkt
     */
    public void rename(String nameDe, String nameEn, Instant now) {
        this.nameDe = nameDe;
        this.nameEn = nameEn;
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

    public String getNameDe() {
        return nameDe;
    }

    public String getNameEn() {
        return nameEn;
    }

    public int getSortOrder() {
        return sortOrder;
    }
}
