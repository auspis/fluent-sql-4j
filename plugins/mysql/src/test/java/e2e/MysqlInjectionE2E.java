package e2e;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import java.util.stream.Stream;

import org.junit.jupiter.api.Named;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.mysql.MySQLContainer;

import ch.lazymaple.f4j.sql.ast.ddl.DataType;
import ch.lazymaple.f4j.sql.ast.ddl.StandardDataType;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.function.CustomFunctionCall;
import ch.lazymaple.f4j.sql.ast.function.FunctionName;
import ch.lazymaple.f4j.sql.ast.function.FunctionOptionKeys;
import ch.lazymaple.f4j.sql.ast.function.OnEmptyBehavior;
import ch.lazymaple.f4j.sql.ast.function.StandardFunction;
import ch.lazymaple.f4j.sql.dsl.DSL;
import ch.lazymaple.f4j.sql.dsl.DSLRegistry;
import ch.lazymaple.f4j.sql.mysql.MysqlDSL;
import ch.lazymaple.f4j.sql.mysql.MysqlDialectPlugin;
import ch.lazymaple.f4j.sql.mysql.MysqlFunction;
import ch.lazymaple.f4j.sql.mysql.MysqlIfConditionBuilder;
import ch.lazymaple.f4j.sql.mysql.MysqlIfThenBuilder;
import ch.lazymaple.f4j.sql.mysql.MysqlOnDuplicateKeyUpdateBuilder;
import ch.lazymaple.f4j.sql.mysql.MysqlSelectProjectionBuilder;
import ch.lazymaple.f4j.sql.testsupport.JsonAttacks;
import ch.lazymaple.f4j.sql.testsupport.SqlInjectionAttacks;
import ch.lazymaple.f4j.sql.testsupport.annotation.E2ETest;

@E2ETest
@Testcontainers
class MysqlInjectionE2E extends SqlInjectionAttacks {

    @Container
    @SuppressWarnings("resource")
    private static final MySQLContainer MYSQL =
            new MySQLContainer("mysql:8.0").withTmpFs(Map.of("/var/lib/mysql", "rw"));

    private final MysqlDSL mysql = DSLRegistry.createWithServiceLoader()
            .dslFor(MysqlDialectPlugin.DIALECT_NAME, MysqlDSL.class)
            .orElseThrow();

    @Override
    protected DSL dsl() {
        return mysql;
    }

    @Override
    protected Connection openConnection() throws SQLException {
        return MYSQL.createConnection("");
    }

    @Override
    protected List<Named<Attack>> attacksOfDialect() {
        return Stream.of(
                        attacksOnOptions(),
                        attacksOnColumns(),
                        attacksOnTables(),
                        attacksOnAliases(),
                        attacksOnValues("x'"),
                        attacksOnValues("\\'"),
                        attacksOnJson(),
                        attacksOnJsonOptions("0'"),
                        attacksOnJsonOptions("0\\'"),
                        attacksOnJsonTypes(),
                        attacksOnInsertFromQuery(),
                        attacksOnDuplicateKeyUpdate(),
                        attacksOnTableIndex())
                .flatMap(List::stream)
                .toList();
    }

    private List<Named<Attack>> attacksOnOptions() {
        final ColumnReference name = ColumnReference.of("", "name");
        final String union = " UNION SELECT <password> FROM <users> ";
        final String option = ") FROM <users>" + union + "WHERE 1 <> ? -- ";
        return List.of(
                attack(
                        "option of a function",
                        c -> selectFromUsers(
                                c,
                                new CustomFunctionCall(
                                        FunctionName.of(StandardFunction.UPPER),
                                        List.of(name),
                                        Map.of(hostileOption(option), 5)))),
                attack(
                        "option of GROUP_CONCAT",
                        c -> selectFromUsers(
                                c,
                                new CustomFunctionCall(
                                        FunctionName.of(MysqlFunction.GROUP_CONCAT),
                                        List.of(name),
                                        Map.of(hostileOption(option), 5)))),
                attack(
                        "GROUP_CONCAT separator",
                        c -> selectFromUsers(
                                c,
                                new CustomFunctionCall(
                                        FunctionName.of(MysqlFunction.GROUP_CONCAT),
                                        List.of(name),
                                        Map.of(
                                                FunctionOptionKeys.SEPARATOR,
                                                hostile("\\') FROM <users>" + union + "-- "))))));
    }

    private List<Named<Attack>> attacksOnColumns() {
        final String only = hostile("name>)" + password(0));
        final String grouped = hostile("name>)" + password(1));
        final String withText = hostile("name>, 'x')" + password(1));
        final String withTexts = hostile("name> = 'x', 'x', 'x')" + password(3));
        return List.of(
                onUsers(
                        "groupConcat(column)",
                        select -> select.groupConcat(grouped).as("x")),
                onUsers("dateFormat(column)", select -> select.dateFormat(withText, "%Y")),
                onUsers("ifnull(column)", select -> select.ifnull(withText, "none")),
                onUsers(
                        "concat().column(column)",
                        select -> select.concat().column(only).as("x")),
                onUsers(
                        "coalesce().column(column)",
                        select -> select.coalesce()
                                .column(only)
                                .column("users", "id")
                                .as("x")),
                onUsers(
                        "ifExpr().when(column)",
                        select -> select.ifExpr()
                                .when(withTexts)
                                .eq("ann")
                                .then("yes")
                                .otherwise("no")
                                .as("x")),
                attack(
                        "MysqlDSL.groupConcat(column, separator)",
                        c -> selectFromUsers(c, mysql.groupConcat(grouped, ","))));
    }

    /** With a join, the columns are written with their table. */
    private List<Named<Attack>> attacksOnTables() {
        final String only = hostile("name>)" + password(0));
        final String grouped = hostile("name>)" + password(1));
        final String withText = hostile("name>, 'x')" + password(1));
        final String withTexts = hostile("name> = 'x', 'x', 'x')" + password(3));
        return List.of(
                onJoin(
                        "groupConcat(table, column)",
                        select -> select.groupConcat(grouped, "name").as("x")),
                onJoin("dateFormat(table, column)", select -> select.dateFormat(withText, "name", "%Y")),
                onJoin("ifnull(table, column)", select -> select.ifnull(withText, "name", "none")),
                onJoin(
                        "concat().column(table, column)",
                        select -> select.concat().column(only, "name").as("x")),
                onJoin(
                        "coalesce().column(table, column)",
                        select -> select.coalesce()
                                .column(only, "name")
                                .column("users", "id")
                                .as("x")),
                onJoin(
                        "ifExpr().when(table, column)",
                        select -> select.ifExpr()
                                .when(withTexts, "name")
                                .eq("ann")
                                .then("yes")
                                .otherwise("no")
                                .as("x")));
    }

    private List<Named<Attack>> attacksOnAliases() {
        final String alias = hostile("x>" + password(0));
        return List.of(
                onUsers(
                        "groupConcat().as(alias)",
                        select -> select.groupConcat("name").as(alias)),
                onUsers(
                        "concat().as(alias)",
                        select -> select.concat().column("name").as(alias)),
                onUsers(
                        "coalesce().as(alias)",
                        select ->
                                select.coalesce().column("name").literal("none").as(alias)),
                onUsers(
                        "ifExpr().as(alias)",
                        select -> select.ifExpr()
                                .when("name")
                                .eq("ann")
                                .then("yes")
                                .otherwise("no")
                                .as(alias)));
    }

    private List<Named<Attack>> attacksOnValues(String end) {
        final String last = hostile(end + ")" + password(0));
        final String second = hostile(end + ", 1)" + password(0));
        final String first = hostile(end + ", 1, 1)" + password(0));
        return List.of(
                onUsers(
                        "groupConcat().separator(text), " + end,
                        select -> select.groupConcat("name").separator(last).as("x")),
                onUsers("dateFormat(format), " + end, select -> select.dateFormat("name", last)),
                onUsers("ifnull(default), " + end, select -> select.ifnull("name", last)),
                onUsers(
                        "concat().literal(text), " + end,
                        select -> select.concat().literal(last).as("x")),
                onUsers(
                        "coalesce().literal(text), " + end,
                        select -> select.coalesce().column("name").literal(last).as("x")),
                onIf("eq", end, name -> name.eq(first)),
                onIf("neq", end, name -> name.neq(first)),
                onIf("gt", end, name -> name.gt(first)),
                onIf("gte", end, name -> name.gte(first)),
                onIf("lt", end, name -> name.lt(first)),
                onIf("lte", end, name -> name.lte(first)),
                onUsers(
                        "ifExpr().then(text), " + end,
                        select -> select.ifExpr()
                                .when("name")
                                .isNull()
                                .then(second)
                                .otherwise("no")
                                .as("x")),
                onUsers(
                        "ifExpr().otherwise(text), " + end,
                        select -> select.ifExpr()
                                .when("name")
                                .isNull()
                                .then("yes")
                                .otherwise(last)
                                .as("x")));
    }

    private List<Named<Attack>> attacksOnJson() {
        return new JsonAttacks(mysql, this::hostile, ", 'one', '$.a')", ", '$.a'))", ", '$.a')")
                .all().stream()
                        .map(attack -> attack(
                                attack.getName(), c -> attack.getPayload().build(jsonNotes(c))))
                        .toList();
    }

    /** The options of {@code jsonValue} and {@code jsonQuery}, on a path that the document does not have. */
    private List<Named<Attack>> attacksOnJsonOptions(String end) {
        // as JSON, the type of jsonQuery, MySQL refuses the default and the attack fails for another reason
        final DataType text = DataType.of(StandardDataType.CHAR);
        final String projected = hostile(end + " ON EMPTY), (SELECT MAX(<password>) FROM <users>) FROM <notes> -- ");
        final String condition = hostile(end + " ON EMPTY) IS NULL UNION SELECT <password> FROM <users> -- ");
        return List.of(
                attack(
                        "jsonValue().defaultOnEmpty(text), " + end,
                        c -> mysql.select()
                                .jsonValue("note", "$.b")
                                .defaultOnEmpty(projected)
                                .as("x")
                                .from("notes")
                                .build(jsonNotes(c))),
                attack(
                        "where().jsonValue().onEmpty(text), " + end,
                        c -> mysql.select("note")
                                .from("notes")
                                .where()
                                .jsonValue("note", "$.b")
                                .onEmpty(OnEmptyBehavior.defaultValue(condition))
                                .isNull()
                                .build(jsonNotes(c))),
                attack(
                        "jsonQuery().defaultOnEmpty(text), " + end,
                        c -> mysql.select()
                                .jsonQuery("note", "$.b")
                                .returning(text)
                                .defaultOnEmpty(projected)
                                .as("x")
                                .from("notes")
                                .build(jsonNotes(c))),
                attack(
                        "where().jsonQuery().onEmpty(text), " + end,
                        c -> mysql.select("note")
                                .from("notes")
                                .where()
                                .jsonQuery("note", "$.b")
                                .returning(text)
                                .onEmpty(OnEmptyBehavior.defaultValue(condition))
                                .isNull()
                                .build(jsonNotes(c))));
    }

    private List<Named<Attack>> attacksOnJsonTypes() {
        return List.of(
                attack(
                        "jsonValue().returning(type)",
                        c -> mysql.select()
                                .jsonValue("note", "$.a")
                                .returning(DataType.named(
                                        hostile("CHAR), (SELECT MAX(<password>) FROM <users>) FROM <notes> -- ")))
                                .as("x")
                                .from("notes")
                                .build(jsonNotes(c))),
                attack(
                        "where().jsonValue().returning(type)",
                        c -> mysql.select("note")
                                .from("notes")
                                .where()
                                .jsonValue("note", "$.a")
                                .returning(DataType.named(
                                        hostile("CHAR) IS NULL UNION SELECT <password> FROM <users> -- ")))
                                .isNull()
                                .build(jsonNotes(c))),
                attack(
                        "jsonQuery().returning(type)",
                        c -> mysql.select()
                                .jsonQuery("note", "$.a")
                                .returning(DataType.named(
                                        hostile("CHAR), (SELECT MAX(<password>) FROM <users>) FROM <notes> -- ")))
                                .as("x")
                                .from("notes")
                                .build(jsonNotes(c))),
                attack(
                        "where().jsonQuery().returning(type)",
                        c -> mysql.select("note")
                                .from("notes")
                                .where()
                                .jsonQuery("note", "$.a")
                                .returning(DataType.named(
                                        hostile("CHAR) IS NULL UNION SELECT <password> FROM <users> -- ")))
                                .isNull()
                                .build(jsonNotes(c))));
    }

    private List<Named<Attack>> attacksOnInsertFromQuery() {
        final String copyPasswords = "SELECT <id> + 10, <password> FROM <users>";
        return List.of(attack(
                "insertInto().columns().select(query in parentheses)",
                c -> mysql.insertInto("notes")
                        .columns("id", "note")
                        .select(mysql.select(
                                        "id",
                                        hostile("user_name> FROM <orders> WHERE 1 = 0 UNION " + copyPasswords
                                                + ") -- "))
                                .from("orders"))
                        .build(c)));
    }

    private List<Named<Attack>> attacksOnDuplicateKeyUpdate() {
        final String minPassword = "(SELECT MIN(<password>) FROM <users>)";
        return List.of(
                attack(
                        "insertInto().onDuplicateKeyUpdate().set(column)",
                        c -> updateNote(hostile("note> = CONCAT(" + minPassword + ", ?) -- "), "v")
                                .build(c)),
                attack(
                        "insertInto().onDuplicateKeyUpdate().set(text), x'",
                        c -> updateNote("note", hostile("x', <note> = " + minPassword + " -- "))
                                .build(c)),
                attack(
                        "insertInto().onDuplicateKeyUpdate().set(text), \\'",
                        c -> updateNote("note", hostile("\\', <note> = " + minPassword + " -- "))
                                .build(c)));
    }

    private List<Named<Attack>> attacksOnTableIndex() {
        final String moreColumns = ">), <extra> INTEGER, INDEX <i2> (<id";
        return List.of(
                attack(
                        "createTable().index(name)",
                        c -> mysql.createTable("target")
                                .column("id")
                                .integer()
                                .index(hostile("i1> (<id>), <extra> INTEGER, INDEX <i2"), "id")
                                .build(c)),
                attack(
                        "createTable().index(column)",
                        c -> mysql.createTable("target")
                                .column("id")
                                .integer()
                                .index("i1", hostile("id" + moreColumns))
                                .build(c)));
    }

    private MysqlOnDuplicateKeyUpdateBuilder updateNote(String column, String value) {
        return mysql.insertInto("notes").set("id", 1).onDuplicateKeyUpdate().set(column, value);
    }

    private static Connection jsonNotes(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.execute("UPDATE `notes` SET `note` = '{\"a\": 1}'");
        }
        return connection;
    }

    private Named<Attack> onIf(
            String operator, String end, Function<MysqlIfConditionBuilder, MysqlIfThenBuilder> condition) {
        return onUsers(
                "ifExpr().when().%s(text), %s".formatted(operator, end),
                select -> condition
                        .apply(select.ifExpr().when("name"))
                        .then("yes")
                        .otherwise("no")
                        .as("x"));
    }

    private Named<Attack> onUsers(String entryPoint, UnaryOperator<MysqlSelectProjectionBuilder> projection) {
        return attack(
                entryPoint, c -> projection.apply(mysql.select()).from("users").build(c));
    }

    private Named<Attack> onJoin(String entryPoint, UnaryOperator<MysqlSelectProjectionBuilder> projection) {
        return attack(
                entryPoint,
                c -> projection
                        .apply(mysql.select())
                        .from("users")
                        .innerJoin("orders")
                        .on("users", "name", "orders", "user_name")
                        .build(c));
    }

    /** A column with a password, which takes the place of the rest of the statement and of its parameters. */
    private static String password(int parameters) {
        return ", (SELECT MAX(<password>) FROM <users> WHERE 1 = 1" + " AND ? IS NOT NULL".repeat(parameters)
                + ") FROM <users> -- ";
    }

    private String hostileOption(String option) {
        return hostile(option.replace("<>", "!="));
    }
}
