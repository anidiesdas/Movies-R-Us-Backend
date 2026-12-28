package de.htw.kbe.support;

import static io.restassured.RestAssured.given;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Liest {@code /q/openapi} der laufenden Anwendung, damit Robustheitstests jeden Endpunkt erfassen, auch neue.
 */
public final class OpenApiSpec {

    private static final Set<String> METHODS = Set.of("get", "post", "put", "delete", "patch");
    private static final String JSON = "application/json";
    private static final String REF = "$ref";
    private static final String PROPERTIES = "properties";

    private final JsonNode root;

    private OpenApiSpec(JsonNode root) {
        this.root = root;
    }

    /**
     * Lädt die Beschreibung von {@code /q/openapi}.
     *
     * @return Beschreibung aller Endpunkte
     */
    public static OpenApiSpec load() {
        String body = given().queryParam("format", "json").when().get("/q/openapi")
                .then().statusCode(200).extract().asString();
        try {
            return new OpenApiSpec(new ObjectMapper().readTree(body));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /**
     * Alle Endpunkte.
     *
     * @return Endpunkte in der Reihenfolge der Beschreibung
     */
    public List<Operation> operations() {
        List<Operation> operations = new ArrayList<>();
        root.path("paths").properties().forEach(path -> path.getValue().properties().forEach(entry -> {
            if (METHODS.contains(entry.getKey())) {
                JsonNode operation = entry.getValue();
                JsonNode schema = operation.path("requestBody").path("content").path(JSON).path("schema");
                operations.add(new Operation(entry.getKey().toUpperCase(java.util.Locale.ROOT), path.getKey(),
                        operation.path("security").size() > 0, schema.isMissingNode() ? null : resolve(schema)));
            }
        }));
        return operations;
    }

    /**
     * Eigenschaften eines Objekt-Schemas mit aufgelösten Verweisen.
     *
     * @param schema Schema eines Objekts
     * @return Name und Schema jeder Eigenschaft
     */
    public Map<String, JsonNode> properties(JsonNode schema) {
        Map<String, JsonNode> properties = new LinkedHashMap<>();
        schema.path(PROPERTIES).properties()
                .forEach(property -> properties.put(property.getKey(), resolve(property.getValue())));
        return properties;
    }

    private JsonNode resolve(JsonNode schema) {
        JsonNode current = schema;
        while (current.has(REF)) {
            String name = current.get(REF).asText().substring("#/components/schemas/".length());
            current = root.path("components").path("schemas").path(name);
        }
        if (current.has("allOf")) {
            for (JsonNode part : current.get("allOf")) {
                JsonNode resolved = resolve(part);
                if (resolved.has(PROPERTIES) || resolved.has("enum") || resolved.has("type")) {
                    return resolved;
                }
            }
        }
        return current;
    }

    /**
     * Ein Endpunkt.
     *
     * @param method  HTTP-Methode
     * @param path    Pfad mit Platzhaltern wie {@code {id}}
     * @param secured {@code true}, wenn die Beschreibung ein JWT verlangt
     * @param body    Schema des JSON-Bodys oder {@code null}
     */
    public record Operation(String method, String path, boolean secured, JsonNode body) {

        /**
         * Pfad mit {@code 1} für jeden Platzhalter.
         *
         * @return aufrufbarer Pfad
         */
        public String concretePath() {
            return path.replaceAll("\\{[^}]+}", "1");
        }

        @Override
        public String toString() {
            return method + " " + path;
        }
    }
}
