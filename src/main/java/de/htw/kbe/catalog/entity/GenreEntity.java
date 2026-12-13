package de.htw.kbe.catalog.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "GENRE")
public class GenreEntity {

    @Id
    private Integer id;

    private String name;

    public GenreEntity(String name, int id) {
        this.name = name;
        this.id = id;
    }

    public GenreEntity() {

    }

    public int getId() {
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
