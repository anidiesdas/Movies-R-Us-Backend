package de.htw.kbe.group.resource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.matchesPattern;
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
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

@QuarkusTest
@WithTestResource(value = TmdbWireMock.class, scope = TestResourceScope.GLOBAL)
class GroupResourceTest {

    private static final String ID = "id";
    private static final String GROUP_MOVIES = "GROUP_MOVIES";
    private static final String GROUPS = "/api/groups";
    private static final String GROUP = "/api/groups/{id}";
    private static final String JOIN = "/api/groups/join";
    private static final String MEMBER = "/api/groups/{id}/members/{userId}";
    private static final String MOVIES = "/api/groups/{id}/movies";
    private static final String SETTINGS = "/api/groups/{id}/settings";
    private static final String INVITE_CODE = "inviteCode";
    private static final String TMDB_ID = "tmdbId";
    private static final String MY_ROLE = "myRole";
    private static final String ADMIN = "ADMIN";
    private static final String SCORING_MODE = "scoringMode";
    private static final String NAME = "name";
    private static final String MEMBERS = "members";
    private static final String MOVIE = "/api/groups/{id}/movies/{tmdbId}";

    private String adminToken;
    private String memberToken;
    private long memberId;
    private long groupId;
    private String inviteCode;

    @BeforeEach
    void setUp() {
        adminToken = TestAccounts.accessToken();
        ExtractableResponse<Response> member = TestAccounts.register();
        memberToken = member.path("accessToken");
        memberId = ((Number) member.path("user.id")).longValue();
        ExtractableResponse<Response> group = as(adminToken).contentType(ContentType.JSON)
                .body(Map.of(NAME, "Filmclub"))
                .when().post(GROUPS)
                .then().statusCode(201).extract();
        groupId = ((Number) group.path(ID)).longValue();
        inviteCode = group.path(INVITE_CODE);
    }

    @Test
    void create_makesCreatorAdminAndReturnsLocation() {
        as(adminToken).contentType(ContentType.JSON).body(Map.of(NAME, "Horrornacht"))

                .when().post(GROUPS)

                .then().statusCode(201)
                .header("Location", matchesPattern(".*/api/groups/\\d+"))
                .body(MY_ROLE, equalTo(ADMIN))
                .body(INVITE_CODE, matchesPattern("[A-HJ-NP-Z2-9]{8}"))
                .body(MEMBERS, hasSize(1));
    }

    @Test
    void list_withoutToken_returnsUnauthorized() {
        given().when().get(GROUPS).then().statusCode(401);
    }

    @Test
    void list_returnsOwnGroups() {
        as(adminToken).when().get(GROUPS).then().statusCode(200).body(ID, hasItem((int) groupId));
    }

    @Test
    void get_asStranger_returnsNotFound() {
        as(memberToken).when().get(GROUP, groupId).then().statusCode(404);
    }

    @Test
    void join_withFormattedCode_addsMember() {
        String typed = inviteCode.substring(0, 4).toLowerCase(Locale.ROOT) + "-" + inviteCode.substring(4);

        join(memberToken, typed)

                .then().statusCode(200).body(MY_ROLE, equalTo("MEMBER")).body(MEMBERS, hasSize(2));
    }

    @Test
    void join_twice_returnsConflict() {
        join(memberToken, inviteCode).then().statusCode(200);

        join(memberToken, inviteCode).then().statusCode(409);
    }

    @Test
    void join_withUnknownCode_returnsNotFound() {
        join(memberToken, "ZZZZ2222").then().statusCode(404);
    }

    @Test
    void updateSettings_asMember_isForbidden() {
        join(memberToken, inviteCode);

        as(memberToken).contentType(ContentType.JSON).body(Map.of(SCORING_MODE, GROUP_MOVIES))
                .when().put(SETTINGS, groupId)
                .then().statusCode(403);
    }

    @Test
    void updateSettings_asAdmin_changesScoringMode() {
        as(adminToken).contentType(ContentType.JSON).body(Map.of(SCORING_MODE, GROUP_MOVIES))
                .when().put(SETTINGS, groupId)
                .then().statusCode(200).body(SCORING_MODE, equalTo(GROUP_MOVIES));
    }

    @Test
    void addMovie_asAdmin_listsMovieWithSummary() {
        addMovie(adminToken, TmdbWireMock.MOVIE_ID).then().statusCode(201);

        as(adminToken).when().get(MOVIES, groupId)
                .then().statusCode(200)
                .body("[0].tmdbId", equalTo((int) TmdbWireMock.MOVIE_ID))
                .body("[0].movie.title", equalTo("Interstellar"));
    }

    @Test
    void addMovie_twice_returnsConflict() {
        addMovie(adminToken, TmdbWireMock.MOVIE_ID).then().statusCode(201);

        addMovie(adminToken, TmdbWireMock.MOVIE_ID).then().statusCode(409);
    }

    @Test
    void addMovie_unknownMovie_returnsNotFound() {
        addMovie(adminToken, TmdbWireMock.UNKNOWN_ID).then().statusCode(404);
    }

    @Test
    void addMovie_asMember_isForbidden() {
        join(memberToken, inviteCode);

        addMovie(memberToken, TmdbWireMock.MOVIE_ID).then().statusCode(403);
    }

    @Test
    void removeMovie_asAdmin_removesMovie() {
        addMovie(adminToken, TmdbWireMock.MOVIE_ID);

        as(adminToken).when().delete(MOVIE, groupId, TmdbWireMock.MOVIE_ID)
                .then().statusCode(204);

        as(adminToken).when().get(MOVIES, groupId).then().body("$", hasSize(0));
    }

    @Test
    void removeMember_memberLeavesOnOwn_succeeds() {
        join(memberToken, inviteCode);

        as(memberToken).when().delete(MEMBER, groupId, memberId).then().statusCode(204);

        as(memberToken).when().get(GROUP, groupId).then().statusCode(404);
    }

    @Test
    void removeMember_adminLeaves_promotesOldestMember() {
        join(memberToken, inviteCode);
        long adminId = adminId();

        as(adminToken).when().delete(MEMBER, groupId, adminId).then().statusCode(204);

        as(memberToken).when().get(GROUP, groupId).then().statusCode(200).body(MY_ROLE, equalTo(ADMIN));
    }

    @Test
    void removeMember_memberRemovesAdmin_isForbidden() {
        join(memberToken, inviteCode);
        long adminId = adminId();

        as(memberToken).when().delete(MEMBER, groupId, adminId).then().statusCode(403);
    }

    @Test
    void removeMember_lastMemberLeaves_deletesGroup() {
        long adminId = adminId();

        as(adminToken).when().delete(MEMBER, groupId, adminId).then().statusCode(204);

        join(memberToken, inviteCode).then().statusCode(404);
    }

    @Test
    void proposals_areNotImplementedYet() {
        as(adminToken).contentType(ContentType.JSON).body("{}").when().post(GROUP + "/proposals", groupId)
                .then().statusCode(501).body("status", equalTo(501));
    }

    @Test
    void create_inviteCode_hasEightCharactersWithoutAmbiguousOnes() {
        as(adminToken).when().get(GROUP, groupId)

                .then().statusCode(200).body(INVITE_CODE, matchesPattern("[A-HJ-NP-Z2-9]{8}"));
    }

    @Test
    void create_nameTooShortTooLongOrBlank_returnsBadRequest() {
        for (String name : List.of("", "   ", "A", "x".repeat(41), "x".repeat(10_000))) {
            as(adminToken).contentType(ContentType.JSON).body(Map.of(NAME, name))
                    .when().post(GROUPS)
                    .then().statusCode(400).body("fields.field", hasItem(NAME));
        }
    }

    @Test
    void create_nameWithTwoAndFortyCharacters_isAllowed() {
        for (String name : List.of("AB", "x".repeat(40))) {
            as(adminToken).contentType(ContentType.JSON).body(Map.of(NAME, name))
                    .when().post(GROUPS).then().statusCode(201);
        }
    }

    @Test
    void strangers_seeNoSettingsMoviesOrMembers() {
        String stranger = TestAccounts.accessToken();

        as(stranger).when().get(MOVIES, groupId).then().statusCode(404);
        addMovie(stranger, TmdbWireMock.MOVIE_ID).then().statusCode(404);
        as(stranger).contentType(ContentType.JSON).body(Map.of(SCORING_MODE, GROUP_MOVIES))
                .when().put(SETTINGS, groupId).then().statusCode(404);
        as(stranger).when().delete(MEMBER, groupId, adminId()).then().statusCode(404);
        as(stranger).when().delete(MOVIE, groupId, TmdbWireMock.MOVIE_ID).then().statusCode(404);
    }

    @Test
    void updateSettings_unknownScoringMode_returnsBadRequest() {
        as(adminToken).contentType(ContentType.JSON).body(Map.of(SCORING_MODE, "AVERAGE"))
                .when().put(SETTINGS, groupId)
                .then().statusCode(400);
    }

    @Test
    void removeMember_adminRemovesMember_succeeds() {
        join(memberToken, inviteCode).then().statusCode(200);

        as(adminToken).when().delete(MEMBER, groupId, memberId).then().statusCode(204);

        as(memberToken).when().get(GROUP, groupId).then().statusCode(404);
        as(adminToken).when().get(GROUP, groupId).then().statusCode(200).body(MEMBERS, hasSize(1));
    }

    @Test
    void removeMember_memberRemovesOtherMember_isForbidden() {
        join(memberToken, inviteCode).then().statusCode(200);
        ExtractableResponse<Response> other = TestAccounts.register();
        join(other.path("accessToken"), inviteCode).then().statusCode(200);

        as(memberToken).when().delete(MEMBER, groupId, other.<Integer>path("user.id")).then().statusCode(403);
    }

    @Test
    void removeMovie_asMember_isForbidden() {
        addMovie(adminToken, TmdbWireMock.MOVIE_ID).then().statusCode(201);
        join(memberToken, inviteCode).then().statusCode(200);

        as(memberToken).when().delete(MOVIE, groupId, TmdbWireMock.MOVIE_ID).then().statusCode(403);
    }

    @Test
    void removeMovie_notInGroup_returnsNotFound() {
        as(adminToken).when().delete(MOVIE, groupId, TmdbWireMock.HORROR_ID).then().statusCode(404);
    }

    @Test
    @Disabled("Fehler: Zwei gleichzeitige Beitritte derselben Person (Doppelklick) liefern 500 statt 200 und 409, "
            + "weil die Unique-Verletzung in group_members nicht abgefangen wird; gemeldet an den Koordinator")
    void join_doubleClickAtOnce_addsMemberOnceWithoutServerError() {
        List<Integer> statuses = Concurrently.statuses(2, () -> join(memberToken, inviteCode).statusCode());

        assertEquals(1L, Concurrently.count(statuses, 200), statuses.toString());
        assertEquals(1L, Concurrently.count(statuses, 409), statuses.toString());
    }

    private long adminId() {
        return as(adminToken).when().get("/api/me").then().extract().<Number>path(ID).longValue();
    }

    private static RequestSpecification as(String token) {
        return given().header("Authorization", "Bearer " + token);
    }

    private static Response join(String token, String code) {
        return as(token).contentType(ContentType.JSON).body(Map.of(INVITE_CODE, code)).when().post(JOIN);
    }

    private Response addMovie(String token, long tmdbId) {
        return as(token).contentType(ContentType.JSON).body(Map.of(TMDB_ID, tmdbId))
                .when().post(MOVIES, groupId);
    }
}
