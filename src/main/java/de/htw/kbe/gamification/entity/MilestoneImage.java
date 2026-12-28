package de.htw.kbe.gamification.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

/**
 * Hochgeladenes Icon eines Meilensteins (WebP oder PNG). Ohne eigenes Icon zeigt das Frontend sein mitgeliefertes.
 */
@Entity
@Table(name = "milestone_images")
public class MilestoneImage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "milestone_id", nullable = false, updatable = false)
    private long milestoneId;

    @Column(name = "content_type", nullable = false)
    private String contentType;

    @Column(nullable = false)
    private byte[] data;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    /**
     * Für Hibernate.
     */
    protected MilestoneImage() {
        // für Hibernate
    }

    /**
     * Neues Icon.
     *
     * @param milestoneId Meilenstein
     * @param now        Zeitpunkt
     */
    public MilestoneImage(long milestoneId, Instant now) {
        this.milestoneId = milestoneId;
        this.createdAt = now;
        this.updatedAt = now;
    }

    /**
     * Ersetzt das Icon.
     *
     * @param contentType {@code image/webp} oder {@code image/png}
     * @param data        Bilddaten
     * @param now         Zeitpunkt, dient auch als Version für den Browser-Cache
     */
    public void replace(String contentType, byte[] data, Instant now) {
        this.contentType = contentType;
        this.data = data.clone();
        this.updatedAt = now;
    }

    public String getContentType() {
        return contentType;
    }

    /**
     * Bilddaten.
     *
     * @return Kopie der Daten
     */
    public byte[] getData() {
        return data.clone();
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
