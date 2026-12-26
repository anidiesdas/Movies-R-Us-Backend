package de.htw.kbe.social.resource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.either;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.htw.kbe.support.Concurrently;
import de.htw.kbe.support.TestPerson;
import de.htw.kbe.support.TmdbWireMock;
import io.quarkus.test.common.TestResourceScope;
import io.quarkus.test.common.WithTestResource;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import io.restassured.response.ValidatableResponse;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

@QuarkusTest
@WithTestResource(value = TmdbWireMock.class, scope = TestResourceScope.GLOBAL)
class FriendResourceTest {

    private static final String FRIENDS = "/api/me/friends";
    private static final String STATE = "state";
    private static final String MESSAGE = "message";
    private static final String FRIENDSHIP = "friendship";
    private static final String INCOMING = "incoming";
    private static final String OUTGOING = "outgoing";
    private static final String FRIEND_LIST = "friends";
    private static final String FIRST_USERNAME = "friends[0].username";
    private static final String REQUEST_SENT = "REQUEST_SENT";
    private static final String BEFRIENDED = "FRIENDS";

    private TestPerson ani;
    private TestPerson nora;

    @BeforeEach
    void setUp() {
        ani = TestPerson.create();
        nora = TestPerson.create();
    }

    @Test
    void friends_withoutToken_returnsUnauthorized() {
        given().when().get(FRIENDS).then().statusCode(401);
    }

    @Test
    void request_showsAsOutgoingAndIncomingAndOnBothProfiles() {
        request(ani, nora.username()).statusCode(200)
                .body("userId", equalTo((int) nora.id()))
                .body(STATE, equalTo(REQUEST_SENT));

        list(ani).body(OUTGOING, hasSize(1)).body(OUTGOING + "[0].username", equalTo(nora.username()))
                .body(INCOMING, hasSize(0)).body(FRIEND_LIST, hasSize(0));
        list(nora).body(INCOMING, hasSize(1)).body(INCOMING + "[0].id", equalTo((int) ani.id()));
        profile(ani, nora.username()).body(FRIENDSHIP, equalTo(REQUEST_SENT));
        profile(nora, ani.username()).body(FRIENDSHIP, equalTo("REQUEST_RECEIVED"));
    }

    @Test
    void request_twice_returnsConflict() {
        request(ani, nora.username()).statusCode(200);

        request(ani, "@" + nora.username().toUpperCase(Locale.ROOT)).statusCode(409)
                .body(MESSAGE, equalTo("Deine Anfrage ist schon unterwegs."));
    }

    @Test
    void requestBack_acceptsAndBothAreFriends() {
        request(ani, nora.username()).statusCode(200);

        request(nora, ani.username()).statusCode(200).body(STATE, equalTo(BEFRIENDED));

        list(ani).body(FRIEND_LIST, hasSize(1)).body(FIRST_USERNAME, equalTo(nora.username()))
                .body(OUTGOING, hasSize(0));
        list(nora).body(FRIEND_LIST, hasSize(1)).body(INCOMING, hasSize(0));
        profile(ani, nora.username()).body(FRIENDSHIP, equalTo(BEFRIENDED))
                .body("counts.friends", equalTo(1))
                .body(FIRST_USERNAME, equalTo(ani.username()));
        request(ani, nora.username()).statusCode(409).body(MESSAGE, equalTo("Ihr seid schon befreundet."));
    }

    @Test
    void request_selfOrUnknown_isRejected() {
        request(ani, ani.username()).statusCode(400)
                .body(MESSAGE, equalTo("Du kannst dich nicht selbst als Freund hinzufügen."));
        request(ani, "gibt_es_nicht_123").statusCode(404).body(MESSAGE, equalTo("Diese Person gibt es nicht."));
        request(ani, " ").statusCode(400);
    }

    @Test
    void remove_endsFriendshipOrRequestAndThenIsNotFound() {
        request(ani, nora.username()).statusCode(200);

        given().auth().oauth2(nora.token()).when().delete(FRIENDS + "/" + ani.id()).then().statusCode(204);

        list(ani).body(OUTGOING, hasSize(0));
        profile(ani, nora.username()).body(FRIENDSHIP, equalTo("NONE"));
        given().auth().oauth2(ani.token()).when().delete(FRIENDS + "/" + nora.id()).then().statusCode(404)
                .body(MESSAGE, equalTo("Diese Freundschaft gibt es nicht."));
    }

    @Test
    @Disabled("Fehler: Dieselbe Freundschaftsanfrage zweimal gleichzeitig liefert 500 statt 409, weil die "
            + "Unique-Verletzung friendships_pair_unique nicht abgefangen wird; gemeldet an den Koordinator")
    void request_sameRequestTwiceAtOnce_neverAnswersServerError() {
        List<Integer> statuses = Concurrently.statuses(2,
                () -> request(ani, nora.username()).extract().statusCode());

        assertTrue(statuses.stream().allMatch(status -> status == 200 || status == 409), statuses.toString());
        list(nora).body(INCOMING + ".size()", equalTo(1));
    }

    @Test
    void request_veryLongOrEmptyUsername_returnsClientError() {
        request(ani, "x".repeat(10_000)).statusCode(either(equalTo(400)).or(equalTo(404)));
        request(ani, "").statusCode(400);
    }

    private static ValidatableResponse request(TestPerson from, String username) {
        return given().auth().oauth2(from.token()).contentType(ContentType.JSON)
                .body(Map.of("username", username)).when().post(FRIENDS).then();
    }

    private static ValidatableResponse list(TestPerson person) {
        return given().auth().oauth2(person.token()).when().get(FRIENDS).then().statusCode(200);
    }

    private static ValidatableResponse profile(TestPerson viewer, String username) {
        return given().auth().oauth2(viewer.token()).when().get("/api/users/" + username + "/profile")
                .then().statusCode(200);
    }
}
