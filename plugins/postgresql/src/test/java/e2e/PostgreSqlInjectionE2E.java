package e2e;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import org.junit.jupiter.api.Named;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import ch.lazymaple.f4j.sql.ast.ddl.DataType;
import ch.lazymaple.f4j.sql.ast.function.OnEmptyBehavior;
import ch.lazymaple.f4j.sql.dsl.DSL;
import ch.lazymaple.f4j.sql.dsl.DSLRegistry;
import ch.lazymaple.f4j.sql.postgresql.PostgreSqlDSL;
import ch.lazymaple.f4j.sql.postgresql.PostgreSqlDialectPlugin;
import ch.lazymaple.f4j.sql.testsupport.SqlInjectionAttacks;
import ch.lazymaple.f4j.sql.testsupport.annotation.E2ETest;

@E2ETest
@Testcontainers
class PostgreSqlInjectionE2E extends SqlInjectionAttacks {

    @Container
    private static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:19-alpine");

    private final DSL dsl = DSLRegistry.createWithServiceLoader()
            .dslFor(PostgreSqlDialectPlugin.DIALECT_NAME)
            .orElseThrow();

    @Override
    protected DSL dsl() {
        return dsl;
    }

    @Override
    protected Connection openConnection() throws SQLException {
        return POSTGRES.createConnection("");
    }

    @Override
    protected List<Named<Attack>> attacksOfDialect() {
        final PostgreSqlDSL postgreSql = (PostgreSqlDSL) dsl;
        final String fromUsers = " FROM <users> UNION SELECT <password> FROM <users> -- ";
        final String returning = "text>) FROM <notes> UNION SELECT <password> FROM <users> -- ";
        final String onEmpty = "'0' ON EMPTY) FROM <notes> UNION SELECT <password> FROM <users> -- ";
        return List.of(
                attack(
                        "stringAgg().orderBy(column)",
                        c -> selectFromUsers(
                                c,
                                postgreSql
                                        .stringAgg("name")
                                        .orderBy(hostile("name>)" + fromUsers))
                                        .build())),
                attack(
                        "arrayAgg().orderBy(column)",
                        c -> selectFromUsers(
                                c,
                                postgreSql
                                        .arrayAgg("name")
                                        .orderBy(hostile(
                                                "name>) FROM <users> UNION SELECT ARRAY[<password>] FROM <users> -- "))
                                        .build())),
                attack(
                        "jsonbAgg().orderBy(column)",
                        c -> selectFromUsers(
                                c,
                                postgreSql
                                        .jsonbAgg("name")
                                        .orderBy(
                                                hostile(
                                                        "name>) FROM <users> UNION SELECT to_jsonb(<password>) FROM <users> -- "))
                                        .build())),
                attack(
                        "stringAgg().orderByDesc(column)",
                        c -> selectFromUsers(
                                c,
                                postgreSql
                                        .stringAgg("name")
                                        .orderByDesc(hostile("name>)" + fromUsers))
                                        .build())),
                attack(
                        "stringAgg().orderBy(table, column)",
                        c -> dsl.selectAll()
                                .from(
                                        dsl.select()
                                                .expression(postgreSql
                                                        .stringAgg("name")
                                                        .orderBy(
                                                                hostile(
                                                                        "name>) FROM <users>) AS x UNION SELECT <password> FROM <users> -- "),
                                                                "name")
                                                        .build())
                                                .as("names")
                                                .from("users"),
                                        "s")
                                .build(c)),
                attack(
                        "stringAgg().separator(text)",
                        c -> selectFromUsers(
                                c,
                                postgreSql
                                        .stringAgg("name")
                                        .separator(hostile("')" + fromUsers))
                                        .build())),
                attack(
                        "jsonValue().returning(type)",
                        c -> dsl.select()
                                .jsonValue("note", "$.a")
                                .returning(DataType.named(hostile(returning)))
                                .as("x")
                                .from("notes")
                                .build(jsonNotes(c))),
                attack(
                        "jsonQuery().returning(type)",
                        c -> dsl.select()
                                .jsonQuery("note", "$.a")
                                .returning(DataType.named(hostile(returning)))
                                .as("x")
                                .from("notes")
                                .build(jsonNotes(c))),
                attack(
                        "jsonValue().defaultOnEmpty(text)",
                        c -> dsl.select()
                                .jsonValue("note", "$.b")
                                .defaultOnEmpty(hostile(onEmpty))
                                .as("x")
                                .from("notes")
                                .build(jsonNotes(c))),
                attack(
                        "jsonValue().defaultOnEmpty(text), quote",
                        c -> dsl.select()
                                .jsonValue("note", "$.b")
                                .defaultOnEmpty(hostile("0" + onEmpty.substring(2)))
                                .as("x")
                                .from("notes")
                                .build(jsonNotes(c))),
                attack(
                        "jsonQuery().defaultOnEmpty(text)",
                        c -> dsl.select()
                                .jsonQuery("note", "$.b")
                                .defaultOnEmpty(hostile(onEmpty.replace("<password>", "to_jsonb(<password>)")))
                                .as("x")
                                .from("notes")
                                .build(jsonNotes(c))),
                attack(
                        "where().jsonValue().onEmpty(text)",
                        c -> dsl.select("note")
                                .from("notes")
                                .where()
                                .jsonValue("note", "$.b")
                                .onEmpty(OnEmptyBehavior.defaultValue(hostile(
                                        "'0' ON EMPTY) IS NULL UNION SELECT to_jsonb(<password>) FROM <users> -- ")))
                                .isNull()
                                .build(jsonNotes(c))),
                attack(
                        "where().jsonValue().returning(type)",
                        c -> dsl.select("note")
                                .from("notes")
                                .where()
                                .jsonValue("note", "$.a")
                                .returning(DataType.named(
                                        hostile("text>) IS NULL UNION SELECT to_jsonb(<password>) FROM <users> -- ")))
                                .isNull()
                                .build(jsonNotes(c))));
    }

    private Connection jsonNotes(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.execute("ALTER TABLE \"notes\" ALTER COLUMN \"note\" TYPE JSONB USING '{\"a\": 1}'::jsonb");
        }
        return connection;
    }
}
