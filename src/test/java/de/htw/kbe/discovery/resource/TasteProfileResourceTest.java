package de.htw.kbe.discovery.resource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.notNullValue;

import de.htw.kbe.support.TestPerson;
import de.htw.kbe.support.TmdbWireMock;
import io.quarkus.test.common.TestResourceScope;
import io.quarkus.test.common.WithTestResource;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import io.restassured.response.ValidatableResponse;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@QuarkusTest
@WithTestResource(value = TmdbWireMock.class, scope = TestResourceScope.GLOBAL)
class TasteProfileResourceTest {

    private static final String TASTE = "/api/me/taste-profile";
    private static final String ENTRIES = "/api/me/entries";
    private static final String GENRE_KEYS = "genres.key";
    private static final String WATCHED = "WATCHED";
    private static final String TMDB_ID = "tmdbId";
    private static final String STATUS = "status";

    private TestPerson ani;

    @BeforeEach
    void setUp() {
        ani = TestPerson.create();
    }

    @Test
    void taste_withoutToken_returnsUnauthorized() {
        given().when().get(TASTE).then().statusCode(401);
    }

    @Test
    void taste_emptyList_isEmpty() {
        taste().statusCode(200)
                .body("updatedAt", notNullValue())
                .body("basedOn.rated", equalTo(0))
                .body("basedOn.unrated", equalTo(0))
                .body("genres", empty())
                .body("directors", empty());
    }

    @Test
    void taste_ratings_likeAndDislikeGenresDecadesAndPeople() {
        add(Map.of(TMDB_ID, TmdbWireMock.MOVIE_ID, STATUS, WATCHED, "rating", 5));
        add(Map.of(TMDB_ID, TmdbWireMock.HORROR_ID, STATUS, WATCHED, "rating", 1));

        taste().statusCode(200)
                .body("basedOn.rated", equalTo(2))
                .body(GENRE_KEYS, contains("12", "18", "878", "27", "53"))
                .body("genres[2].name", equalTo("Science Fiction"))
                .body("genres[2].weight", equalTo(1.0f))
                .body("genres[2].affinity", equalTo(1.0f))
                .body("genres[4].weight", equalTo(-1.0f))
                .body("genres[4].affinity", equalTo(-1.0f))
                .body("decades.key", contains("2010", "1980"))
                .body("directors.name", contains("Christopher Nolan", "Stanley Kubrick"))
                .body("actors.name", hasItem("Jack Nicholson"))
                .body("keywords.name", hasItem("hotel"));
    }

    @Test
    void taste_unratedAndWatchlist_countMildlyPositive() {
        add(Map.of(TMDB_ID, TmdbWireMock.MOVIE_ID, STATUS, WATCHED));
        add(Map.of(TMDB_ID, TmdbWireMock.HORROR_ID, STATUS, "WATCHLIST"));

        taste().statusCode(200)
                .body("basedOn.unrated", equalTo(1))
                .body("basedOn.watchlist", equalTo(1))
                .body(GENRE_KEYS, contains("27", "53", "12", "18", "878"))
                .body("genres[0].weight", equalTo(0.5f))
                .body("genres[4].weight", equalTo(0.3f))
                .body("genres[4].affinity", equalTo(0.6f));
    }

    private void add(Map<String, Object> entry) {
        given().auth().oauth2(ani.token()).contentType(ContentType.JSON).body(entry)
                .when().post(ENTRIES).then().statusCode(201);
    }

    private ValidatableResponse taste() {
        return given().auth().oauth2(ani.token()).when().get(TASTE).then();
    }
}
