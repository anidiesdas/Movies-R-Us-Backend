package de.htw.kbe.common;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.notNullValue;

import com.fasterxml.jackson.databind.JsonNode;
import de.htw.kbe.support.AdminAccount;
import de.htw.kbe.support.OpenApiSpec;
import de.htw.kbe.support.OpenApiSpec.Operation;
import de.htw.kbe.support.TestAccounts;
import de.htw.kbe.support.TmdbWireMock;
import io.quarkus.test.common.TestResourceScope;
import io.quarkus.test.common.WithTestResource;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import io.restassured.response.ValidatableResponse;
import io.restassured.specification.RequestSpecification;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

/**
 * Jeder Endpunkt mit JSON-Body aus {@code /q/openapi} lehnt kaputte Syntax und falsche Typen mit {@code 400} im
 * Fehlerformat ab, nie mit {@code 500}, einer leeren Antwort oder einem stillschweigend umgedeuteten Wert.
 */
@QuarkusTest
@WithTestResource(value = TmdbWireMock.class, scope = TestResourceScope.GLOBAL)
class RequestBodyRobustnessTest {

    private static final String FIELD = "fields.field";
    private static final String TYPE = "type";
    private static final String NOT_A_VALUE = "GIBT_ES_NICHT";
    private static final String EMPTY_ARRAY = "[]";
    private static final String TEXT = "\"x\"";

    /** Bodies, die kein gültiges JSON-Objekt sind. */
    private static final Map<String, String> BROKEN_BODIES = Map.of(
            "kaputtes JSON", "{\"a\":",
            "leerer Body", "",
            "null", "null",
            "Array statt Objekt", EMPTY_ARRAY,
            "Text statt Objekt", TEXT,
            "Zahl statt Objekt", "42",
            "tief verschachtelt", "[".repeat(5000) + "]".repeat(5000));

    private String userToken;
    private String adminToken;

    @BeforeEach
    void setUp() {
        userToken = TestAccounts.accessToken();
        adminToken = AdminAccount.accessToken();
    }

    @TestFactory
    Stream<DynamicTest> brokenBody_onEveryJsonEndpoint_returnsBadRequestWithErrorFormat() {
        return jsonOperations().flatMap(operation -> BROKEN_BODIES.entrySet().stream()
                .map(body -> DynamicTest.dynamicTest(operation + " mit " + body.getKey(), () ->
                        send(operation, body.getValue()).statusCode(400)
                                .body("status", equalTo(400))
                                .body("error", equalTo("BAD_REQUEST"))
                                .body("message", notNullValue())
                                .body("path", notNullValue()))));
    }

    @TestFactory
    Stream<DynamicTest> wrongFieldType_onEveryJsonEndpoint_namesTheField() {
        OpenApiSpec spec = OpenApiSpec.load();
        return jsonOperations(spec).flatMap(operation -> spec.properties(operation.body()).entrySet().stream()
                .flatMap(property -> wrongValues(property.getValue()).stream()
                        .map(value -> DynamicTest.dynamicTest(
                                operation + " mit " + property.getKey() + "=" + value, () ->
                                        send(operation, "{\"" + property.getKey() + "\":" + value + "}")
                                                .statusCode(400)
                                                .body(FIELD, hasItem(property.getKey()))))));
    }

    /**
     * Werte, die für das Schema einer Eigenschaft den falschen Typ haben.
     *
     * @param schema Schema der Eigenschaft
     * @return Werte als JSON-Text
     */
    private static List<String> wrongValues(JsonNode schema) {
        List<String> values = new ArrayList<>();
        if (schema.has("enum")) {
            values.add("\"" + NOT_A_VALUE + "\"");
            values.add("1");
            return values;
        }
        switch (schema.path(TYPE).asText("string")) {
            case "integer" -> values.addAll(List.of("\"abc\"", "1.5", "true"));
            case "number" -> values.addAll(List.of("\"abc\"", "true"));
            case "boolean" -> values.addAll(List.of("\"ja\"", "2"));
            case "array" -> values.addAll(List.of(TEXT, "{}"));
            case "object" -> values.addAll(List.of(TEXT, EMPTY_ARRAY));
            default -> {
                values.add("{}");
                if ("date".equals(schema.path("format").asText())) {
                    // Jackson liest [] bei einem Datum als null und eine Zahl als Tage seit 1970
                    values.addAll(List.of("\"17.12.2026\"", "\"2026-02-30\""));
                } else {
                    values.add(EMPTY_ARRAY);
                }
            }
        }
        return values;
    }

    private static Stream<Operation> jsonOperations() {
        return jsonOperations(OpenApiSpec.load());
    }

    private static Stream<Operation> jsonOperations(OpenApiSpec spec) {
        return spec.operations().stream().filter(operation -> operation.body() != null);
    }

    private ValidatableResponse send(Operation operation, String body) {
        RequestSpecification request = given().contentType(ContentType.JSON).body(body);
        if (operation.secured()) {
            request.auth().oauth2(operation.path().startsWith("/api/admin/") ? adminToken : userToken);
        }
        return request.when().request(operation.method(), operation.concretePath()).then();
    }
}
