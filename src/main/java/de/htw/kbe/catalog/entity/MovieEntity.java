package de.htw.kbe.catalog.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * Ein Film aus TMDB, lokal zwischengespeichert.
 */
@Entity
@Table(name = "MOVIE")
public class MovieEntity {

    @Id
    @Column(name = "tmdb_id")
    private Long tmdbId;

    @Column(nullable = false)
    private String title;
    private String originalTitle;

    private LocalDate releaseDate;
    private Integer runTime;
    private String posterPath;
    private Double voteAverage;
    private String fskRating;
    private LocalDateTime lastFetchedAt;

    @Column(columnDefinition = "TEXT")
    private String overview;

    @ManyToMany
    @JoinTable(name = "movie_genre",
            joinColumns = @JoinColumn(name = "movie_id"),
            inverseJoinColumns = @JoinColumn(name = "genre_id"))
    private Set<GenreEntity> genres = new HashSet<>();

    @ManyToMany
    @JoinTable(name = "movie_keyword",
            joinColumns = @JoinColumn(name = "movie_id"),
            inverseJoinColumns = @JoinColumn(name = "keyword_id"))
    private Set<KeywordEntity> keyword = new HashSet<>();

    /**
     * Erstellt einen Film mit allen Feldern.
     *
     * @param keyword       Schlagwörter
     * @param tmdbId        TMDB-ID
     * @param title         Titel
     * @param originalTitle Originaltitel
     * @param releaseDate   Erscheinungsdatum
     * @param runTime       Laufzeit in Minuten
     * @param posterPath    Pfad zum Poster
     * @param voteAverage   Durchschnittsbewertung bei TMDB
     * @param fskRating     FSK-Freigabe
     * @param lastFetchedAt Zeitpunkt des letzten Abrufs bei TMDB
     * @param overview      Beschreibung
     * @param genres        Genres
     */
    public MovieEntity(Set<KeywordEntity> keyword, Long tmdbId, String title, String originalTitle,
            LocalDate releaseDate, Integer runTime, String posterPath, Double voteAverage,
            String fskRating, LocalDateTime lastFetchedAt, String overview,
            Set<GenreEntity> genres) {
        this.keyword = keyword;
        this.tmdbId = tmdbId;
        this.title = title;
        this.originalTitle = originalTitle;
        this.releaseDate = releaseDate;
        this.runTime = runTime;
        this.posterPath = posterPath;
        this.voteAverage = voteAverage;
        this.fskRating = fskRating;
        this.lastFetchedAt = lastFetchedAt;
        this.overview = overview;
        this.genres = genres;
    }

    /**
     * Leerer Konstruktor für Hibernate.
     */
    public MovieEntity() {
        // für Hibernate
    }

    public Set<KeywordEntity> getKeyword() {
        return keyword;
    }

    public void setKeyword(Set<KeywordEntity> keyword) {
        this.keyword = keyword;
    }

    public Set<GenreEntity> getGenres() {
        return genres;
    }

    public void setGenres(Set<GenreEntity> genres) {
        this.genres = genres;
    }

    public String getOverview() {
        return overview;
    }

    public void setOverview(String overview) {
        this.overview = overview;
    }

    public LocalDateTime getLastFetchedAt() {
        return lastFetchedAt;
    }

    public void setLastFetchedAt(LocalDateTime lastFetchedAt) {
        this.lastFetchedAt = lastFetchedAt;
    }

    public String getFskRating() {
        return fskRating;
    }

    public void setFskRating(String fskRating) {
        this.fskRating = fskRating;
    }

    public Double getVoteAverage() {
        return voteAverage;
    }

    public void setVoteAverage(Double voteAverage) {
        this.voteAverage = voteAverage;
    }

    public String getPosterPath() {
        return posterPath;
    }

    public void setPosterPath(String posterPath) {
        this.posterPath = posterPath;
    }

    public Integer getRunTime() {
        return runTime;
    }

    public void setRunTime(Integer runTime) {
        this.runTime = runTime;
    }

    public LocalDate getReleaseDate() {
        return releaseDate;
    }

    public void setReleaseDate(LocalDate releaseDate) {
        this.releaseDate = releaseDate;
    }

    public String getOriginalTitle() {
        return originalTitle;
    }

    public void setOriginalTitle(String originalTitle) {
        this.originalTitle = originalTitle;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Long getTmdbId() {
        return tmdbId;
    }

    public void setTmdbId(Long tmdbId) {
        this.tmdbId = tmdbId;
    }
}
