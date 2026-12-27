package de.htw.kbe.discovery.resource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.htw.kbe.discovery.dto.TasteCategory;
import de.htw.kbe.discovery.dto.TasteWeight;
import de.htw.kbe.discovery.repository.TasteProfileRepository;
import de.htw.kbe.support.TestAccounts;
import de.htw.kbe.support.TmdbWireMock;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.common.TestResourceScope;
import io.quarkus.test.common.WithTestResource;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import io.restassured.response.ExtractableResponse;
import io.restassured.response.Response;
import io.restassured.response.ValidatableResponse;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@QuarkusTest
@WithTestResource(value = TmdbWireMock.class, scope = TestResourceScope.GLOBAL)
class TasteProfileResourceTest {

    private static final String TASTE = "/api/me/taste-profile";
    private static final String ENTRIES = "/api/me/entries";
    private static final String GENRES = "genres";
    private static final String GENRE_KEYS = "genres.key";
    private static final String HORROR = "27";
    private static final String THRILLER = "53";
    private static final String SCI_FI = "878";
    private static final String NOLAN = "Christopher Nolan";
    private static final String ID = "id";
    private static final String FIRST_GENRE_WEIGHT = "genres[0].weight";
    private static final String LAST_GENRE_WEIGHT = "genres[4].weight";
    private static final String WATCHED = "WATCHED";
    private static final String TMDB_ID = "tmdbId";
    private static final String STATUS = "status";
    private static final String RATING = "rating";
    private static final String VERSION = "version";
    private static final String BASED_ON_UNRATED = "basedOn.unrated";
    private static final String BASED_ON_WATCHLIST = "basedOn.watchlist";
    private static final String BASED_ON_RATED = "basedOn.rated";
    private static final String STORED_PROFILES = "select count(*) from taste_profiles where user_id = :id";

    @Inject
    EntityManager entityManager;

    @Inject
    TasteProfileRepository profiles;

    private ExtractableResponse<Response> account;
    private String token;

    @BeforeEach
    void setUp() {
        account = TestAccounts.register();
        token = account.path("accessToken");
    }

    @Test
    void taste_withoutToken_returnsUnauthorized() {
        given().when().get(TASTE).then().statusCode(401);
    }

    @Test
    void taste_emptyList_isEmpty() {
        taste().statusCode(200)
                .body("updatedAt", notNullValue())
                .body(BASED_ON_RATED, equalTo(0))
                .body(BASED_ON_UNRATED, equalTo(0))
                .body(BASED_ON_WATCHLIST, equalTo(0))
                .body(GENRES, empty())
                .body("decades", empty())
                .body("keywords", empty())
                .body("directors", empty())
                .body("actors", empty());
    }

    @Test
    void taste_tenAndZeroPoints_likeAndDislikeGenresDecadesAndPeople() {
        add(Map.of(TMDB_ID, TmdbWireMock.MOVIE_ID, STATUS, WATCHED, RATING, 10));
        add(Map.of(TMDB_ID, TmdbWireMock.HORROR_ID, STATUS, WATCHED, RATING, 0));

        taste().statusCode(200)
                .body(BASED_ON_RATED, equalTo(2))
                .body(GENRE_KEYS, contains("12", "18", SCI_FI, HORROR, THRILLER))
                .body("genres[2].name", equalTo("Science Fiction"))
                .body("genres[2].weight", equalTo(1.0f))
                .body("genres[2].affinity", equalTo(1.0f))
                .body(LAST_GENRE_WEIGHT, equalTo(-1.0f))
                .body("genres[4].affinity", equalTo(-1.0f))
                .body("decades.key", contains("2010", "1980"))
                .body("directors.name", contains(NOLAN, "Stanley Kubrick"))
                .body("actors.name", contains("Matthew McConaughey", "Anne Hathaway", "Michael Caine",
                        "Shelley Duvall", "Jack Nicholson"))
                .body("keywords.name", hasItem("hotel"));
    }

    @Test
    void taste_unratedAndWatchlist_countMildlyPositive() {
        add(Map.of(TMDB_ID, TmdbWireMock.MOVIE_ID, STATUS, WATCHED));
        add(Map.of(TMDB_ID, TmdbWireMock.HORROR_ID, STATUS, "WATCHLIST"));

        taste().statusCode(200)
                .body(BASED_ON_UNRATED, equalTo(1))
                .body(BASED_ON_WATCHLIST, equalTo(1))
                .body(GENRE_KEYS, contains(HORROR, THRILLER, "12", "18", SCI_FI))
                .body(FIRST_GENRE_WEIGHT, equalTo(0.5f))
                .body(LAST_GENRE_WEIGHT, equalTo(0.3f))
                .body("genres[4].affinity", equalTo(0.6f));
    }

    @Test
    void taste_droppedMovie_isIgnored() {
        add(Map.of(TMDB_ID, TmdbWireMock.HORROR_ID, STATUS, "DROPPED"));

        taste().statusCode(200)
                .body("basedOn", not(hasKey("dropped")))
                .body(BASED_ON_RATED, equalTo(0))
                .body(BASED_ON_UNRATED, equalTo(0))
                .body(BASED_ON_WATCHLIST, equalTo(0))
                .body(GENRES, empty());
    }

    @Test
    void taste_fivePoints_isNeutralAndAddsNothing() {
        add(Map.of(TMDB_ID, TmdbWireMock.MOVIE_ID, STATUS, WATCHED, RATING, 5));

        taste().statusCode(200)
                .body(BASED_ON_RATED, equalTo(1))
                .body(GENRES, empty());
    }

    @Test
    void taste_eightPointsAndTwoRewatches_countOnePointOne() {
        long id = add(Map.of(TMDB_ID, TmdbWireMock.MOVIE_ID, STATUS, WATCHED, RATING, 8));
        rewatch(id, 0);
        rewatch(id, 1);

        taste().statusCode(200).body(FIRST_GENRE_WEIGHT, equalTo(1.1f));
    }

    @Test
    void taste_watchedHalfLifeAgo_countsHalf() {
        String halfLifeAgo = LocalDate.now(ZoneId.of("Europe/Berlin")).minusDays(180).toString();
        add(Map.of(TMDB_ID, TmdbWireMock.MOVIE_ID, STATUS, WATCHED, RATING, 10, "watchedOn", halfLifeAgo));

        taste().statusCode(200).body(FIRST_GENRE_WEIGHT, equalTo(0.5f));
    }

    @Test
    void taste_entriesOfOthers_doNotCount() {
        String other = TestAccounts.accessToken();
        given().auth().oauth2(other).contentType(ContentType.JSON)
                .body(Map.of(TMDB_ID, TmdbWireMock.MOVIE_ID, STATUS, WATCHED, RATING, 10))
                .when().post(ENTRIES).then().statusCode(201);

        taste().statusCode(200).body(BASED_ON_RATED, equalTo(0)).body(GENRES, empty());
    }

    @Test
    void taste_storedWeights_canBeReadBackAndAreReplacedOnNextRequest() {
        add(Map.of(TMDB_ID, TmdbWireMock.MOVIE_ID, STATUS, WATCHED, RATING, 10));
        taste().statusCode(200);
        add(Map.of(TMDB_ID, TmdbWireMock.HORROR_ID, STATUS, WATCHED, RATING, 0));
        taste().statusCode(200);
        long userId = userId();

        Map<TasteCategory, Map<String, TasteWeight>> weights = QuarkusTransaction.requiringNew()
                .call(() -> profiles.findByUser(userId).orElseThrow().getWeights());

        assertEquals(new TasteWeight("Science Fiction", 1.0), weights.get(TasteCategory.GENRE).get(SCI_FI));
        assertEquals(new TasteWeight("Horror", -1.0), weights.get(TasteCategory.GENRE).get(HORROR));
        assertEquals(new TasteWeight(NOLAN, 1.0), weights.get(TasteCategory.DIRECTOR).get("525"));
        assertEquals(1L, count(STORED_PROFILES, userId));
    }

    @Test
    void taste_isStored_andDeletingTheAccountRemovesIt() {
        add(Map.of(TMDB_ID, TmdbWireMock.MOVIE_ID, STATUS, WATCHED, RATING, 10));
        taste().statusCode(200);
        long userId = userId();

        assertEquals(1L, count(STORED_PROFILES, userId));
        String weights = (String) entityManager
                .createNativeQuery("select weights::text from taste_profiles where user_id = :id")
                .setParameter(ID, userId).getSingleResult();
        assertTrue(weights.contains(NOLAN), weights);

        given().auth().oauth2(token).contentType(ContentType.JSON)
                .body(Map.of("password", TestAccounts.PASSWORD))
                .when().delete("/api/me").then().statusCode(204);

        assertEquals(0L, count(STORED_PROFILES, userId));
    }

    @Test
    void taste_deletedAccountWithValidToken_returnsNotFoundAndStoresNothing() {
        add(Map.of(TMDB_ID, TmdbWireMock.HORROR_ID, STATUS, WATCHED, RATING, 10));
        long userId = userId();
        given().auth().oauth2(token).contentType(ContentType.JSON)
                .body(Map.of("password", TestAccounts.PASSWORD))
                .when().delete("/api/me").then().statusCode(204);

        taste().statusCode(404).body("status", equalTo(404))
                .body("message", equalTo("Dieses Konto gibt es nicht."));

        assertEquals(0L, count(STORED_PROFILES, userId));
    }

    private long add(Map<String, Object> entry) {
        return ((Number) given().auth().oauth2(token).contentType(ContentType.JSON).body(entry)
                .when().post(ENTRIES).then().statusCode(201).extract().path(ID)).longValue();
    }

    private void rewatch(long id, int version) {
        given().auth().oauth2(token).contentType(ContentType.JSON).body(Map.of(VERSION, version))
                .when().post(ENTRIES + "/{id}/rewatch", id).then().statusCode(200);
    }

    private long userId() {
        return ((Number) account.path("user.id")).longValue();
    }

    private ValidatableResponse taste() {
        return given().auth().oauth2(token).when().get(TASTE).then();
    }

    private long count(String sql, long userId) {
        return ((Number) entityManager.createNativeQuery(sql).setParameter(ID, userId).getSingleResult())
                .longValue();
    }
}
