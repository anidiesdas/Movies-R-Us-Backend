package de.htw.kbe.catalog.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Ein Schlagwort von TMDB, z. B. „Zeitreise“.
 */
@Entity
@Table(name = "KEYWORD")
public class KeywordEntity {

    @Id
    private Integer id;

    private String name;

    /**
     * Erstellt einen Eintrag mit TMDB-ID und Namen.
     *
     * @param id   TMDB-ID
     * @param name Name
     */
    public KeywordEntity(Integer id, String name) {
        this.id = id;
        this.name = name;
    }

    /**
     * Leerer Konstruktor für Hibernate.
     */
    public KeywordEntity() {
        // für Hibernate
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
