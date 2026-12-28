package de.htw.kbe.discovery.entity;

import de.htw.kbe.discovery.dto.TasteCategory;
import de.htw.kbe.discovery.dto.TasteWeight;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/**
 * Letzter berechneter Stand des Geschmacksprofils einer Person.
 */
@Entity
@Table(name = "taste_profiles")
public class TasteProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false, updatable = false, unique = true)
    private long userId;

    @Column(nullable = false)
    @JdbcTypeCode(SqlTypes.JSON)
    private Map<TasteCategory, Map<String, TasteWeight>> weights = new EnumMap<>(TasteCategory.class);

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    /**
     * Für Hibernate.
     */
    protected TasteProfile() {
        // für Hibernate
    }

    /**
     * Neues Profil.
     *
     * @param userId    Person
     * @param createdAt Zeitpunkt
     */
    public TasteProfile(long userId, Instant createdAt) {
        this.userId = userId;
        this.createdAt = createdAt;
        this.updatedAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public long getUserId() {
        return userId;
    }

    /**
     * Gewichte je Art und Schlüssel.
     *
     * @return unveränderliche Kopie
     */
    public Map<TasteCategory, Map<String, TasteWeight>> getWeights() {
        Map<TasteCategory, Map<String, TasteWeight>> copy = new EnumMap<>(TasteCategory.class);
        weights.forEach((category, values) -> copy.put(category, Map.copyOf(values)));
        return copy;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    /**
     * Ersetzt alle Gewichte durch einen neu berechneten Stand.
     *
     * @param weights   Gewichte je Art und Schlüssel
     * @param updatedAt Zeitpunkt der Berechnung
     */
    public void replaceWeights(Map<TasteCategory, Map<String, TasteWeight>> weights, Instant updatedAt) {
        Map<TasteCategory, Map<String, TasteWeight>> copy = new EnumMap<>(TasteCategory.class);
        weights.forEach((category, values) -> copy.put(category, new HashMap<>(values)));
        this.weights = copy;
        this.updatedAt = updatedAt;
    }
}
