package de.htw.kbe.common;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertEquals;

import de.htw.kbe.support.AdminAccount;
import de.htw.kbe.support.ParallelRequests;
import de.htw.kbe.support.TestAccounts;
import de.htw.kbe.support.TmdbWireMock;
import io.quarkus.test.common.TestResourceScope;
import io.quarkus.test.common.WithTestResource;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import io.restassured.response.ExtractableResponse;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.IntUnaryOperator;
import org.junit.jupiter.api.Test;

/**
 * Doppelklicks und zwei Geräte: Genau eine Anfrage gewinnt, alle anderen bekommen {@code 409} oder {@code 404},
 * und Erfahrungspunkte zählen genau einmal. Punkte für erreichte Meilensteine (erster Film usw.) kommen dazu und
 * bleiben beim Löschen; gezählt werden deshalb nur die Punkte aus Filmliste und Avatar.
 */
@QuarkusTest
@WithTestResource(value = TmdbWireMock.class, scope = TestResourceScope.GLOBAL)
class ConcurrencyRobustnessTest {

    private static final int REQUESTS = 10;
    private static final String ENTRIES = "/api/me/entries";
    private static final String PROGRESS = "/api/me/progress";
    private static final String BADGES = "/api/me/badges";
    private static final String XP = "xp";
    private static final String TMDB_ID = "tmdbId";
    private static final String ID = "id";

    @Test
    void register_sameAccountAtOnce_createsOneAccount() throws InterruptedException {
        Map<String, String> body = Map.of("email", TestAccounts.uniqueEmail(), "password", TestAccounts.PASSWORD,
                "username", TestAccounts.uniqueUsername());

        List<Integer> status = parallel(i -> given().contentType(ContentType.JSON).body(body)
                .when().post("/api/auth/register").statusCode());

        assertEquals(1, Collections.frequency(status, 201));
        assertEquals(REQUESTS - 1, Collections.frequency(status, 409));
    }

    @Test
    void rewatch_sameVersionAtOnce_countsOnceAndAwardsXpOnce() throws InterruptedException {
        String token = TestAccounts.accessToken();
        ExtractableResponse<Response> entry = as(token)
                .body(Map.of(TMDB_ID, TmdbWireMock.MOVIE_ID, "status", "WATCHED"))
                .when().post(ENTRIES).then().statusCode(201).extract();
        int id = entry.path(ID);
        int version = entry.path("version");

        List<Integer> status = parallel(i -> as(token).body(Map.of("version", version))
                .when().post(ENTRIES + "/{id}/rewatch", id).statusCode());

        assertEquals(1, Collections.frequency(status, 200));
        assertEquals(REQUESTS - 1, Collections.frequency(status, 409));
        assertEquals(1, as(token).when().get(ENTRIES + "/{id}", id).then().extract().<Integer>path("rewatchCount"));
        assertEquals(10 + 3, xpWithoutMilestones(token));
    }

    @Test
    void deleteEntry_atOnce_deletesOnceAndRemovesXp() throws InterruptedException {
        String token = TestAccounts.accessToken();
        int id = as(token).body(Map.of(TMDB_ID, TmdbWireMock.MOVIE_ID, "status", "WATCHED", "rating", 8))
                .when().post(ENTRIES).then().statusCode(201).extract().path(ID);

        List<Integer> status = parallel(i -> as(token).when().delete(ENTRIES + "/{id}", id).statusCode());

        assertEquals(1, Collections.frequency(status, 204));
        assertEquals(REQUESTS - 1, status.stream().filter(code -> code == 404 || code == 409).count());
        assertEquals(0, xpWithoutMilestones(token));
    }

    @Test
    void firstAvatar_savedAtOnce_awardsXpOnce() throws InterruptedException {
        String token = TestAccounts.accessToken();
        Map<String, Object> avatar = Map.of("parts", Map.of("BACKGROUND", "background_cinema", "BODY", "body_base",
                        "FACE", "eyes_wide", "MOUTH", "mouth_smile", "OUTFIT", "outfit_sweater_blue_jeans",
                        "HAIR_FRONT", "hair_shaggy"),
                "skinTone", "SKIN_3", "hairColor", "CHESTNUT", "eyeColor", "LIGHT_BLUE");

        List<Integer> status = parallel(i -> as(token).body(avatar).when().put("/api/me/avatar").statusCode());

        assertEquals(REQUESTS, status.stream().filter(code -> code == 200 || code == 409).count());
        assertEquals(25, xpWithoutMilestones(token));
    }

    @Test
    void groupMovieAndJoin_atOnce_storeOnce() throws InterruptedException {
        String admin = TestAccounts.accessToken();
        String member = TestAccounts.accessToken();
        ExtractableResponse<Response> group = as(admin).body(Map.of("name", "Doppelklick"))
                .when().post("/api/groups").then().statusCode(201).extract();
        int groupId = group.path(ID);

        List<Integer> added = parallel(i -> as(admin).body(Map.of(TMDB_ID, TmdbWireMock.MOVIE_ID))
                .when().post("/api/groups/{id}/movies", groupId).statusCode());
        List<Integer> joined = parallel(i -> as(member).body(Map.of("inviteCode", group.<String>path("inviteCode")))
                .when().post("/api/groups/join").statusCode());

        assertEquals(1, Collections.frequency(added, 201));
        assertEquals(REQUESTS - 1, Collections.frequency(added, 409));
        assertEquals(1, Collections.frequency(joined, 200));
        assertEquals(REQUESTS - 1, Collections.frequency(joined, 409));
        assertEquals(2, as(admin).when().get("/api/groups/{id}", groupId).then().extract()
                .<List<?>>path("members").size());
    }

    @Test
    void createMilestone_sameKeyAtOnce_createsOne() throws InterruptedException {
        String admin = AdminAccount.accessToken();
        Map<String, Object> milestone = Map.of("key", "ROBUST_" + System.nanoTime(), "type", "MOVIES_WATCHED",
                "target", 3, "nameDe", "Drei Filme", "nameEn", "Three movies", "enabled", false);

        List<Integer> status = parallel(i -> as(admin).body(milestone)
                .when().post("/api/admin/milestones").statusCode());

        assertEquals(1, Collections.frequency(status, 201));
        assertEquals(REQUESTS - 1, Collections.frequency(status, 409));
    }

    private static int xpWithoutMilestones(String token) {
        // erst die Abzeichen: ihr Abruf verleiht neue Meilensteine, deren Punkte dann schon im Fortschritt stehen
        List<Integer> milestones = as(token).when().get(BADGES).then().statusCode(200).extract()
                .path("findAll { it.earned }.xp");
        int total = as(token).when().get(PROGRESS).then().statusCode(200).extract().path(XP);
        return total - milestones.stream().mapToInt(Integer::intValue).sum();
    }

    private static RequestSpecification as(String token) {
        return given().auth().oauth2(token).contentType(ContentType.JSON);
    }

    private static List<Integer> parallel(IntUnaryOperator request) throws InterruptedException {
        return ParallelRequests.run(REQUESTS, request);
    }
}
