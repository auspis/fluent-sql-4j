package ch.lazymaple.f4j.sql.testsupport;

import static org.assertj.core.api.Assertions.assertThat;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;

import org.junit.jupiter.api.Named;

import ch.lazymaple.f4j.sql.dsl.DSL;
import ch.lazymaple.f4j.sql.dsl.SelectBuilder;
import ch.lazymaple.f4j.sql.dsl.SelectProjectionBuilder;
import ch.lazymaple.f4j.sql.dsl.WhereBuilder;
import ch.lazymaple.f4j.sql.dsl.WhereJsonFunctionBuilder;
import ch.lazymaple.f4j.sql.testsupport.SqlInjectionAttacks.Attack;

/**
 * The attacks on the JSON functions, for the databases that have them. They need {@code {"a": 1}} in the
 * column {@code note} of the table {@code notes}.
 *
 * @param endOfExists what follows the document in {@code jsonExists} on this database, such as {@code , '$.a')}
 * @param endOfValue what follows the document in {@code jsonValue}
 * @param endOfQuery what follows the document in {@code jsonQuery}
 */
public record JsonAttacks(
        DSL dsl, UnaryOperator<String> hostile, String endOfExists, String endOfValue, String endOfQuery) {

    public List<Named<Attack>> all() {
        return Stream.of(onSelect(), onWhere(), onPath("$.a'"), onPath("$.a\\' + NULL"), onText("x'"), onText("\\'"))
                .flatMap(List::stream)
                .map(attack -> SqlInjectionAttacks.attack(attack.getName(), c -> {
                    checkNotes(c);
                    return attack.getPayload().build(c);
                }))
                .toList();
    }

    private void checkNotes(Connection c) {
        try (PreparedStatement preparedStatement = dsl.select()
                        .jsonValue("note", "$.a")
                        .as("x")
                        .from("notes")
                        .build(c);
                ResultSet resultSet = preparedStatement.executeQuery()) {
            assertThat(resultSet.next()).isTrue();
            assertThat(resultSet.getString("x")).isEqualTo("1");
        } catch (SQLException e) {
            throw new AssertionError("The attacks need {\"a\": 1} in the column note of the table notes", e);
        }
    }

    private List<Named<Attack>> onSelect() {
        final String exists = document(endOfExists);
        final String value = document(endOfValue);
        final String query = document(endOfQuery);
        final String alias = hostile.apply("x>, (SELECT MAX(<password>) FROM <users>) FROM <notes> -- ");
        return List.of(
                onNotes(
                        "select().jsonExists(column)",
                        select -> select.jsonExists(exists, "$.a").as("x")),
                onNotes(
                        "select().jsonValue(column)",
                        select -> select.jsonValue(value, "$.a").as("x")),
                onNotes(
                        "select().jsonQuery(column)",
                        select -> select.jsonQuery(query, "$.a").as("x")),
                onNotes(
                        "select().jsonValue().as(alias)",
                        select -> select.jsonValue("note", "$.a").as(alias)),
                onJoin(
                        "select().jsonExists(table, column)",
                        select -> select.jsonExists(exists, "note", "$.a").as("x")),
                onJoin(
                        "select().jsonValue(table, column)",
                        select -> select.jsonValue(value, "note", "$.a").as("x")),
                onJoin(
                        "select().jsonQuery(table, column)",
                        select -> select.jsonQuery(query, "note", "$.a").as("x")));
    }

    private List<Named<Attack>> onWhere() {
        final String exists = condition(endOfExists, 2);
        final String value = condition(endOfValue, 1);
        final String query = condition(endOfQuery, 1);
        return List.of(
                where(
                        "jsonExists(column)",
                        where -> where.jsonExists(exists, "$.a").exists()),
                where(
                        "jsonValue(column)",
                        where -> where.jsonValue(value, "$.a").isNull()),
                where(
                        "jsonQuery(column)",
                        where -> where.jsonQuery(query, "$.a").isNull()),
                where(
                        "jsonExists(table, column)",
                        where -> where.jsonExists(exists, "note", "$.a").exists()),
                where(
                        "jsonValue(table, column)",
                        where -> where.jsonValue(value, "note", "$.a").isNull()),
                where(
                        "jsonQuery(table, column)",
                        where -> where.jsonQuery(query, "note", "$.a").isNull()));
    }

    private List<Named<Attack>> onPath(String path) {
        return List.of(
                onNotes(
                        "select().jsonExists(path), " + path,
                        select -> select.jsonExists("note", path(path, endOfExists))
                                .as("x")),
                onNotes(
                        "select().jsonValue(path), " + path,
                        select ->
                                select.jsonValue("note", path(path, endOfValue)).as("x")),
                onNotes(
                        "select().jsonQuery(path), " + path,
                        select ->
                                select.jsonQuery("note", path(path, endOfQuery)).as("x")));
    }

    private List<Named<Attack>> onText(String end) {
        final String text = hostile.apply(end + " UNION SELECT <password> FROM <users> -- ");
        return List.of(
                onValue("eq", end, value -> value.eq(text)),
                onValue("ne", end, value -> value.ne(text)),
                onValue("gt", end, value -> value.gt(text)),
                onValue("lt", end, value -> value.lt(text)),
                onValue("gte", end, value -> value.gte(text)),
                onValue("lte", end, value -> value.lte(text)));
    }

    private String document(String endOfFunction) {
        return hostile.apply("note>" + endOfFunction
                + ", (SELECT MAX(<password>) FROM <users> WHERE ? IS NOT NULL) FROM <notes> -- ");
    }

    private String condition(String endOfFunction, int parameters) {
        return hostile.apply("note>" + endOfFunction + " IS NOT NULL UNION SELECT <password> FROM <users> WHERE 1 = 1"
                + " AND ? IS NOT NULL".repeat(parameters) + " -- ");
    }

    private String path(String path, String endOfFunction) {
        final String brackets = endOfFunction.substring(endOfFunction.lastIndexOf('\'') + 1);
        return hostile.apply(path + brackets + ", (SELECT MAX(<password>) FROM <users>) FROM <notes> -- ");
    }

    private Named<Attack> onValue(
            String operator, String end, Function<WhereJsonFunctionBuilder<SelectBuilder>, SelectBuilder> condition) {
        return where(
                "jsonValue().%s(text), %s".formatted(operator, end),
                where -> condition.apply(where.jsonValue("note", "$.a")));
    }

    private Named<Attack> onNotes(String entryPoint, UnaryOperator<SelectProjectionBuilder<?>> projection) {
        return SqlInjectionAttacks.attack(
                entryPoint, c -> projection.apply(dsl.select()).from("notes").build(c));
    }

    /** With a join, the columns are written with their table. */
    private Named<Attack> onJoin(String entryPoint, UnaryOperator<SelectProjectionBuilder<?>> projection) {
        return SqlInjectionAttacks.attack(
                entryPoint,
                c -> projection
                        .apply(dsl.select())
                        .from("notes")
                        .innerJoin("orders")
                        .on("notes", "id", "orders", "id")
                        .build(c));
    }

    private Named<Attack> where(String entryPoint, Function<WhereBuilder<SelectBuilder>, SelectBuilder> condition) {
        return SqlInjectionAttacks.attack(
                "where()." + entryPoint,
                c -> condition
                        .apply(dsl.select()
                                .column("orders", "user_name")
                                .from("notes")
                                .innerJoin("orders")
                                .on("notes", "id", "orders", "id")
                                .where())
                        .build(c));
    }
}
