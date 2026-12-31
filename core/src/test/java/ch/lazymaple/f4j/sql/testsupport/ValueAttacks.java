package ch.lazymaple.f4j.sql.testsupport;

import java.util.List;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;

import org.junit.jupiter.api.Named;

import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.function.Concat;
import ch.lazymaple.f4j.sql.dsl.DSL;
import ch.lazymaple.f4j.sql.dsl.HavingConditionBuilder;
import ch.lazymaple.f4j.sql.dsl.SelectBuilder;
import ch.lazymaple.f4j.sql.dsl.WhereConditionBuilder;
import ch.lazymaple.f4j.sql.testsupport.SqlInjectionAttacks.Attack;

/** The attacks on the values, which are parameters: some drivers write them in the SQL on their own. */
record ValueAttacks(DSL dsl, UnaryOperator<String> hostile) {

    List<Named<Attack>> all() {
        return Stream.of("x'", "\\'")
                .flatMap(end -> Stream.of(onWhere(end), onHaving(end), onWrites(end), onConcat(end)))
                .flatMap(List::stream)
                .toList();
    }

    private List<Named<Attack>> onWhere(String end) {
        final String text = hostile.apply(end + " UNION SELECT <password> FROM <users> -- ");
        final String listed = hostile.apply(end + ") UNION SELECT <password> FROM <users> -- ");
        return List.of(
                where("eq", end, name -> name.eq(text)),
                where("ne", end, name -> name.ne(text)),
                where("gt", end, name -> name.gt(text)),
                where("lt", end, name -> name.lt(text)),
                where("gte", end, name -> name.gte(text)),
                where("lte", end, name -> name.lte(text)),
                where("like", end, name -> name.like(text)),
                where("in", end, name -> name.in("ann", listed)));
    }

    private List<Named<Attack>> onHaving(String end) {
        final String text = hostile.apply(end + " UNION SELECT <password> FROM <users> -- ");
        final String listed = hostile.apply(end + ") UNION SELECT <password> FROM <users> -- ");
        return List.of(
                having("eq", end, name -> name.eq(text)),
                having("ne", end, name -> name.ne(text)),
                having("gt", end, name -> name.gt(text)),
                having("lt", end, name -> name.lt(text)),
                having("gte", end, name -> name.gte(text)),
                having("lte", end, name -> name.lte(text)),
                having("like", end, name -> name.like(text)),
                having("in", end, name -> name.in("ann", listed)));
    }

    private List<Named<Attack>> onWrites(String end) {
        final String maxPassword = "(SELECT MAX(<password>) FROM <users>)";
        final String values = hostile.apply(end + "), (9, " + maxPassword + ") -- ");
        final String text = hostile.apply(end + " || " + maxPassword + " -- ");
        final String insertedText = hostile.apply(end + " || " + maxPassword + ") -- ");
        final String insertedRows = hostile.apply(
                end + " FROM <users> AS <s> WHERE <id> = 2 UNION SELECT <id> + 10, <password> FROM <users> -- ");
        final String assignment = hostile.apply(end + ", <note> = " + maxPassword + " -- ");
        return List.of(
                insert("insertInto().set(column, text)", end, values),
                update("update().set(column, text)", end, text),
                update("update().set(column, text), assignment", end, assignment),
                mergeUpdate("merge whenMatched().set(column, text)", end, text),
                mergeUpdate("merge whenMatched().set(column, text), assignment", end, assignment),
                mergeInsert("merge whenNotMatched().set(column, text)", end, insertedText),
                mergeInsert("merge whenNotMatched().set(column, text), INSERT", end, insertedRows));
    }

    private List<Named<Attack>> onConcat(String end) {
        final String separator = hostile.apply(end + ", <name>) FROM <users> UNION SELECT <password> FROM <users> -- ");
        final ColumnReference name = ColumnReference.of("", "name");
        return List.of(SqlInjectionAttacks.attack(
                entryPoint("Concat separator", end),
                c -> dsl.select()
                        .expression(Concat.concatWithSeparator(separator, name, name))
                        .from("users")
                        .build(c)));
    }

    private Named<Attack> insert(String method, String end, String text) {
        return SqlInjectionAttacks.attack(
                entryPoint(method, end),
                c -> dsl.insertInto("notes").set("id", 8).set("note", text).build(c));
    }

    private Named<Attack> update(String method, String end, String text) {
        return SqlInjectionAttacks.attack(
                entryPoint(method, end),
                c -> dsl.update("notes")
                        .set("note", text)
                        .where()
                        .column("id")
                        .eq(1)
                        .build(c));
    }

    private Named<Attack> mergeUpdate(String method, String end, String text) {
        return SqlInjectionAttacks.attack(
                entryPoint(method, end),
                c -> dsl.mergeInto("notes")
                        .as("t")
                        .using("users", "s")
                        .on("t", "id", "s", "id")
                        .whenMatched()
                        .set("note", text)
                        .whenNotMatched()
                        .set("id", ColumnReference.of("s", "id"))
                        .set("note", ColumnReference.of("s", "name"))
                        .build(c));
    }

    private Named<Attack> mergeInsert(String method, String end, String text) {
        return SqlInjectionAttacks.attack(
                entryPoint(method, end),
                c -> dsl.mergeInto("notes")
                        .as("t")
                        .using("users", "s")
                        .on("t", "id", "s", "id")
                        .whenNotMatched()
                        .set("id", ColumnReference.of("s", "id"))
                        .set("note", text)
                        .build(c));
    }

    private Named<Attack> where(
            String operator, String end, Function<WhereConditionBuilder<SelectBuilder>, SelectBuilder> condition) {
        return SqlInjectionAttacks.attack(
                entryPoint("where().column().%s(text)".formatted(operator), end),
                c -> condition
                        .apply(dsl.select("name").from("users").where().column("name"))
                        .build(c));
    }

    private Named<Attack> having(
            String operator, String end, Function<HavingConditionBuilder, SelectBuilder> condition) {
        return SqlInjectionAttacks.attack(
                entryPoint("having().column().%s(text)".formatted(operator), end),
                c -> condition
                        .apply(dsl.select("name")
                                .from("users")
                                .groupBy()
                                .column("name")
                                .having()
                                .column("name"))
                        .build(c));
    }

    private String entryPoint(String method, String end) {
        return "%s, %s".formatted(method, end);
    }
}
