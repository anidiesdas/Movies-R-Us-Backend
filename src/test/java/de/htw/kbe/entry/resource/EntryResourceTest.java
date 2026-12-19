package de.htw.kbe.entry.resource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;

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
    private static final String COLLECTION = ENTRIES + "/collection";
    private static final String COLLECTION_ID = "collectionId";
    private static final String REWATCH_COUNT = "rewatchCount";
    private static final String CREATED = "created";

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
        as(token).queryParam("size", 0).when().get(ENTRIES).then().statusCode(400);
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
    void markCollection_newParts_createsOneEntryPerReleasedPart() {
        markCollection()

                .then().statusCode(200)
                .body("name", equalTo("Star Wars Collection"))
                .body(CREATED, equalTo(2))
                .body("skipped", equalTo(1))
                .body("entries.tmdbId", contains((int) TmdbWireMock.COLLECTION_PART_ID,
                        (int) TmdbWireMock.COLLECTION_SECOND_PART_ID))
                .body("entries.status", contains(WATCHED, WATCHED));
    }

    @Test
    void markCollection_twice_createsNoDuplicates() {
        markCollection().then().statusCode(200);

        markCollection().then().statusCode(200).body(CREATED, equalTo(0)).body("unchanged", equalTo(2));
        as(token).queryParam(STATUS, WATCHED).when().get(ENTRIES).then().body(ITEMS, hasSize(2));
    }

    @Test
    void markCollection_partOnWatchlist_switchesItToWatched() {
        createWith(Map.of(TMDB_ID, TmdbWireMock.COLLECTION_PART_ID, STATUS, WATCHLIST)).then().statusCode(201);

        markCollection().then().statusCode(200).body(CREATED, equalTo(1)).body("updated", equalTo(1));
        as(token).queryParam(STATUS, WATCHLIST).when().get(ENTRIES).then().body(ITEMS, hasSize(0));
    }

    @Test
    void markCollection_unknownCollection_returnsNotFound() {
        as(token).contentType(ContentType.JSON).body(Map.of(COLLECTION_ID, TmdbWireMock.UNKNOWN_ID))
                .when().post(COLLECTION).then().statusCode(404);
    }

    private Response markCollection() {
        return as(token).contentType(ContentType.JSON).body(Map.of(COLLECTION_ID, TmdbWireMock.COLLECTION_ID))
                .when().post(COLLECTION);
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
