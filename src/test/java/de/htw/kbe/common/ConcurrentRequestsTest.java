package de.htw.kbe.common;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertEquals;

import de.htw.kbe.catalog.repository.MovieRepository;
import de.htw.kbe.discovery.repository.TasteProfileRepository;
import de.htw.kbe.gamification.repository.BadgeRepository;
import de.htw.kbe.group.repository.GroupRepository;
import de.htw.kbe.support.TestAccounts;
import de.htw.kbe.support.TestAvatars;
import de.htw.kbe.support.TmdbWireMock;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.common.TestResourceScope;
import io.quarkus.test.common.WithTestResource;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import io.restassured.response.ExtractableResponse;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import jakarta.inject.Inject;
import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.IntUnaryOperator;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

/** Gleichzeitige Anfragen: nie {@code 500}, nie doppelte Daten. */
@QuarkusTest
@WithTestResource(value = TmdbWireMock.class, scope = TestResourceScope.GLOBAL)
class ConcurrentRequestsTest {

    private static final int REQUESTS = 12;
    private static final String ID = "id";
    private static final String ENTRIES = "/api/me/entries";
    private static final String ME = "/api/me";
    private static final List<String> KEYS = List.of("FIRST_MOVIE", "MOVIES_10", "MARATHON", "FIRST_RATING");
    private static final String AVATARS = "/api/me/avatars";
    private static final int MAX_AVATARS = 20;

    @Inject
    MovieRepository movies;

    @Inject
    BadgeRepository badges;

    @Inject
    GroupRepository groups;

    @Inject
    TasteProfileRepository tasteProfiles;

    @Test
    void openMovie_byManyPeopleAtOnce_succeedsForEveryone() throws InterruptedException {
        QuarkusTransaction.requiringNew().run(() -> movies.findByTmdbId(TmdbWireMock.MOVIE_ID)
                .ifPresent(movies::delete));

        List<Integer> status = parallel(i -> given()
                .when().get("/api/movies/{id}", TmdbWireMock.MOVIE_ID).statusCode());

        assertEquals(Collections.nCopies(REQUESTS, 200), status);
    }

    @Test
    void addMovie_sameMovieAtOnce_isStoredOnce() throws InterruptedException {
        String token = TestAccounts.accessToken();

        List<Integer> status = parallel(i -> as(token)
                .body(Map.of("tmdbId", TmdbWireMock.MOVIE_ID, "status", "WATCHED"))
                .when().post(ENTRIES).statusCode());

        assertEquals(1, Collections.frequency(status, 201));
        assertEquals(REQUESTS - 1, Collections.frequency(status, 409));
    }

    @Test
    void pinBadges_atOnce_succeedsEveryTime() throws InterruptedException {
        String token = TestAccounts.accessToken();
        long userId = as(token).when().get(ME).then().statusCode(200).extract().<Integer>path(ID).longValue();
        QuarkusTransaction.requiringNew()
                .run(() -> KEYS.forEach(key -> badges.insertIfMissing(userId, key, Instant.now())));

        List<Integer> status = parallel(i -> as(token)
                .body(Map.of("keys", List.of(KEYS.get(i % KEYS.size()), KEYS.get((i + 1) % KEYS.size()))))
                .when().put("/api/me/badges/pins").statusCode());

        assertEquals(Collections.nCopies(REQUESTS, 200), status);
    }

    @Test
    void leaveGroup_everyoneAtOnce_deletesGroup() throws InterruptedException {
        List<String> tokens = IntStream.range(0, REQUESTS).mapToObj(i -> TestAccounts.accessToken()).toList();
        ExtractableResponse<Response> group = as(tokens.get(0)).body(Map.of("name", "Kinoabend"))
                .when().post("/api/groups").then().statusCode(201).extract();
        int groupId = group.path(ID);
        for (String token : tokens.subList(1, REQUESTS)) {
            as(token).body(Map.of("inviteCode", group.<String>path("inviteCode"))).when().post("/api/groups/join");
        }
        List<Integer> userIds = tokens.stream()
                .map(token -> as(token).when().get(ME).then().extract().<Integer>path(ID)).toList();

        List<Integer> status = parallel(i -> as(tokens.get(i))
                .when().delete("/api/groups/{id}/members/{userId}", groupId, userIds.get(i)).statusCode());

        assertEquals(Collections.nCopies(REQUESTS, 204), status);
        assertEquals(0, QuarkusTransaction.requiringNew().call(() -> groups.count(ID, (long) groupId)));
    }

    @Test
    void tasteProfile_firstRequestsAtOnce_succeedAndStoreOneRow() throws InterruptedException {
        String token = TestAccounts.accessToken();
        as(token).body(Map.of("tmdbId", TmdbWireMock.MOVIE_ID, "status", "WATCHED", "rating", 10))
                .when().post(ENTRIES).then().statusCode(201);
        long userId = as(token).when().get(ME).then().statusCode(200).extract().<Integer>path(ID).longValue();

        List<Integer> status = parallel(i -> as(token).when().get("/api/me/taste-profile").statusCode());

        assertEquals(Collections.nCopies(REQUESTS, 200), status);
        assertEquals(1, QuarkusTransaction.requiringNew().call(() -> tasteProfiles.count("userId", userId)));
    }

    @Test
    void createAvatar_atOnceWithOneSlotLeft_storesExactlyTheMaximum() throws InterruptedException {
        String token = TestAccounts.accessToken();
        for (int i = 1; i < MAX_AVATARS; i++) {
            as(token).body(TestAvatars.starter()).when().post(AVATARS).then().statusCode(201);
        }

        List<Integer> status = parallel(i -> as(token).body(TestAvatars.starter()).when().post(AVATARS)
                .statusCode());

        assertEquals(1, Collections.frequency(status, 201));
        assertEquals(REQUESTS - 1, Collections.frequency(status, 409));
        List<Boolean> active = as(token).when().get(AVATARS).then().statusCode(200).extract().path("active");
        assertEquals(MAX_AVATARS, active.size());
        assertEquals(1, Collections.frequency(active, true));
    }

    @Test
    void activateAvatar_manyAtOnce_leavesExactlyOneActive() throws InterruptedException {
        String token = TestAccounts.accessToken();
        List<Integer> ids = IntStream.range(0, REQUESTS)
                .mapToObj(i -> as(token).body(TestAvatars.starter()).when().post(AVATARS).then().statusCode(201)
                        .extract().<Integer>path(ID))
                .toList();

        List<Integer> status = parallel(i -> as(token).when().post(AVATARS + "/{id}/activate", ids.get(i))
                .statusCode());

        assertEquals(Collections.nCopies(REQUESTS, 200), status);
        List<Boolean> active = as(token).when().get(AVATARS).then().statusCode(200).extract().path("active");
        assertEquals(1, Collections.frequency(active, true));
    }

    private static RequestSpecification as(String token) {
        return given().auth().oauth2(token).contentType(ContentType.JSON);
    }

    private static List<Integer> parallel(IntUnaryOperator request) throws InterruptedException {
        int[] results = new int[REQUESTS];
        List<Thread> threads = IntStream.range(0, REQUESTS)
                .mapToObj(i -> Thread.ofVirtual().start(() -> {
                    results[i] = request.applyAsInt(i);
                }))
                .toList();
        for (Thread thread : threads) {
            thread.join();
        }
        return IntStream.of(results).boxed().toList();
    }
}
