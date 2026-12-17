package de.htw.kbe.catalog.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Ein Filmgenre von TMDB.
 */
@Entity
@Table(name = "GENRE")
public class GenreEntity {

    @Id
    private int id;

    private String name;

    /**
     * Erstellt ein Genre mit Namen und TMDB-ID.
     *
     * @param name Name
     * @param id   TMDB-ID
     */
    public GenreEntity(String name, int id) {
        this.name = name;
        this.id = id;
    }

    /**
     * Leerer Konstruktor für Hibernate.
     */
    public GenreEntity() {
        // für Hibernate
    }

    public long getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
