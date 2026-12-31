package ch.lazymaple.f4j.sql.testsupport;

import java.util.List;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;

import org.junit.jupiter.api.Named;

import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.dsl.DSL;
import ch.lazymaple.f4j.sql.dsl.SelectBuilder;
import ch.lazymaple.f4j.sql.dsl.SelectProjectionBuilder;
import ch.lazymaple.f4j.sql.testsupport.SqlInjectionAttacks.Attack;

/** The attacks on the names of the aggregates and of the window functions of a SELECT. */
record ProjectionAttacks(DSL dsl, UnaryOperator<String> hostile) {

    List<Named<Attack>> all() {
        return Stream.of(onAggregates(), onWindows()).flatMap(List::stream).toList();
    }

    private List<Named<Attack>> onAggregates() {
        final String id = hostile.apply("id>), (SELECT MAX(<password>) FROM <users>) FROM <users> -- ");
        return List.of(
                onUsers("select().sum(column)", select -> select.sum(id)),
                onUsers("select().avg(column)", select -> select.avg(id)),
                onUsers("select().count(column)", select -> select.count(id)),
                onUsers("select().countDistinct(column)", select -> select.countDistinct(id)),
                onUsers("select().min(column)", select -> select.min(id)),
                onJoin("select().sum(table, column)", select -> select.sum(id, "id")),
                onJoin("select().avg(table, column)", select -> select.avg(id, "id")),
                onJoin("select().count(table, column)", select -> select.count(id, "id")),
                onJoin("select().countDistinct(table, column)", select -> select.countDistinct(id, "id")),
                onJoin("select().max(table, column)", select -> select.max(id, "id")),
                onJoin("select().min(table, column)", select -> select.min(id, "id")));
    }

    private List<Named<Attack>> onWindows() {
        final String fromUsers = " FROM <users> UNION SELECT <password> FROM <users> -- ";
        final String name = hostile.apply("name>" + fromUsers);
        final String shifted = hostile.apply("name>, 1) OVER (ORDER BY <id>)" + fromUsers);
        final String partition = hostile.apply("name> ORDER BY <id>)" + fromUsers);
        final String order = hostile.apply("id>)" + fromUsers);
        return List.of(
                onUsers(
                        "lead(column)",
                        select -> select.lead(shifted, 1).orderByAsc("id").as("x")),
                onUsers(
                        "lag().orderByDesc(column)",
                        select -> select.lag("name", 1).orderByDesc(order).as("x")),
                onUsers(
                        "lag().column(column)",
                        select -> select.lag("name", 1)
                                .orderByAsc("id")
                                .column(hostile.apply(
                                        "name> FROM <users> UNION SELECT <name>, <password> FROM <users> -- "))),
                onUsers(
                        "expression(expression, alias)",
                        select -> select.expression(ColumnReference.of("", "name"), name)),
                onJoin(
                        "lag(table, column)",
                        select ->
                                select.lag(shifted, "name", 1).orderByAsc("id").as("x")),
                onJoin(
                        "lead(table, column)",
                        select ->
                                select.lead(shifted, "name", 1).orderByAsc("id").as("x")),
                onJoin(
                        "lag().partitionBy(table, column)",
                        select -> select.lag("users", "name", 1)
                                .partitionBy(partition, "name")
                                .orderByAsc("users", "id")
                                .as("x")),
                onJoin(
                        "lag().orderByAsc(table, column)",
                        select -> select.lag("users", "name", 1)
                                .orderByAsc(order, "id")
                                .as("x")),
                onJoin(
                        "lag().orderByDesc(table, column)",
                        select -> select.lag("users", "name", 1)
                                .orderByDesc(order, "id")
                                .as("x")));
    }

    private Named<Attack> onUsers(String entryPoint, UnaryOperator<SelectProjectionBuilder<?>> projection) {
        return SqlInjectionAttacks.attack(
                entryPoint, c -> projection.apply(dsl.select()).from("users").build(c));
    }

    /** With a join, the columns are written with their table. */
    private Named<Attack> onJoin(String entryPoint, UnaryOperator<SelectProjectionBuilder<?>> projection) {
        return SqlInjectionAttacks.attack(entryPoint, c -> {
            final SelectBuilder select = projection
                    .apply(dsl.select())
                    .from("users")
                    .innerJoin("orders")
                    .on("users", "name", "orders", "user_name");
            return select.build(c);
        });
    }
}
