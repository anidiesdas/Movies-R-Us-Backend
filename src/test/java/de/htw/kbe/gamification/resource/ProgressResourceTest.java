package de.htw.kbe.gamification.resource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertEquals;

import de.htw.kbe.entry.dto.EntryStatus;
import de.htw.kbe.entry.event.EntryChangedEvent;
import de.htw.kbe.gamification.service.XpService;
import de.htw.kbe.support.TestAccounts;
import de.htw.kbe.support.TmdbWireMock;
import io.quarkus.test.common.TestResourceScope;
import io.quarkus.test.common.WithTestResource;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import jakarta.inject.Inject;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@QuarkusTest
@WithTestResource(value = TmdbWireMock.class, scope = TestResourceScope.GLOBAL)
class ProgressResourceTest {

    private static final String PROGRESS = "/api/me/progress";
    private static final String ENTRIES = "/api/me/entries";
    private static final String ENTRY = "/api/me/entries/{id}";
    private static final String XP = "xp";
    private static final String TMDB_ID = "tmdbId";
    private static final String STATUS = "status";
    private static final String RATING = "rating";
    private static final String VERSION = "version";
    private static final String WATCHED = "WATCHED";
    private static final String WATCHLIST = "WATCHLIST";
    /** XP für das Abzeichen „Erster Film“, das der erste gesehene Film mitbringt. */
    private static final int FIRST_MOVIE_BADGE = 25;

    @Inject
    XpService xpService;

    private String token;

    @BeforeEach
    void setUp() {
        token = TestAccounts.accessToken();
    }

    @Test
    void get_newAccount_startsAtLevelOneInCinemaHall() {
        as(token).when().get(PROGRESS)
                .then().statusCode(200)
                .body(XP, equalTo(0))
                .body("level", equalTo(1))
                .body("nextLevelXp", equalTo(100))
                .body("worldName", equalTo("Kinosaal"));
    }

    @Test
    void get_withoutToken_returnsUnauthorized() {
        given().when().get(PROGRESS).then().statusCode(401);
    }

    @Test
    void createEntry_watchedAndRated_gives15XpPlusFirstMovieBadge() {
        createEntry(Map.of(TMDB_ID, TmdbWireMock.MOVIE_ID, STATUS, WATCHED, RATING, 4));

        assertEquals(15 + FIRST_MOVIE_BADGE, xp());
    }

    @Test
    void createEntry_onWatchlist_givesNoXp() {
        createEntry(Map.of(TMDB_ID, TmdbWireMock.MOVIE_ID, STATUS, WATCHLIST));

        assertEquals(0, xp());
    }

    @Test
    void updateEntry_watchlistToWatchedAndBack_countsWatchedOnce() {
        long id = createEntry(Map.of(TMDB_ID, TmdbWireMock.MOVIE_ID, STATUS, WATCHLIST));
        put(id, Map.of(STATUS, WATCHED, VERSION, 0));
        put(id, Map.of(STATUS, WATCHLIST, VERSION, 1));
        put(id, Map.of(STATUS, WATCHED, VERSION, 2));

        assertEquals(10 + FIRST_MOVIE_BADGE, xp());
    }

    @Test
    void updateEntry_ratingChangedTwice_countsRatingOnce() {
        long id = createEntry(Map.of(TMDB_ID, TmdbWireMock.MOVIE_ID, STATUS, WATCHED, RATING, 3));
        put(id, Map.of(STATUS, WATCHED, RATING, 4, VERSION, 0));

        assertEquals(15 + FIRST_MOVIE_BADGE, xp());
    }

    @Test
    void rewatch_twice_gives2XpEachTime() {
        long id = createEntry(Map.of(TMDB_ID, TmdbWireMock.MOVIE_ID, STATUS, WATCHED));

        rewatch(id, 0);
        rewatch(id, 1);

        assertEquals(14 + FIRST_MOVIE_BADGE, xp());
    }

    @Test
    void updateEntry_afterRewatch_doesNotCountRewatchAgain() {
        long id = createEntry(Map.of(TMDB_ID, TmdbWireMock.MOVIE_ID, STATUS, WATCHED));
        rewatch(id, 0);

        put(id, Map.of(STATUS, WATCHED, VERSION, 1));

        assertEquals(12 + FIRST_MOVIE_BADGE, xp());
    }

    @Test
    void deleteEntry_withXp_removesItsPointsButKeepsBadgePoints() {
        long id = createEntry(Map.of(TMDB_ID, TmdbWireMock.MOVIE_ID, STATUS, WATCHED, RATING, 5));
        rewatch(id, 0);

        as(token).when().delete(ENTRY, id).then().statusCode(204);

        assertEquals(FIRST_MOVIE_BADGE, xp());
    }

    @Test
    void onEntryChanged_manyFilmsOnOneDay_countsEveryFilmOnce() {
        long userId = as(token).when().get("/api/me").then().statusCode(200).extract().<Integer>path("id");

        for (long entryId = 1; entryId <= 25; entryId++) {
            xpService.onEntryChanged(new EntryChangedEvent(userId, entryId, entryId, EntryStatus.WATCHED, false, 0));
        }
        xpService.onEntryChanged(new EntryChangedEvent(userId, 1, 1, EntryStatus.WATCHED, false, 0));

        assertEquals(250, xp());
    }

    private long createEntry(Map<String, Object> body) {
        return as(token).contentType(ContentType.JSON).body(body).when().post(ENTRIES)
                .then().statusCode(201).extract().<Integer>path("id").longValue();
    }

    private void rewatch(long id, int version) {
        as(token).contentType(ContentType.JSON).body(Map.of(VERSION, version))
                .when().post(ENTRY + "/rewatch", id).then().statusCode(200);
    }

    private void put(long id, Map<String, Object> body) {
        as(token).contentType(ContentType.JSON).body(body).when().put(ENTRY, id).then().statusCode(200);
    }

    private int xp() {
        return as(token).when().get(PROGRESS).then().statusCode(200).extract().path(XP);
    }

    private static RequestSpecification as(String accessToken) {
        return given().auth().oauth2(accessToken);
    }
}
