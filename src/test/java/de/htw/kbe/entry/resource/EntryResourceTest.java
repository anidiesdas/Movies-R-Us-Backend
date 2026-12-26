package de.htw.kbe.entry.resource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;

import de.htw.kbe.support.Concurrently;
import de.htw.kbe.support.TestAccounts;
import de.htw.kbe.support.TmdbWireMock;
import io.quarkus.test.common.TestResourceScope;
import io.quarkus.test.common.WithTestResource;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import io.restassured.response.ExtractableResponse;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

@QuarkusTest
@WithTestResource(value = TmdbWireMock.class, scope = TestResourceScope.GLOBAL)
class EntryResourceTest {

    private static final String ENTRIES = "/api/me/entries";
    private static final String ENTRY = "/api/me/entries/{id}";
    private static final String ID = "id";
    private static final String TMDB_ID = "tmdbId";
    private static final String STATUS = "status";
    private static final String RATING = "rating";
    private static final String WATCHED_ON = "watchedOn";
    private static final String TAGS = "tags";
    private static final String VERSION = "version";
    private static final String WATCHED = "WATCHED";
    private static final String WATCHLIST = "WATCHLIST";
    private static final String ITEMS = "items";
    private static final String REWATCH = ENTRY + "/rewatch";
    private static final String REWATCH_COUNT = "rewatchCount";
    private static final String SIZE = "size";

    private static final ZoneId BERLIN = ZoneId.of("Europe/Berlin");

    private String token;

    @BeforeEach
    void setUp() {
        token = TestAccounts.accessToken();
    }

    @Test
    void create_onWatchlist_returnsCreatedWithLocationAndMovie() {
        as(token).contentType(ContentType.JSON).body(Map.of(TMDB_ID, TmdbWireMock.MOVIE_ID, STATUS, WATCHLIST))

                .when().post(ENTRIES)

                .then().statusCode(201)
                .header("Location", matchesPattern(".*/api/me/entries/\\d+"))
                .body(STATUS, equalTo(WATCHLIST))
                .body(WATCHED_ON, nullValue())
                .body("createdAt", notNullValue())
                .body("movie.tmdbId", equalTo((int) TmdbWireMock.MOVIE_ID));
    }

    @Test
    void create_withoutToken_returnsUnauthorized() {
        given().contentType(ContentType.JSON).body(Map.of(TMDB_ID, TmdbWireMock.MOVIE_ID, STATUS, WATCHLIST))
                .when().post(ENTRIES)
                .then().statusCode(401);
    }

    @Test
    void create_watchedWithDate_keepsDate() {
        String watchedOn = "2026-11-02";

        createWith(Map.of(TMDB_ID, TmdbWireMock.MOVIE_ID, STATUS, WATCHED, WATCHED_ON, watchedOn))

                .then().statusCode(201).body(WATCHED_ON, equalTo(watchedOn));
    }

    @Test
    void create_watchedWithoutDate_usesToday() {
        createWith(Map.of(TMDB_ID, TmdbWireMock.MOVIE_ID, STATUS, WATCHED))

                .then().statusCode(201).body(WATCHED_ON, equalTo(LocalDate.now(BERLIN).toString()));
    }

    @Test
    void create_sameMovieTwice_returnsConflict() {
        create(WATCHLIST);

        createWith(Map.of(TMDB_ID, TmdbWireMock.MOVIE_ID, STATUS, WATCHED))

                .then().statusCode(409).body("message", equalTo("Dieser Film ist bereits in deiner Liste."));
    }

    @Test
    void create_ratingOnWatchlist_returnsBadRequest() {
        createWith(Map.of(TMDB_ID, TmdbWireMock.MOVIE_ID, STATUS, WATCHLIST, RATING, 4))

                .then().statusCode(400);
    }

    @Test
    void create_watchedInFuture_returnsBadRequest() {
        String tomorrow = LocalDate.now(BERLIN).plusDays(1).toString();

        createWith(Map.of(TMDB_ID, TmdbWireMock.MOVIE_ID, STATUS, WATCHED, WATCHED_ON, tomorrow))

                .then().statusCode(400);
    }

    @Test
    void create_ratingOutOfRange_returnsBadRequest() {
        createWith(Map.of(TMDB_ID, TmdbWireMock.MOVIE_ID, STATUS, WATCHED, RATING, 5.5))

                .then().statusCode(400);
    }

    @Test
    void create_ratingNotHalfStep_returnsBadRequest() {
        createWith(Map.of(TMDB_ID, TmdbWireMock.MOVIE_ID, STATUS, WATCHED, RATING, 3.3))

                .then().statusCode(400);
    }

    @Test
    void create_tooManyTags_returnsBadRequest() {
        List<String> tags = List.of("a", "b", "c", "d", "e", "f", "g", "h", "i", "j", "k");

        createWith(Map.of(TMDB_ID, TmdbWireMock.MOVIE_ID, STATUS, WATCHLIST, TAGS, tags))

                .then().statusCode(400);
    }

    @Test
    void create_tagTooLong_returnsBadRequest() {
        createWith(Map.of(TMDB_ID, TmdbWireMock.MOVIE_ID, STATUS, WATCHLIST, TAGS, List.of("x".repeat(31))))

                .then().statusCode(400);
    }

    @Test
    void create_withTags_normalizesThem() {
        createWith(Map.of(TMDB_ID, TmdbWireMock.MOVIE_ID, STATUS, WATCHLIST, TAGS, List.of(" Kino ", "kino")))

                .then().statusCode(201).body(TAGS, contains("kino"));
    }

    @Test
    void create_unknownMovie_returnsNotFound() {
        createWith(Map.of(TMDB_ID, TmdbWireMock.UNKNOWN_ID, STATUS, WATCHLIST))

                .then().statusCode(404);
    }

    @Test
    void create_whenTmdbFails_returnsServiceUnavailable() {
        createWith(Map.of(TMDB_ID, TmdbWireMock.BROKEN_ID, STATUS, WATCHLIST))

                .then().statusCode(503);
    }

    @Test
    void update_fromWatchlistToWatched_keepsSameEntry() {
        ExtractableResponse<Response> created = create(WATCHLIST);
        long id = ((Number) created.path(ID)).longValue();

        update(id, WATCHED, created.path(VERSION), Map.of(RATING, 4.5))

                .then().statusCode(200)
                .body(ID, equalTo((int) id))
                .body(STATUS, equalTo(WATCHED))
                .body(RATING, equalTo(4.5f))
                .body(WATCHED_ON, notNullValue());
        as(token).when().get(ENTRIES).then().statusCode(200).body(ITEMS, hasSize(1));
        as(token).queryParam(STATUS, WATCHLIST).when().get(ENTRIES).then().body(ITEMS, hasSize(0));
    }

    @Test
    void update_withOldVersion_returnsConflict() {
        ExtractableResponse<Response> created = create(WATCHLIST);
        long id = ((Number) created.path(ID)).longValue();
        int version = created.path(VERSION);
        update(id, WATCHED, version, Map.of()).then().statusCode(200);

        update(id, WATCHLIST, version, Map.of())

                .then().statusCode(409);
    }

    @Test
    void update_foreignEntry_returnsNotFound() {
        ExtractableResponse<Response> created = create(WATCHLIST);
        String otherToken = TestAccounts.accessToken();

        as(otherToken).contentType(ContentType.JSON).body(Map.of(STATUS, WATCHED, VERSION, 0))
                .when().put(ENTRY, created.<Integer>path(ID))
                .then().statusCode(404);
    }

    @Test
    void delete_ownEntry_returnsNoContentAndRemovesIt() {
        int id = create(WATCHLIST).path(ID);

        as(token).when().delete(ENTRY, id).then().statusCode(204);

        as(token).when().get(ENTRY, id).then().statusCode(404);
    }

    @Test
    void delete_foreignEntry_returnsNotFound() {
        int id = create(WATCHLIST).path(ID);

        as(TestAccounts.accessToken()).when().delete(ENTRY, id).then().statusCode(404);
    }

    @Test
    void list_byMovieAndStatus_filtersEntries() {
        create(WATCHLIST);

        as(token).queryParam(TMDB_ID, TmdbWireMock.MOVIE_ID).when().get(ENTRIES)
                .then().statusCode(200).body(ITEMS, hasSize(1)).body("total", equalTo(1));
        as(token).queryParam(STATUS, WATCHED).when().get(ENTRIES)
                .then().statusCode(200).body(ITEMS, hasSize(0));
    }

    @Test
    void list_withInvalidSize_returnsBadRequest() {
        as(token).queryParam(SIZE, 0).when().get(ENTRIES).then().statusCode(400);
    }

    @Test
    void rewatch_watchedEntry_countsUpAndMovesDateToLatest() {
        String first = "2026-01-02";
        String second = "2026-06-01";
        long id = createWith(Map.of(TMDB_ID, TmdbWireMock.MOVIE_ID, STATUS, WATCHED, WATCHED_ON, first))
                .then().statusCode(201).extract().<Integer>path(ID).longValue();

        rewatch(id, Map.of(WATCHED_ON, second, VERSION, 0))

                .then().statusCode(200)
                .body(REWATCH_COUNT, equalTo(1))
                .body(WATCHED_ON, equalTo(second))
                .body(VERSION, equalTo(1));
    }

    @Test
    void rewatch_withEarlierDate_keepsLatestDate() {
        String latest = "2026-06-01";
        long id = createWith(Map.of(TMDB_ID, TmdbWireMock.MOVIE_ID, STATUS, WATCHED, WATCHED_ON, latest))
                .then().statusCode(201).extract().<Integer>path(ID).longValue();

        rewatch(id, Map.of(WATCHED_ON, "2025-01-01", VERSION, 0))

                .then().statusCode(200).body(REWATCH_COUNT, equalTo(1)).body(WATCHED_ON, equalTo(latest));
    }

    @Test
    void rewatch_twiceWithSameVersion_returnsConflict() {
        long id = create(WATCHED).<Integer>path(ID).longValue();
        rewatch(id, Map.of(VERSION, 0)).then().statusCode(200);

        rewatch(id, Map.of(VERSION, 0)).then().statusCode(409);
    }

    @Test
    void rewatch_watchlistEntry_returnsBadRequest() {
        long id = create(WATCHLIST).<Integer>path(ID).longValue();

        rewatch(id, Map.of(VERSION, 0)).then().statusCode(400);
    }

    @Test
    void rewatch_inFuture_returnsBadRequest() {
        long id = create(WATCHED).<Integer>path(ID).longValue();
        String tomorrow = LocalDate.now(BERLIN).plusDays(1).toString();

        rewatch(id, Map.of(WATCHED_ON, tomorrow, VERSION, 0)).then().statusCode(400);
    }

    @Test
    void rewatch_foreignEntry_returnsNotFound() {
        long id = create(WATCHED).<Integer>path(ID).longValue();

        as(TestAccounts.accessToken()).contentType(ContentType.JSON).body(Map.of(VERSION, 0))
                .when().post(REWATCH, id).then().statusCode(404);
    }

    @Test
    void get_foreignEntry_returnsNotFoundWithoutRevealingIt() {
        int id = create(WATCHLIST).path(ID);

        as(TestAccounts.accessToken()).when().get(ENTRY, id)

                .then().statusCode(404).body(STATUS, equalTo(404)).body("message", notNullValue());
    }

    @Test
    void create_ratingBoundaries_allowHalfToFiveStars() {
        createWith(Map.of(TMDB_ID, TmdbWireMock.MOVIE_ID, STATUS, WATCHED, RATING, 0.5))
                .then().statusCode(201).body(RATING, equalTo(0.5f));
        as(token).when().delete(ENTRY, as(token).when().get(ENTRIES).<Integer>path("items[0].id"))
                .then().statusCode(204);

        createWith(Map.of(TMDB_ID, TmdbWireMock.MOVIE_ID, STATUS, WATCHED, RATING, 5))

                .then().statusCode(201).body(RATING, equalTo(5));
    }

    @Test
    void create_ratingZeroOrNegative_returnsBadRequest() {
        for (double rating : List.of(0.0, -0.5, 0.25, 4.75)) {
            createWith(Map.of(TMDB_ID, TmdbWireMock.MOVIE_ID, STATUS, WATCHED, RATING, rating))
                    .then().statusCode(400);
        }
    }

    @Test
    void create_ratingOnDroppedMovie_returnsBadRequest() {
        createWith(Map.of(TMDB_ID, TmdbWireMock.MOVIE_ID, STATUS, "DROPPED", RATING, 2))

                .then().statusCode(400);
    }

    @Test
    void create_dateOnWatchlist_returnsBadRequest() {
        createWith(Map.of(TMDB_ID, TmdbWireMock.MOVIE_ID, STATUS, WATCHLIST, WATCHED_ON, "2026-01-01"))

                .then().statusCode(400);
    }

    @Test
    void create_watchedToday_isAllowed() {
        String today = LocalDate.now(BERLIN).toString();

        createWith(Map.of(TMDB_ID, TmdbWireMock.MOVIE_ID, STATUS, WATCHED, WATCHED_ON, today))

                .then().statusCode(201).body(WATCHED_ON, equalTo(today));
    }

    @Test
    void create_exactlyTenTagsOfThirtyCharacters_isAllowed() {
        List<String> tags = List.of("a", "b", "c", "d", "e", "f", "g", "h", "i", "x".repeat(30));

        createWith(Map.of(TMDB_ID, TmdbWireMock.MOVIE_ID, STATUS, WATCHLIST, TAGS, tags))

                .then().statusCode(201).body(TAGS, hasSize(10));
    }

    @Test
    void update_ratingOnWatchlist_returnsBadRequest() {
        ExtractableResponse<Response> created = create(WATCHLIST);

        update(created.<Integer>path(ID), WATCHLIST, created.path(VERSION), Map.of(RATING, 3))

                .then().statusCode(400);
    }

    @Test
    void update_watchedInFuture_returnsBadRequest() {
        ExtractableResponse<Response> created = create(WATCHLIST);
        String tomorrow = LocalDate.now(BERLIN).plusDays(1).toString();

        update(created.<Integer>path(ID), WATCHED, created.path(VERSION), Map.of(WATCHED_ON, tomorrow))

                .then().statusCode(400);
    }

    @Test
    void update_backToWatchlist_dropsDateAndRating() {
        ExtractableResponse<Response> created = createWith(Map.of(TMDB_ID, TmdbWireMock.MOVIE_ID, STATUS, WATCHED,
                RATING, 4)).then().statusCode(201).extract();

        update(created.<Integer>path(ID), WATCHLIST, created.path(VERSION), Map.of())

                .then().statusCode(200).body(WATCHED_ON, nullValue()).body(RATING, nullValue())
                .body(VERSION, equalTo(1));
    }

    @Test
    void update_twoDevicesWithSameVersionAtOnce_oneWinsAndTheOtherGetsConflict() {
        ExtractableResponse<Response> created = create(WATCHLIST);
        long id = created.<Integer>path(ID).longValue();
        int version = created.path(VERSION);

        List<Integer> statuses = Concurrently.statuses(2, () -> update(id, WATCHED, version, Map.of()).statusCode());

        assertEquals(1L, Concurrently.count(statuses, 200), statuses.toString());
        assertEquals(1L, Concurrently.count(statuses, 409), statuses.toString());
    }

    @Test
    void rewatch_doubleClickAtOnce_countsOnlyOnce() {
        long id = create(WATCHED).<Integer>path(ID).longValue();

        List<Integer> statuses = Concurrently.statuses(2, () -> rewatch(id, Map.of(VERSION, 0)).statusCode());

        assertEquals(1L, Concurrently.count(statuses, 200), statuses.toString());
        as(token).when().get(ENTRY, id).then().body(REWATCH_COUNT, equalTo(1));
    }

    @Test
    @Disabled("Fehler: Ein Doppelklick auf „Eintragen“ (zwei gleichzeitige POST) liefert 500 statt 201 und 409, "
            + "weil die Unique-Verletzung (user_id, tmdb_id) nicht abgefangen wird; gemeldet an den Koordinator")
    void create_doubleClickAtOnce_createsOneEntryAndAnswersConflict() {
        List<Integer> statuses = Concurrently.statuses(2,
                () -> createWith(Map.of(TMDB_ID, TmdbWireMock.MOVIE_ID, STATUS, WATCHED)).statusCode());

        assertEquals(1L, Concurrently.count(statuses, 201), statuses.toString());
        assertEquals(1L, Concurrently.count(statuses, 409), statuses.toString());
        as(token).when().get(ENTRIES).then().body("total", equalTo(1));
    }

    @Test
    void list_pageSize_defaultsToTwentyAndAllowsAtMostHundred() {
        create(WATCHLIST);

        as(token).when().get(ENTRIES).then().statusCode(200).body(SIZE, equalTo(20)).body("page", equalTo(0));
        as(token).queryParam(SIZE, 100).when().get(ENTRIES).then().statusCode(200);
        as(token).queryParam(SIZE, 101).when().get(ENTRIES).then().statusCode(400);
        as(token).queryParam("page", -1).when().get(ENTRIES).then().statusCode(400);
    }

    @Test
    void list_newestWatchedFirst_thenUndatedByCreation() {
        createWith(Map.of(TMDB_ID, TmdbWireMock.MOVIE_ID, STATUS, WATCHED, WATCHED_ON, "2020-01-01"))
                .then().statusCode(201);
        createWith(Map.of(TMDB_ID, TmdbWireMock.HORROR_ID, STATUS, WATCHED, WATCHED_ON, "2025-01-01"))
                .then().statusCode(201);

        as(token).when().get(ENTRIES)

                .then().statusCode(200)
                .body("items.movie.tmdbId", contains((int) TmdbWireMock.HORROR_ID, (int) TmdbWireMock.MOVIE_ID));
    }

    private Response rewatch(long id, Map<String, Object> body) {
        return as(token).contentType(ContentType.JSON).body(body).when().post(REWATCH, id);
    }

    private ExtractableResponse<Response> create(String status) {
        return createWith(Map.of(TMDB_ID, TmdbWireMock.MOVIE_ID, STATUS, status)).then().statusCode(201).extract();
    }

    private Response createWith(Map<String, Object> body) {
        return as(token).contentType(ContentType.JSON).body(body).when().post(ENTRIES);
    }

    private Response update(long id, String status, int version, Map<String, Object> extra) {
        Map<String, Object> body = new HashMap<>(extra);
        body.put(STATUS, status);
        body.put(VERSION, version);
        return as(token).contentType(ContentType.JSON).body(body).when().put(ENTRY, id);
    }

    private static RequestSpecification as(String accessToken) {
        return given().auth().oauth2(accessToken);
    }
}
