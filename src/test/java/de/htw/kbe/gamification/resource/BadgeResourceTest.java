package de.htw.kbe.gamification.resource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;

import de.htw.kbe.gamification.dto.XpSource;
import de.htw.kbe.gamification.entity.Badge;
import de.htw.kbe.gamification.repository.BadgeRepository;
import de.htw.kbe.gamification.service.XpService;
import de.htw.kbe.support.TestAccounts;
import de.htw.kbe.support.TmdbWireMock;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.common.TestResourceScope;
import io.quarkus.test.common.WithTestResource;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import jakarta.inject.Inject;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@QuarkusTest
@WithTestResource(value = TmdbWireMock.class, scope = TestResourceScope.GLOBAL)
class BadgeResourceTest {

    private static final String BADGES = "/api/me/badges";
    private static final int VISIBLE_BADGES = 62;
    private static final String ENTRIES = "/api/me/entries";
    private static final String FIRST = "find { it.key == 'FIRST_MOVIE' }";
    private static final String TEN = "find { it.key == 'MOVIES_10' }";
    private static final String GENRES = "find { it.key == 'ALL_GENRES' }";
    private static final String QUIZ = "find { it.key == 'FIRST_QUIZ_WIN' }";
    private static final String KEYS = "key";
    private static final String ZERO_POINTS = "ZERO_POINTS";
    private static final String END_CREDITS = "ALL_MILESTONES";
    private static final String EARNED = ".earned";
    private static final String POINTS = ".xp";
    private static final String LEVEL_5 = "find { it.key == 'LEVEL_5' }";
    private static final int VISIBLE_XP = 25;
    private static final String FOUNDED = "find { it.key == 'GROUP_FOUNDED' }.earned";
    private static final String PROGRESS = ".progress";
    private static final String TMDB_ID = "tmdbId";
    private static final String STATUS = "status";
    private static final String WATCHED = "WATCHED";

    private static final String PINS = BADGES + "/pins";
    private static final String PIN = ".pinPosition";
    private static final String MARATHON = "MARATHON";
    private static final String MOVIES_10 = "MOVIES_10";
    private static final String FIRST_RATING = "FIRST_RATING";
    private static final String MARATHON_PIN = "find { it.key == 'MARATHON' }.pinPosition";
    private static final String MESSAGE = "message";

    private String token;

    @Inject
    BadgeRepository badges;

    @Inject
    XpService xpService;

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
                .body(GENRES + ".nameEn", equalTo("One of everything, please"))
                .body("rewards.flatten()", empty());
    }

    @Test
    void list_newAccount_followsTheOrderOfTheSheet() {
        as(token).when().get(BADGES)
                .then().statusCode(200)
                .body("[0].key", equalTo("FIRST_MOVIE"))
                .body("[0].descriptionDe", equalTo("Den ersten Film als gesehen eintragen"))
                .body("[1].key", equalTo("ONBOARDING_DONE"))
                .body("[2].key", equalTo("FIRST_RATING"))
                .body("hidden", not(hasItem(true)));
    }

    @Test
    void list_hiddenMilestone_appearsOnlyAfterItIsEarned() {
        as(token).when().get(BADGES).then().statusCode(200).body(KEYS, not(hasItem(ZERO_POINTS)));

        as(token).contentType(ContentType.JSON)
                .body(Map.of(TMDB_ID, TmdbWireMock.MOVIE_ID, STATUS, WATCHED, "rating", 0))
                .when().post(ENTRIES).then().statusCode(201);

        as(token).when().get(BADGES)
                .then().statusCode(200)
                .body("$", hasSize(VISIBLE_BADGES + 1))
                .body("find { it.key == 'ZERO_POINTS' }.hidden", equalTo(true))
                .body("find { it.key == 'ZERO_POINTS' }.earned", equalTo(true));
    }

    @Test
    void list_allVisibleMilestonesEarned_earnsEndCreditsWithoutHiddenOnes() {
        long userId = userId();
        List<String> visible = as(token).when().get(BADGES).then().statusCode(200).extract().path(KEYS);

        earn(userId, visible.subList(1, visible.size()));
        as(token).when().get(BADGES).then().statusCode(200).body(KEYS, not(hasItem(END_CREDITS)));

        earn(userId, visible.subList(0, 1));
        as(token).when().get(BADGES)
                .then().statusCode(200)
                .body("$", hasSize(VISIBLE_BADGES + 1))
                .body(KEYS, hasItem(END_CREDITS));
    }

    @Test
    void list_enoughXp_earnsLevelBadgesUpToTheOwnLevel() {
        long userId = userId();
        // 210 XP sind genau Level 5
        QuarkusTransaction.requiringNew()
                .run(() -> xpService.awardOnce(userId, XpSource.AVATAR_CREATED, "level-test", 210));

        as(token).when().get(BADGES)
                .then().statusCode(200)
                .body(LEVEL_5 + EARNED, equalTo(true))
                .body(LEVEL_5 + ".nameDe", equalTo("Stammplatz"))
                .body("find { it.key == 'LEVEL_10' }.earned", equalTo(false))
                .body("find { it.key == 'LEVEL_10' }.progress", equalTo(5))
                .body(KEYS, not(hasItem("LEVEL_100")));
    }

    @Test
    void list_movieFromTmdb_countsPeopleCountriesAndRuntime() {
        watch();

        as(token).when().get(BADGES)
                .then().statusCode(200)
                .body("find { it.key == 'DIRECTOR_10' }.progress", equalTo(1))
                .body("find { it.key == 'ACTOR_10' }.progress", equalTo(1))
                .body("find { it.key == 'COUNTRIES_10' }.progress", equalTo(2))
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
    void list_calledTwice_givesMilestoneXpOnlyOnce() {
        watch();

        as(token).when().get(BADGES).then().statusCode(200);
        as(token).when().get(BADGES).then().statusCode(200).body(FIRST + POINTS, equalTo(VISIBLE_XP));

        assertEquals(10 + VISIBLE_XP, xp());
    }

    @Test
    void list_openBadges_showWhatTheyWillGive() {
        as(token).when().get(BADGES)
                .then().statusCode(200)
                .body(TEN + POINTS, equalTo(VISIBLE_XP))
                .body(LEVEL_5 + POINTS, equalTo(0));
    }

    @Test
    void list_everyCategory_containsBadges() {
        as(token).when().get(BADGES)
                .then().statusCode(200)
                .body("category.unique()", containsInAnyOrder("MOVIES", "PROGRESS", "RATINGS", "GENRES", "SERIES",
                        "VARIETY", "MOMENTS", "SOCIAL"));
    }

    @Test
    void categories_inOrder_tellOnlyHowManyHiddenThereAre() {
        as(token).when().get(BADGES + "/categories")
                .then().statusCode(200)
                .body("categories.key[0]", equalTo("PROGRESS"))
                .body("categories.nameDe[0]", equalTo("Dein Weg"))
                .body("categories.nameEn[0]", equalTo("Your journey"))
                .body("hiddenTotal", equalTo(17))
                .body("size()", equalTo(2));
    }

    @Test
    void categories_withoutToken_returnsUnauthorized() {
        given().when().get(BADGES + "/categories").then().statusCode(401);
    }

    @Test
    void createEntry_hiddenMilestone_gives50Xp() {
        as(token).contentType(ContentType.JSON)
                .body(Map.of(TMDB_ID, TmdbWireMock.MOVIE_ID, STATUS, WATCHED, "rating", 0))
                .when().post(ENTRIES).then().statusCode(201);

        // Film 10, Bewertung 4, erster Film und erste Bewertung sichtbar, 0 Punkte versteckt
        assertEquals(14 + 2 * VISIBLE_XP + 50, xp());
        as(token).when().get(BADGES).then().body("find { it.key == 'ZERO_POINTS' }.xp", equalTo(50));
    }

    @Test
    void createEntry_milestoneLiftsToLevel5_earnsLevelBadgeWithoutXp() {
        long userId = userId();
        // 180 + 10 für den Film reichen nicht für Level 5 (210), erst die Punkte des Meilensteins
        QuarkusTransaction.requiringNew()
                .run(() -> xpService.awardOnce(userId, XpSource.AVATAR_CREATED, "level-test", 180));

        watch();

        assertEquals(180 + 10 + VISIBLE_XP, xp());
        assertEquals(List.of("FIRST_MOVIE", "LEVEL_5"), QuarkusTransaction.requiringNew()
                .call(() -> badges.findByUser(userId).stream().map(Badge::getKey).sorted().toList()));
        as(token).when().get(BADGES)
                .then().body(LEVEL_5 + EARNED, equalTo(true)).body(LEVEL_5 + POINTS, equalTo(0));
        assertEquals(180 + 10 + VISIBLE_XP, xp());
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

    @Test
    void pin_earnedBadges_keepsTheirOrderAndReplacesOldPins() {
        earn(userId(), List.of(MARATHON, MOVIES_10, FIRST_RATING));
        pin(MOVIES_10, MARATHON).then().statusCode(200)
                .body(TEN + PIN, equalTo(1))
                .body(MARATHON_PIN, equalTo(2));

        pin(MARATHON, FIRST_RATING, MOVIES_10).then().statusCode(200);

        as(token).when().get(BADGES)
                .then().statusCode(200)
                .body(MARATHON_PIN, equalTo(1))
                .body("find { it.key == 'FIRST_RATING' }.pinPosition", equalTo(2))
                .body(TEN + PIN, equalTo(3))
                .body(FIRST + PIN, nullValue());
    }

    @Test
    void pin_emptyList_removesAllPins() {
        earn(userId(), List.of(MARATHON));
        pin(MARATHON).then().statusCode(200);

        pin().then().statusCode(200);

        as(token).when().get(BADGES).then().statusCode(200).body("pinPosition.findAll { it != null }", empty());
    }

    @Test
    void pin_invalidSelection_returnsBadRequestAndKeepsPins() {
        earn(userId(), List.of(MARATHON, MOVIES_10, FIRST_RATING, "MOVIES_50"));
        pin(MARATHON).then().statusCode(200);

        pin(MARATHON, MOVIES_10, FIRST_RATING, "MOVIES_50").then().statusCode(400);
        pin(MOVIES_10, MOVIES_10).then().statusCode(400)
                .body(MESSAGE, equalTo("Du kannst jedes Abzeichen nur einmal anpinnen."));
        pin("MOVIES_100").then().statusCode(400)
                .body(MESSAGE, equalTo("Du kannst nur Abzeichen anpinnen, die du schon hast."));
        pin("UNKNOWN").then().statusCode(400);
        as(token).contentType(ContentType.JSON).when().put(PINS).then().statusCode(400);

        as(token).when().get(BADGES)
                .then().body(MARATHON_PIN, equalTo(1));
    }

    @Test
    void pin_otherPerson_keepsOwnPins() {
        earn(userId(), List.of(MARATHON));
        pin(MARATHON).then().statusCode(200);
        final String first = token;
        token = TestAccounts.accessToken();
        earn(userId(), List.of(MARATHON));

        pin().then().statusCode(200);

        as(first).when().get(BADGES).then().body(MARATHON_PIN, equalTo(1));
    }

    @Test
    void pin_withoutToken_returnsUnauthorized() {
        given().contentType(ContentType.JSON).body(Map.of("keys", List.of()))
                .when().put(PINS).then().statusCode(401);
    }

    private Response pin(String... keys) {
        return as(token).contentType(ContentType.JSON).body(Map.of("keys", List.of(keys))).when().put(PINS);
    }

    private long userId() {
        return as(token).when().get("/api/me").then().statusCode(200).extract().<Integer>path("id").longValue();
    }

    private void earn(long userId, List<String> keys) {
        QuarkusTransaction.requiringNew()
                .run(() -> keys.forEach(key -> badges.insertIfMissing(userId, key, Instant.now())));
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
