package de.htw.kbe.catalog.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record TmdbMovieDetails(
   long id,
   String title,
   @JsonProperty("original_title") String originalTitle,
   String overview,
   @JsonProperty("release_date") String releaseDate,
   Integer runtime,
   @JsonProperty("poster_path") String posterPath,
   @JsonProperty("vote_average") Double voteAverage,
   List<TmdbGenre> genres
) {}
