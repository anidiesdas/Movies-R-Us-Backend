package de.htw.kbe.support;

import static io.restassured.RestAssured.given;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Liest alle Operationen aus {@code /q/openapi}, damit Tests jeden Endpunkt prüfen können, ohne ihn einzeln zu
 * nennen. Neue Endpunkte sind so automatisch mitgeprüft.
 */
public final class OpenApiOperations {

    private static final Set<String> METHODS = Set.of("get", "post", "put", "delete", "patch");
    private static final String JSON = "application/json";
    private static final String REF = "$ref";
    private static final String EXAMPLE = "example";
    private static final String EXAMPLES = "examples";
    private static final String SCHEMA_PREFIX = "#/components/schemas/";

    private OpenApiOperations() {
    }

    /**
     * Alle Operationen der laufenden Anwendung.
     *
     * @return Operationen, sortiert wie in der Spezifikation
     */
    public static List<Operation> load() {
        Map<String, Object> spec = given().when().get("/q/openapi?format=json")
                .then().statusCode(200).extract().jsonPath().getMap("");
        Map<String, Object> schemas = map(map(spec.get("components")).get("schemas"));
        List<Operation> operations = new ArrayList<>();
        map(spec.get("paths")).forEach((path, item) -> map(item).forEach((method, value) -> {
            if (METHODS.contains(method)) {
                operations.add(Operation.of(method.toUpperCase(Locale.ROOT), path, map(value), schemas));
            }
        }));
        return operations;
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> map(Object value) {
        return value instanceof Map<?, ?> m ? (Map<String, Object>) m : Map.of();
    }

    /**
     * Eine Operation der Spezifikation.
     *
     * @param method         HTTP-Methode in Großbuchstaben
     * @param path           Pfad mit Platzhaltern wie {@code {id}}
     * @param summary        Kurzbeschreibung aus {@code @Operation}
     * @param tags           Tags aus {@code @Tag}
     * @param bodyMediaTypes Medientypen des Request-Bodys, leer ohne Body
     * @param bodyHasExample ob der JSON-Body ein Beispiel hat (am Medientyp oder am Schema)
     */
    public record Operation(String method, String path, String summary, List<String> tags,
            Set<String> bodyMediaTypes, boolean bodyHasExample) {

        static Operation of(String method, String path, Map<String, Object> operation, Map<String, Object> schemas) {
            @SuppressWarnings("unchecked")
            List<String> tags = operation.get("tags") instanceof List<?> list ? (List<String>) list : List.of();
            Map<String, Object> content = map(map(operation.get("requestBody")).get("content"));
            Map<String, Object> json = map(content.get(JSON));
            boolean example = json.containsKey(EXAMPLE) || json.containsKey(EXAMPLES)
                    || schemaHasExample(map(json.get("schema")), schemas);
            return new Operation(method, path, (String) operation.get("summary"), tags, content.keySet(), example);
        }

        private static boolean schemaHasExample(Map<String, Object> schema, Map<String, Object> schemas) {
            if (schema.containsKey(EXAMPLE) || schema.containsKey(EXAMPLES)) {
                return true;
            }
            Object ref = schema.get(REF);
            if (ref instanceof String name && name.startsWith(SCHEMA_PREFIX)) {
                Map<String, Object> target = map(schemas.get(name.substring(SCHEMA_PREFIX.length())));
                return target.containsKey(EXAMPLE) || target.containsKey(EXAMPLES);
            }
            return false;
        }

        /**
         * Ob die Operation einen JSON-Body erwartet.
         *
         * @return {@code true} bei {@code application/json}
         */
        public boolean hasJsonBody() {
            return bodyMediaTypes.contains(JSON);
        }

        /**
         * Pfad mit Beispielwerten statt Platzhaltern: Zahlen für IDs, sonst ein kurzer Text.
         *
         * @return aufrufbarer Pfad
         */
        public String samplePath() {
            return path.replaceAll("\\{(id|userId|tmdbId|proposalId)}", "999999999")
                    .replaceAll("\\{[^}]+}", "unbekannt_x");
        }

        @Override
        public String toString() {
            return method + " " + path;
        }
    }
}
