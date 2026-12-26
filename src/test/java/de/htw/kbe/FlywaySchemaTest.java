package de.htw.kbe;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationInfo;
import org.flywaydb.core.api.MigrationState;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

/**
 * Flyway auf der leeren Datenbank der Dev Services und die Regeln aus KONVENTIONEN.md, Abschnitt 6, für das
 * fertige Schema. Neue Tabellen sind ohne Änderung mitgeprüft.
 */
@QuarkusTest
class FlywaySchemaTest {

    private static final Path MIGRATIONS = Path.of("src", "main", "resources", "db", "migration");
    private static final Pattern SCRIPT = Pattern.compile("V(\\d+)__[a-z0-9_]+\\.sql");

    /** Fremdschlüssel ohne Index beim Anlegen dieser Tests (gemeldet); neue dürfen nicht dazukommen. */
    private static final List<String> KNOWN_WITHOUT_INDEX = List.of(
            "friendships.requester_id", "profile_comments.author_id");

    private static final String FOREIGN_KEYS_WITHOUT_INDEX = """
            select c.conrelid::regclass || '.' || a.attname from pg_constraint c
            join pg_attribute a on a.attrelid = c.conrelid and a.attnum = c.conkey[1]
            where c.contype = 'f' and not exists (
                select 1 from pg_index i where i.indrelid = c.conrelid and i.indkey[0] = c.conkey[1])
            order by 1""";

    @Inject
    Flyway flyway;

    @Inject
    EntityManager entityManager;

    @Test
    void migrations_onEmptyDatabase_areAllAppliedInOrderWithoutPending() throws IOException {
        List<Integer> scripts = scriptVersions();

        MigrationInfo[] applied = flyway.info().applied();

        assertEquals(scripts.size(), applied.length, "jedes Skript genau einmal angewendet");
        for (MigrationInfo info : applied) {
            assertEquals(MigrationState.SUCCESS, info.getState(), info.getScript());
        }
        assertEquals(0, flyway.info().pending().length);
        assertEquals(String.valueOf(scripts.get(scripts.size() - 1)), flyway.info().current().getVersion().toString());
        assertTrue(flyway.validateWithResult().validationSuccessful, "Prüfsummen unverändert");
    }

    @Test
    void migrations_areNumberedWithoutGapsAndNamedInSnakeCase() throws IOException {
        List<Integer> scripts = scriptVersions();

        assertEquals(IntStream.rangeClosed(1, scripts.size()).boxed().toList(), scripts);
    }

    @Test
    void schema_everyTable_hasIdentityIdAndCreatedAt() {
        List<String> missing = strings("""
                select t.table_name from information_schema.tables t
                where t.table_schema = 'public' and t.table_type = 'BASE TABLE'
                  and t.table_name <> 'flyway_schema_history'
                  and (not exists (select 1 from information_schema.columns c where c.table_name = t.table_name
                         and c.column_name = 'id' and c.is_identity = 'YES')
                    or not exists (select 1 from information_schema.columns c where c.table_name = t.table_name
                         and c.column_name = 'created_at' and c.is_nullable = 'NO'
                         and c.data_type = 'timestamp with time zone'))
                order by 1""");

        assertEquals(List.of(), missing, "Tabellen ohne id (identity) oder created_at timestamptz not null");
    }

    @Test
    void schema_newForeignKeys_haveAnIndex() {
        List<String> missing = strings(FOREIGN_KEYS_WITHOUT_INDEX).stream()
                .filter(column -> !KNOWN_WITHOUT_INDEX.contains(column))
                .toList();

        assertEquals(List.of(), missing, "Fremdschlüssel ohne Index (KONVENTIONEN.md 6)");
    }

    @Test
    @Disabled("Fehler: friendships.requester_id und profile_comments.author_id haben keinen Index "
            + "(KONVENTIONEN.md 6, V18); gemeldet an den Koordinator")
    void schema_everyForeignKey_hasAnIndex() {
        assertEquals(List.of(), strings(FOREIGN_KEYS_WITHOUT_INDEX), "Fremdschlüssel ohne Index (KONVENTIONEN.md 6)");
    }

    @Test
    void schema_everyForeignKeyToUsers_cascadesOrSetsNull() {
        List<String> wrong = strings("""
                select c.conrelid::regclass || '.' || a.attname || ' on delete ' || c.confdeltype::text
                from pg_constraint c
                join pg_attribute a on a.attrelid = c.conrelid and a.attnum = c.conkey[1]
                where c.contype = 'f' and c.confrelid = 'users'::regclass and c.confdeltype not in ('c', 'n')
                order by 1""");

        assertEquals(List.of(), wrong, "Konto löschen muss abhängige Zeilen löschen (c) oder lösen (n)");
    }

    @Test
    void schema_jsonColumns_useJsonb() {
        List<String> json = strings("""
                select table_name || '.' || column_name from information_schema.columns
                where table_schema = 'public' and data_type = 'json' order by 1""");

        assertEquals(List.of(), json, "JSON-Spalten als jsonb (KONVENTIONEN.md 6)");
    }

    @SuppressWarnings("unchecked")
    private List<String> strings(String sql) {
        return ((List<Object>) entityManager.createNativeQuery(sql).getResultList()).stream()
                .map(String::valueOf)
                .toList();
    }

    private static List<Integer> scriptVersions() throws IOException {
        try (Stream<Path> files = Files.list(MIGRATIONS)) {
            return files.map(file -> file.getFileName().toString())
                    .map(name -> {
                        Matcher matcher = SCRIPT.matcher(name);
                        assertTrue(matcher.matches(), "Skriptname " + name);
                        return Integer.parseInt(matcher.group(1));
                    })
                    .sorted()
                    .toList();
        }
    }
}
