package de.htw.kbe.catalog.entity;

import java.util.Date;

public class MovieEntity {

    private String tmdbId;

    private String title;

    private String originalTitle;

    private String releaseDate;

    private Integer runTime;

    private String posterPath;

    private float voteAverage;

    private float fskRating;

    private Date lastFetchedAt;

    public MovieEntity(String tmdbId, String title, String originalTitle, String releaseDate, Integer runTime, String posterPath, float voteAverage, float fskRating, Date lastFetchedAt) {
        this.tmdbId = tmdbId;
        this.title = title;
        this.originalTitle = originalTitle;
        this.releaseDate = releaseDate;
        this.runTime = runTime;
        this.posterPath = posterPath;
        this.voteAverage = voteAverage;
        this.fskRating = fskRating;
        this.lastFetchedAt = lastFetchedAt;
    }

    public String getTmdbId() {
        return tmdbId;
    }

    public void setTmdbId(String tmdbId) {
        this.tmdbId = tmdbId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getOriginalTitle() {
        return originalTitle;
    }

    public void setOriginalTitle(String originalTitle) {
        this.originalTitle = originalTitle;
    }

    public String getReleaseDate() {
        return releaseDate;
    }

    public void setReleaseDate(String releaseDate) {
        this.releaseDate = releaseDate;
    }

    public Integer getRunTime() {
        return runTime;
    }

    public void setRunTime(Integer runTime) {
        this.runTime = runTime;
    }

    public String getPosterPath() {
        return posterPath;
    }

    public void setPosterPath(String posterPath) {
        this.posterPath = posterPath;
    }

    public float getVoteAverage() {
        return voteAverage;
    }

    public void setVoteAverage(float voteAverage) {
        this.voteAverage = voteAverage;
    }

    public float getFskRating() {
        return fskRating;
    }

    public void setFskRating(float fskRating) {
        this.fskRating = fskRating;
    }

    public Date getLastFetchedAt() {
        return lastFetchedAt;
    }

    public void setLastFetchedAt(Date lastFetchedAt) {
        this.lastFetchedAt = lastFetchedAt;
    }
}
