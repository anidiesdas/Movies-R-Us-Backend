package de.htw.kbe.catalog.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import org.hibernate.annotations.CreationTimestamp;

/**
 * Ein Stichwort von TMDB, z. B. „Zeitreise“.
 */
@Entity
@Table(name = "keywords")
public class Keyword {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tmdb_id", nullable = false, unique = true)
    private int tmdbId;

    @Column(nullable = false)
    private String name;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    /**
     * Leerer Konstruktor für Hibernate.
     */
    protected Keyword() {
        // für Hibernate
    }

    /**
     * Erstellt ein Stichwort.
     *
     * @param tmdbId Stichwort-ID bei TMDB
     * @param name   Name
     */
    public Keyword(int tmdbId, String name) {
        this.tmdbId = tmdbId;
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    public int getTmdbId() {
        return tmdbId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
