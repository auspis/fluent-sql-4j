package ch.lazymaple.f4j.sql.testsupport;

import java.util.List;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;

import org.junit.jupiter.api.Named;

import ch.lazymaple.f4j.sql.dsl.DSL;
import ch.lazymaple.f4j.sql.dsl.HavingBuilder;
import ch.lazymaple.f4j.sql.dsl.HavingConditionBuilder;
import ch.lazymaple.f4j.sql.dsl.SelectBuilder;
import ch.lazymaple.f4j.sql.testsupport.SqlInjectionAttacks.Attack;

/** The attacks on the names of the joins, of the conditions and of the groupings of a SELECT. */
record ConditionAttacks(DSL dsl, UnaryOperator<String> hostile) {

    private static final String UNION = " UNION SELECT <password> FROM <users> -- ";

    List<Named<Attack>> all() {
        return Stream.of(onJoins(), onWhere(), onGroupBy(), onHaving(), onHavingAggregates())
                .flatMap(List::stream)
                .toList();
    }

    private List<Named<Attack>> onJoins() {
        final String orders = hostile.apply("orders> ON 1=1" + UNION);
        return List.of(
                SqlInjectionAttacks.attack(
                        "leftJoin(table)",
                        c -> dsl.select("name")
                                .from("users")
                                .leftJoin(orders)
                                .on("users", "name", "orders", "user_name")
                                .build(c)),
                SqlInjectionAttacks.attack(
                        "rightJoin(table)",
                        c -> dsl.select("name")
                                .from("users")
                                .rightJoin(orders)
                                .on("users", "name", "orders", "user_name")
                                .build(c)),
                SqlInjectionAttacks.attack(
                        "fullJoin(table)",
                        c -> dsl.select("name")
                                .from("users")
                                .fullJoin(orders)
                                .on("users", "name", "orders", "user_name")
                                .build(c)));
    }

    private List<Named<Attack>> onWhere() {
        final String name = hostile.apply("name>" + UNION);
        final String nullName = hostile.apply("name> IS NULL" + UNION);
        return List.of(
                onUsers(
                        "where().column(alias, column)",
                        users -> users.where().column("users", nullName).isNull()),
                onJoin(
                        "where().column().eq().column(alias, column), alias",
                        users -> users.where().column("users", "name").eq().column(name, "name")));
    }

    private List<Named<Attack>> onGroupBy() {
        final String name = hostile.apply("name>" + UNION);
        return List.of(
                SqlInjectionAttacks.attack(
                        "groupBy().column(alias, column)",
                        c -> users().groupBy().column("users", name).build(c)),
                SqlInjectionAttacks.attack(
                        "groupBy().column(alias, column), alias",
                        c -> usersWithOrders().groupBy().column(name, "name").build(c)));
    }

    private List<Named<Attack>> onHaving() {
        final String name = hostile.apply("name>" + UNION);
        final String nullName = hostile.apply("name> IS NULL" + UNION);
        return List.of(
                onUsers(
                        "having().column(alias, column)",
                        users -> users.groupBy()
                                .column("name")
                                .having()
                                .column("users", nullName)
                                .isNull()),
                onJoin(
                        "having().column(alias, column), alias",
                        users -> users.groupBy()
                                .column("users", "name")
                                .having()
                                .column(nullName, "name")
                                .isNull()),
                onUsers(
                        "having().column().eq().column(alias, column)",
                        users -> users.groupBy()
                                .column("name")
                                .having()
                                .column("name")
                                .eq()
                                .column("users", name)),
                onJoin(
                        "having().column().eq().column(alias, column), alias",
                        users -> users.groupBy()
                                .column("users", "name")
                                .having()
                                .column("users", "name")
                                .eq()
                                .column(name, "name")));
    }

    private List<Named<Attack>> onHavingAggregates() {
        final String name = hostile.apply("id>) > 0" + UNION);
        return Stream.of(
                        aggregate("count", having -> having.count(name), having -> having.count(name, "id")),
                        aggregate(
                                "countDistinct",
                                having -> having.countDistinct(name),
                                having -> having.countDistinct(name, "id")),
                        aggregate("sum", having -> having.sum(name), having -> having.sum(name, "id")),
                        aggregate("avg", having -> having.avg(name), having -> having.avg(name, "id")),
                        aggregate("min", having -> having.min(name), having -> having.min(name, "id")),
                        aggregate("max", having -> having.max(name), having -> having.max(name, "id")))
                .flatMap(List::stream)
                .toList();
    }

    private List<Named<Attack>> aggregate(
            String function,
            Function<HavingBuilder, HavingConditionBuilder> onColumn,
            Function<HavingBuilder, HavingConditionBuilder> onAlias) {
        return List.of(
                onUsers(
                        "having().%s(column)".formatted(function),
                        users -> onColumn.apply(users.groupBy().column("name").having())
                                .isNull()),
                onJoin(
                        "having().%s(alias, column), alias".formatted(function),
                        users -> onAlias.apply(
                                        users.groupBy().column("users", "name").having())
                                .isNull()));
    }

    private Named<Attack> onUsers(String entryPoint, UnaryOperator<SelectBuilder> condition) {
        return SqlInjectionAttacks.attack(
                entryPoint, c -> condition.apply(users()).build(c));
    }

    /** With a join, the columns are written with their table. */
    private Named<Attack> onJoin(String entryPoint, UnaryOperator<SelectBuilder> condition) {
        return SqlInjectionAttacks.attack(
                entryPoint, c -> condition.apply(usersWithOrders()).build(c));
    }

    private SelectBuilder users() {
        return dsl.select("name").from("users").as("users");
    }

    private SelectBuilder usersWithOrders() {
        return dsl.select("name").from("users").innerJoin("orders").on("users", "name", "orders", "user_name");
    }
}
