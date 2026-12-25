package de.htw.kbe.gamification.resource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;

import de.htw.kbe.support.TestAccounts;
import de.htw.kbe.support.TmdbWireMock;
import io.quarkus.test.common.TestResourceScope;
import io.quarkus.test.common.WithTestResource;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@QuarkusTest
@WithTestResource(value = TmdbWireMock.class, scope = TestResourceScope.GLOBAL)
class BadgeResourceTest {

    private static final String BADGES = "/api/me/badges";
    private static final int VISIBLE_BADGES = 82;
    private static final String ENTRIES = "/api/me/entries";
    private static final String FIRST = "find { it.key == 'FIRST_MOVIE' }";
    private static final String TEN = "find { it.key == 'MOVIES_10' }";
    private static final String GENRES = "find { it.key == 'TEN_GENRES' }";
    private static final String QUIZ = "find { it.key == 'FIRST_QUIZ_WIN' }";
    private static final String KEYS = "key";
    private static final String HALF_STAR = "HALF_STAR";
    private static final String EARNED = ".earned";
    private static final String FOUNDED = "find { it.key == 'GROUP_FOUNDED' }.earned";
    private static final String PROGRESS = ".progress";
    private static final String TMDB_ID = "tmdbId";
    private static final String STATUS = "status";
    private static final String WATCHED = "WATCHED";

    private String token;

    @BeforeEach
    void setUp() {
        token = TestAccounts.accessToken();
    }

    @Test
    void list_newAccount_showsAllBadgesWithoutAnyEarned() {
        as(token).when().get(BADGES)
                .then().statusCode(200)
                .body("$", hasSize(VISIBLE_BADGES))
                .body(FIRST + EARNED, equalTo(false))
                .body(FIRST + ".earnedAt", nullValue())
                .body(TEN + PROGRESS, equalTo(0))
                .body(TEN + ".goal", equalTo(10))
                .body(TEN + ".category", equalTo("MOVIES"))
                .body(QUIZ + ".available", equalTo(false))
                .body(TEN + ".type", equalTo("MOVIES_WATCHED"))
                .body(TEN + ".nameDe", equalTo("Kleine Tüte Popcorn"))
                .body(GENRES + ".nameEn", equalTo("Pick and mix"))
                .body(FIRST + ".rewards", contains("hand_ticket_stub"))
                .body(TEN + ".rewards", contains("outfit_usher_vest"));
    }

    @Test
    void list_newAccount_followsTheOrderOfTheSheet() {
        as(token).when().get(BADGES)
                .then().statusCode(200)
                .body("[0].key", equalTo("FIRST_MOVIE"))
                .body("[0].descriptionDe", equalTo("Den ersten Film als gesehen eintragen"))
                .body("[1].key", equalTo("AVATAR_SAVED"))
                .body("[2].key", equalTo("ONBOARDING_DONE"))
                .body("hidden", not(hasItem(true)));
    }

    @Test
    void list_hiddenMilestone_appearsOnlyAfterItIsEarned() {
        as(token).when().get(BADGES).then().statusCode(200).body(KEYS, not(hasItem(HALF_STAR)));

        as(token).contentType(ContentType.JSON)
                .body(Map.of(TMDB_ID, TmdbWireMock.MOVIE_ID, STATUS, WATCHED, "rating", 0.5))
                .when().post(ENTRIES).then().statusCode(201);

        as(token).when().get(BADGES)
                .then().statusCode(200)
                .body("$", hasSize(VISIBLE_BADGES + 1))
                .body("find { it.key == 'HALF_STAR' }.hidden", equalTo(true))
                .body("find { it.key == 'HALF_STAR' }.earned", equalTo(true));
    }

    @Test
    void list_movieFromTmdb_countsPeopleCountriesAndRuntime() {
        watch();

        as(token).when().get(BADGES)
                .then().statusCode(200)
                .body("find { it.key == 'DIRECTOR_5' }.progress", equalTo(1))
                .body("find { it.key == 'ACTOR_10' }.progress", equalTo(1))
                .body("find { it.key == 'COUNTRIES_10' }.progress", equalTo(2))
                .body("find { it.key == 'SIX_CONTINENTS' }.progress", equalTo(2))
                .body("find { it.key == 'LONG_MOVIES_10' }.progress", equalTo(1))
                .body("find { it.key == 'HOURS_24' }.progress", equalTo(2));
    }

    @Test
    void list_groupFoundedAndJoined_earnsGroupFounded() {
        String code = as(token).contentType(ContentType.JSON).body(Map.of("name", "Filmclub"))
                .when().post("/api/groups").then().statusCode(201).extract().path("inviteCode");
        String joined = TestAccounts.accessToken();
        as(token).when().get(BADGES).then().body(FOUNDED, equalTo(false));

        as(joined).contentType(ContentType.JSON).body(Map.of("inviteCode", code))
                .when().post("/api/groups/join").then().statusCode(200);

        as(token).when().get(BADGES).then().body(FOUNDED, equalTo(true));
        as(joined).when().get(BADGES).then().body(FOUNDED, equalTo(false));
    }

    @Test
    void list_withoutToken_returnsUnauthorized() {
        given().when().get(BADGES).then().statusCode(401);
    }

    @Test
    void list_afterFirstWatchedMovie_hasFirstMovieAndGenreProgress() {
        watch();

        as(token).when().get(BADGES)
                .then().statusCode(200)
                .body(FIRST + EARNED, equalTo(true))
                .body(FIRST + ".earnedAt", notNullValue())
                .body(TEN + PROGRESS, equalTo(1))
                .body(GENRES + PROGRESS, equalTo(3));
    }

    @Test
    void list_calledTwice_givesBadgeXpOnlyOnce() {
        watch();

        as(token).when().get(BADGES).then().statusCode(200);
        as(token).when().get(BADGES).then().statusCode(200);

        assertEquals(10 + 25, xp());
    }

    @Test
    void list_watchlistOnly_earnsNothing() {
        as(token).contentType(ContentType.JSON).body(Map.of(TMDB_ID, TmdbWireMock.MOVIE_ID, STATUS, "WATCHLIST"))
                .when().post(ENTRIES).then().statusCode(201);

        as(token).when().get(BADGES).then().statusCode(200).body(FIRST + EARNED, equalTo(false));
    }

    @Test
    void deleteEntry_afterBadge_keepsBadge() {
        long id = watch();

        as(token).when().delete(ENTRIES + "/{id}", id).then().statusCode(204);

        as(token).when().get(BADGES)
                .then().statusCode(200)
                .body(FIRST + EARNED, equalTo(true))
                .body(FIRST + PROGRESS, equalTo(1))
                .body(TEN + PROGRESS, equalTo(0));
    }

    private long watch() {
        return as(token).contentType(ContentType.JSON).body(Map.of(TMDB_ID, TmdbWireMock.MOVIE_ID, STATUS, WATCHED))
                .when().post(ENTRIES).then().statusCode(201).extract().<Integer>path("id").longValue();
    }

    private int xp() {
        return as(token).when().get("/api/me/progress").then().statusCode(200).extract().path("xp");
    }

    private static RequestSpecification as(String accessToken) {
        return given().auth().oauth2(accessToken);
    }
}
