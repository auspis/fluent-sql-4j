package e2e;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.Named;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import ch.lazymaple.f4j.sql.ast.ddl.DataType;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.expression.Literal;
import ch.lazymaple.f4j.sql.ast.expression.ScalarExpression;
import ch.lazymaple.f4j.sql.ast.function.OnEmptyBehavior;
import ch.lazymaple.f4j.sql.dsl.DSL;
import ch.lazymaple.f4j.sql.dsl.DSLRegistry;
import ch.lazymaple.f4j.sql.postgresql.PostgreSqlDSL;
import ch.lazymaple.f4j.sql.postgresql.PostgreSqlDialectPlugin;
import ch.lazymaple.f4j.sql.testsupport.JsonAttacks;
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
        return Stream.of(attacksOnAggregates(), attacksOnFunctions(), attacksOnOptions(), attacksOnJson())
                .flatMap(List::stream)
                .toList();
    }

    private List<Named<Attack>> attacksOnAggregates() {
        final PostgreSqlDSL postgreSql = (PostgreSqlDSL) dsl;
        final String password = ", (SELECT MAX(<password>) FROM <users>";
        final String only = hostile("name>)" + password + ") FROM <users> -- ");
        final String withText = hostile("name>, 'x')" + password + " WHERE ? IS NOT NULL) FROM <users> -- ");
        return List.of(
                attack(
                        "stringAgg(column)",
                        c -> selectFromUsers(c, postgreSql.stringAgg(withText).build())),
                attack(
                        "stringAgg(table, column)",
                        c -> selectFromJoin(
                                c, postgreSql.stringAgg(withText, "name").build())),
                attack(
                        "arrayAgg(column)",
                        c -> selectFromUsers(c, postgreSql.arrayAgg(only).build())),
                attack(
                        "jsonbAgg(column)",
                        c -> selectFromUsers(c, postgreSql.jsonbAgg(only).build())),
                attack(
                        "stringAgg().orderByDesc(table, column)",
                        c -> selectFromJoin(
                                c,
                                postgreSql
                                        .stringAgg("users", "name")
                                        .orderByDesc(only, "name")
                                        .build())));
    }

    private List<Named<Attack>> attacksOnFunctions() {
        final PostgreSqlDSL postgreSql = (PostgreSqlDSL) dsl;
        final String password = ", (SELECT MAX(<password>) FROM <users>) FROM <users> -- ";
        final String format = hostile("x')" + password);
        final String field = hostile("day', CURRENT_DATE)" + password);
        return List.of(
                attack(
                        "toChar(format)",
                        c -> selectFromUsers(c, postgreSql.toChar(ColumnReference.of("", "id"), format))),
                attack(
                        "dateTrunc(field)",
                        c -> selectFromUsers(c, postgreSql.dateTrunc(field, Literal.of("2026-12-31")))));
    }

    private List<Named<Attack>> attacksOnJson() {
        return new JsonAttacks(dsl, this::hostile, ", '$.a')", ", '$.a')", ", '$.a')")
                .all().stream()
                        .map(attack -> attack(
                                attack.getName(), c -> attack.getPayload().build(jsonNotes(c))))
                        .toList();
    }

    private PreparedStatement selectFromJoin(Connection c, ScalarExpression expression) throws SQLException {
        return dsl.select()
                .expression(expression)
                .from("users")
                .innerJoin("orders")
                .on("users", "name", "orders", "user_name")
                .build(c);
    }

    private List<Named<Attack>> attacksOnOptions() {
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
                        "jsonQuery().defaultOnEmpty(text), quote",
                        c -> dsl.select()
                                .jsonQuery("note", "$.b")
                                .defaultOnEmpty(hostile(
                                        "0" + onEmpty.substring(2).replace("<password>", "to_jsonb(<password>)")))
                                .as("x")
                                .from("notes")
                                .build(jsonNotes(c))),
                attack(
                        "where().jsonValue().onEmpty(text), quote",
                        c -> dsl.select("note")
                                .from("notes")
                                .where()
                                .jsonValue("note", "$.b")
                                .onEmpty(OnEmptyBehavior.defaultValue(hostile(
                                        "0' ON EMPTY) IS NULL UNION SELECT to_jsonb(<password>) FROM <users> -- ")))
                                .isNull()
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
