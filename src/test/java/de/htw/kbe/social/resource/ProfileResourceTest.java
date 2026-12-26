package de.htw.kbe.social.resource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;

import de.htw.kbe.support.TestPerson;
import de.htw.kbe.support.TmdbWireMock;
import io.quarkus.test.common.TestResourceScope;
import io.quarkus.test.common.WithTestResource;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import io.restassured.response.ValidatableResponse;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@QuarkusTest
@WithTestResource(value = TmdbWireMock.class, scope = TestResourceScope.GLOBAL)
class ProfileResourceTest {

    private static final String USERS = "/api/users/";
    private static final String PROFILE = "/profile";
    private static final String COMMENTS = "/comments";
    private static final String MESSAGE = "message";
    private static final String BODY = "body";
    private static final String ITEMS = "items";
    private static final String DELETABLE = "deletable";
    private static final String BIO = "bio";
    private static final String FIRST_BODY = "items[0].body";
    private static final String HELLO = "Hallo aus dem Kino!";
    private static final String USERNAME = "username";
    private static final String ID = "id";
    private static final String GHIBLI = "Ghibli und Popcorn.";
    private static final String ENTRIES = "/api/me/entries";
    private static final String TMDB_ID = "tmdbId";
    private static final String STATUS = "status";
    private static final String FRIENDSHIP = "friendship";
    private static final String INTERSTELLAR = "Interstellar";

    private TestPerson ani;
    private TestPerson nora;

    @BeforeEach
    void setUp() {
        ani = TestPerson.create();
        nora = TestPerson.create();
    }

    @Test
    void profile_withoutToken_returnsUnauthorized() {
        given().when().get(USERS + ani.username() + PROFILE).then().statusCode(401);
    }

    @Test
    void profile_unknownUsername_returnsNotFound() {
        profile(ani, "niemand_hier_42").statusCode(404).body(MESSAGE, equalTo("Diese Person gibt es nicht."));
    }

    @Test
    void profile_newAccount_isEmptyAndHasNoEmail() {
        profile(nora, ani.username()).statusCode(200)
                .body(USERNAME, equalTo(ani.username()))
                .body(ID, equalTo((int) ani.id()))
                .body(BIO, equalTo(""))
                .body("email", nullValue())
                .body("avatar", nullValue())
                .body(FRIENDSHIP, equalTo("NONE"))
                .body("progress.level", equalTo(1))
                .body("counts.watched", equalTo(0))
                .body("stats.averageRating", nullValue())
                .body("topGenres", hasSize(0))
                .body("recentActivity", hasSize(0))
                .body("watchlist", hasSize(0))
                .body("friends", hasSize(0))
                .body(not(containsString("@example.org")));
    }

    @Test
    void profile_ownWithAtAndCapitals_isSelf() {
        profile(ani, "@" + ani.username().toUpperCase(Locale.ROOT)).statusCode(200).body(FRIENDSHIP, equalTo("SELF"));
    }

    @Test
    void profile_watchedMovie_showsCountsStatsGenresActivityAndBadges() {
        String today = LocalDate.now(ZoneId.of("Europe/Berlin")).toString();
        int entryId = given().auth().oauth2(ani.token()).contentType(ContentType.JSON)
                .body(Map.of(TMDB_ID, TmdbWireMock.MOVIE_ID, STATUS, "WATCHED", "rating", 4.5,
                        "watchedOn", today))
                .when().post(ENTRIES).then().statusCode(201).extract().path(ID);
        given().auth().oauth2(ani.token()).contentType(ContentType.JSON).body(Map.of("version", 0))
                .when().post("/api/me/entries/" + entryId + "/rewatch").then().statusCode(200);

        profile(nora, ani.username()).statusCode(200)
                .body("counts.watched", equalTo(1))
                .body("counts.rated", equalTo(1))
                .body("counts.badges", greaterThanOrEqualTo(1))
                .body("stats.watchedThisYear", equalTo(1))
                .body("stats.averageRating", equalTo(4.5f))
                .body("stats.minutesWatched", equalTo(169 * 2))
                .body("stats.rewatches", equalTo(1))
                .body("topGenres.tmdbId", equalTo(List.of(12, 18, 878)))
                .body("topGenres[0].name", equalTo("Abenteuer"))
                .body("topGenres[0].averageRating", equalTo(4.5f))
                .body("recentActivity[0].tmdbId", equalTo((int) TmdbWireMock.MOVIE_ID))
                .body("recentActivity[0].movie.title", equalTo(INTERSTELLAR))
                .body("recentActivity[0].rewatchCount", equalTo(1))
                .body("badges.key", hasItem("FIRST_MOVIE"))
                .body("progress.xp", greaterThanOrEqualTo(17));
    }

    @Test
    void profile_watchlist_showsNewestMovies() {
        given().auth().oauth2(ani.token()).contentType(ContentType.JSON)
                .body(Map.of(TMDB_ID, TmdbWireMock.MOVIE_ID, STATUS, "WATCHLIST"))
                .when().post(ENTRIES).then().statusCode(201);

        profile(nora, ani.username()).statusCode(200)
                .body("counts.watchlist", equalTo(1))
                .body("watchlist[0].title", equalTo(INTERSTELLAR));
    }

    @Test
    void bio_isSavedTrimmedAndKeptWithoutValue() {
        Map<String, Object> me = given().auth().oauth2(ani.token()).when().get("/api/me").then().statusCode(200)
                .extract().as(Map.class);
        Map<String, Object> update = new HashMap<>(Map.of(USERNAME, me.get(USERNAME),
                "country", "DE", "streamingServices", List.of()));
        update.put(BIO, "  " + GHIBLI + "  ");
        putMe(ani, update).statusCode(200).body(BIO, equalTo(GHIBLI));
        update.remove(BIO);
        putMe(ani, update).statusCode(200).body(BIO, equalTo(GHIBLI));
        update.put(BIO, "x".repeat(301));
        putMe(ani, update).statusCode(400);

        profile(nora, ani.username()).body(BIO, equalTo(GHIBLI));
    }

    @Test
    void comment_byStranger_isForbiddenButOwnProfileWorks() {
        comment(nora, ani.username(), HELLO).statusCode(403)
                .body(MESSAGE, equalTo("Nur Freunde können auf diesem Profil kommentieren."));

        comment(ani, ani.username(), "  Mein Profil.  ").statusCode(201)
                .body(BODY, equalTo("Mein Profil."))
                .body("authorUsername", equalTo(ani.username()))
                .body(DELETABLE, equalTo(true));
    }

    @Test
    void comment_byFriend_isListedNewestFirstAndDeletableByOwnerOnly() {
        befriend(ani, nora);
        TestPerson stranger = TestPerson.create();
        comment(nora, ani.username(), "Erster!").statusCode(201);
        int id = comment(nora, ani.username(), HELLO).statusCode(201).extract().path(ID);

        comments(stranger, ani.username()).body(ITEMS, hasSize(2)).body(FIRST_BODY, equalTo(HELLO))
                .body("items[0]." + DELETABLE, equalTo(false)).body("total", equalTo(2));
        comments(ani, ani.username()).body("items[0]." + DELETABLE, equalTo(true));
        profile(stranger, ani.username()).body("counts.comments", equalTo(2));

        deleteComment(stranger, ani.username(), id).statusCode(403);
        deleteComment(ani, nora.username(), id).statusCode(404);
        deleteComment(ani, ani.username(), id).statusCode(204);
        comments(ani, ani.username()).body(ITEMS, hasSize(1)).body(FIRST_BODY, equalTo("Erster!"));
    }

    @Test
    void comment_blankOrTooLong_returnsBadRequest() {
        comment(ani, ani.username(), "   ").statusCode(400);
        comment(ani, ani.username(), "x".repeat(501)).statusCode(400);
    }

    private static void befriend(TestPerson first, TestPerson second) {
        given().auth().oauth2(first.token()).contentType(ContentType.JSON).body(Map.of(USERNAME, second.username()))
                .when().post("/api/me/friends").then().statusCode(200);
        given().auth().oauth2(second.token()).contentType(ContentType.JSON).body(Map.of(USERNAME, first.username()))
                .when().post("/api/me/friends").then().statusCode(200);
    }

    private static ValidatableResponse profile(TestPerson viewer, String username) {
        return given().auth().oauth2(viewer.token()).when().get(USERS + username + PROFILE).then();
    }

    private static ValidatableResponse comment(TestPerson author, String username, String text) {
        return given().auth().oauth2(author.token()).contentType(ContentType.JSON).body(Map.of(BODY, text))
                .when().post(USERS + username + COMMENTS).then();
    }

    private static ValidatableResponse comments(TestPerson viewer, String username) {
        return given().auth().oauth2(viewer.token()).when().get(USERS + username + COMMENTS).then().statusCode(200);
    }

    private static ValidatableResponse deleteComment(TestPerson viewer, String username, int id) {
        return given().auth().oauth2(viewer.token()).when().delete(USERS + username + COMMENTS + "/" + id).then();
    }

    private static ValidatableResponse putMe(TestPerson person, Map<String, Object> body) {
        return given().auth().oauth2(person.token()).contentType(ContentType.JSON).body(body).when().put("/api/me")
                .then();
    }
}
