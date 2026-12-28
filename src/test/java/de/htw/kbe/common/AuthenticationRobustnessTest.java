package de.htw.kbe.common;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertEquals;

import de.htw.kbe.support.AdminAccount;
import de.htw.kbe.support.OpenApiSpec;
import de.htw.kbe.support.OpenApiSpec.Operation;
import de.htw.kbe.support.TestAccounts;
import de.htw.kbe.support.TmdbWireMock;
import io.quarkus.test.common.TestResourceScope;
import io.quarkus.test.common.WithTestResource;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;

/**
 * Jeder geschützte Endpunkt aus {@code /q/openapi} lehnt fehlende, kaputte und gefälschte JWTs mit {@code 401} im
 * Fehlerformat ab; Nutzer-Tokens bekommen in der Verwaltung {@code 403}, das Verwaltungs-Token unter
 * {@code /api/me} {@code 401} (mit Body prüft JAX-RS zuerst den Body, dann ist es {@code 400}).
 */
@QuarkusTest
@WithTestResource(value = TmdbWireMock.class, scope = TestResourceScope.GLOBAL)
class AuthenticationRobustnessTest {

    /** Bilder sind bewusst öffentlich, damit {@code <img>} sie ohne Token lädt. */
    private static final Set<String> PUBLIC_DESPITE_SPEC = Set.of(
            "GET /api/cosmetics/{key}/image", "GET /api/milestones/{key}/image");

    private static final String ADMIN_PATHS = "/api/admin/";
    private static final String ERROR = "error";
    private static final Base64.Encoder URL = Base64.getUrlEncoder().withoutPadding();

    private String userToken;
    private String adminToken;

    @BeforeEach
    void setUp() {
        userToken = TestAccounts.accessToken();
        adminToken = AdminAccount.accessToken();
    }

    @TestFactory
    Stream<DynamicTest> securedEndpoint_withoutValidToken_returnsUnauthorized() {
        Map<String, String> tokens = new LinkedHashMap<>();
        tokens.put("ohne Token", null);
        tokens.put("Müll statt Token", "abc.def.ghi");
        tokens.put("geänderte Nutzlast", withPayload(userToken, "{\"sub\":\"1\",\"groups\":[\"user\",\"admin\"]}"));
        tokens.put("alg none", unsigned("{\"sub\":\"1\",\"groups\":[\"user\",\"admin\"],\"exp\":4102444800}"));
        return secured().flatMap(operation -> tokens.entrySet().stream()
                .map(token -> DynamicTest.dynamicTest(operation + " " + token.getKey(), () ->
                        send(operation, token.getValue()).then().statusCode(401)
                                .body("status", equalTo(401)).body(ERROR, equalTo("UNAUTHORIZED")))));
    }

    @TestFactory
    Stream<DynamicTest> adminEndpoint_withUserToken_returnsForbidden() {
        return secured().filter(operation -> operation.path().startsWith(ADMIN_PATHS))
                .map(operation -> DynamicTest.dynamicTest(operation.toString(), () ->
                        send(operation, userToken).then().statusCode(403).body(ERROR, equalTo("FORBIDDEN"))));
    }

    @TestFactory
    Stream<DynamicTest> ownData_withAdminToken_returnsUnauthorized() {
        return secured().filter(operation -> operation.path().startsWith("/api/me") && operation.body() == null)
                .map(operation -> DynamicTest.dynamicTest(operation.toString(), () ->
                        send(operation, adminToken).then().statusCode(401)));
    }

    @Test
    @Disabled("Offen: BCrypt liest nur die ersten 72 Byte; 128 Zeichen mit Umlauten sind bis zu 256 Byte")
    void login_withPasswordDifferingAfter72Bytes_isRejected() {
        String email = TestAccounts.uniqueEmail();
        int registered = given().contentType(ContentType.JSON)
                .body(Map.of("email", email, "password", "ä".repeat(50), "username", TestAccounts.uniqueUsername()))
                .when().post("/api/auth/register").then().extract().statusCode();

        if (registered == 201) {
            given().contentType(ContentType.JSON)
                    .body(Map.of("email", email, "password", "ä".repeat(36) + "anders-als-vorher"))
                    .when().post("/api/auth/login")
                    .then().statusCode(401);
        } else {
            assertEquals(400, registered, "Ein zu langes Passwort muss schon bei der Registrierung scheitern");
        }
    }

    private static Stream<Operation> secured() {
        return OpenApiSpec.load().operations().stream()
                .filter(Operation::secured)
                .filter(operation -> !PUBLIC_DESPITE_SPEC.contains(operation.toString()));
    }

    private static io.restassured.response.Response send(Operation operation, String token) {
        RequestSpecification request = given();
        boolean upload = operation.path().endsWith("/image");
        if (operation.body() != null || !upload && Set.of("POST", "PUT").contains(operation.method())) {
            request.contentType(ContentType.JSON).body("{}");
        }
        if (token != null) {
            request.header("Authorization", "Bearer " + token);
        }
        return request.when().request(operation.method(), operation.concretePath());
    }

    private static String withPayload(String token, String payload) {
        String[] parts = token.split("\\.");
        return parts[0] + "." + URL.encodeToString(payload.getBytes(StandardCharsets.UTF_8)) + "." + parts[2];
    }

    private static String unsigned(String payload) {
        return URL.encodeToString("{\"alg\":\"none\",\"typ\":\"JWT\"}".getBytes(StandardCharsets.UTF_8)) + "."
                + URL.encodeToString(payload.getBytes(StandardCharsets.UTF_8)) + ".";
    }
}
