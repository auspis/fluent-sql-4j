package ch.lazymaple.f4j.sql.testsupport;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import ch.lazymaple.f4j.sql.ast.SqlTerm;
import ch.lazymaple.f4j.sql.ast.ddl.ColumnDefinition;
import ch.lazymaple.f4j.sql.ast.ddl.ConstraintDefinition;
import ch.lazymaple.f4j.sql.ast.ddl.ConstraintDefinition.CheckConstraintDefinition;
import ch.lazymaple.f4j.sql.ast.ddl.ConstraintDefinition.DefaultConstraintDefinition;
import ch.lazymaple.f4j.sql.ast.ddl.CreateTableStatement;
import ch.lazymaple.f4j.sql.ast.ddl.DataType;
import ch.lazymaple.f4j.sql.ast.ddl.TableDefinition;
import ch.lazymaple.f4j.sql.ast.expression.Cast;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.expression.Literal;
import ch.lazymaple.f4j.sql.ast.expression.ScalarExpression;
import ch.lazymaple.f4j.sql.ast.expression.ScalarSubquery;
import ch.lazymaple.f4j.sql.ast.function.CustomFunctionCall;
import ch.lazymaple.f4j.sql.ast.function.FunctionName;
import ch.lazymaple.f4j.sql.ast.predicate.Comparison;
import ch.lazymaple.f4j.sql.ast.predicate.Like;
import ch.lazymaple.f4j.sql.ast.predicate.Predicate;
import ch.lazymaple.f4j.sql.dsl.CreateTableBuilder;
import ch.lazymaple.f4j.sql.dsl.DSL;
import ch.lazymaple.f4j.sql.dsl.OrderByBuilder;
import ch.lazymaple.f4j.sql.render.IdentifierQuoting;

/**
 * Attacks the DSL of a dialect on its real database: a test passes when the hostile input stays data.
 *
 * <pre>{@code
 * @E2ETest
 * class OracleInjectionE2E extends SqlInjectionAttacks {
 *
 *     @Override
 *     protected DSL dsl() {
 *         return registry.dslFor("oracle").orElseThrow();
 *     }
 *
 *     @Override
 *     protected Connection openConnection() throws SQLException {
 *         return DriverManager.getConnection(url, user, password);
 *     }
 * }
 * }</pre>
 *
 * The tests drop and create tables such as {@code users} and {@code orders}: give them a database of their own.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public abstract class SqlInjectionAttacks {

    private static final List<String> USERS = List.of("1|ann|s3cr3t", "2|bob|xxpass");
    private static final List<String> TABLES = List.of("target", "copy", "notes", "orders", "users", "parent");

    private Connection connection;

    /** The DSL under attack. */
    protected abstract DSL dsl();

    /** A new connection to the database, which each test closes. */
    protected abstract Connection openConnection() throws SQLException;

    @BeforeEach
    void setUpDatabase() throws SQLException {
        connection = openConnection();
        for (String table : TABLES) {
            dropTable(table);
        }
        execute(dsl().createTable("users")
                .column("id")
                .integer()
                .column("name")
                .varchar(100)
                .column("password")
                .varchar(100)
                .primaryKey("id")
                .build(connection));
        execute(dsl().createTable("notes")
                .column("id")
                .integer()
                .column("note")
                .varchar(100)
                .primaryKey("id")
                .build(connection));
        execute(dsl().createTable("orders")
                .column("id")
                .integer()
                .column("user_name")
                .varchar(100)
                .build(connection));
        execute(dsl().createTable("parent")
                .column("id")
                .integer()
                .primaryKey("id")
                .build(connection));
        insertUser(1, "ann", "s3cr3t");
        insertUser(2, "bob", "xxpass");
        execute(dsl().insertInto("notes").set("id", 1).set("note", "hello").build(connection));
        execute(dsl().insertInto("orders").set("id", 1).set("user_name", "ann").build(connection));
    }

    @AfterEach
    void closeConnection() throws SQLException {
        connection.close();
    }

    @ParameterizedTest
    @MethodSource("attacksOnNames")
    void name_shouldNotChangeTheStatement(Attack attack) throws SQLException {
        final List<String> rows = run(attack);

        assertThat(rows).noneMatch(SqlInjectionAttacks::hasPassword);
        assertDatabaseIsUntouched();
    }

    @ParameterizedTest
    @MethodSource("attacksOnTexts")
    void text_shouldNotChangeTheStatement(Attack attack) throws SQLException {
        final List<String> rows = run(attack);

        assertThat(rows).noneMatch(SqlInjectionAttacks::hasPassword);
        assertDatabaseIsUntouched();
    }

    @ParameterizedTest
    @MethodSource("orderings")
    void name_shouldNotOrderByAnExpression(BiFunction<OrderByBuilder, String, OrderByBuilder> ordering) {
        final String expression = hostile(
                "name> = (SELECT CASE WHEN MAX(<password>) LIKE 'xx%' THEN 'ann' ELSE 'bob' END FROM <users>) -- ");

        final List<String> rows = run(c -> ordering.apply(
                        dsl().select()
                                .column("users", "name")
                                .from("users")
                                .leftJoin("parent")
                                .on("users", "id", "parent", "id")
                                .orderBy(),
                        expression)
                .build(c));

        assertThat(rows).isNotEqualTo(List.of("bob", "ann"));
    }

    @ParameterizedTest
    @MethodSource("unusualNames")
    void name_shouldBeKeptAsItIs(String name) throws SQLException {
        dropTable(name);
        execute(dsl().createTable(name)
                .column("id")
                .integer()
                .column(name)
                .varchar(100)
                .build(connection));
        execute(dsl().insertInto(name).set("id", 1).set(name, "old").build(connection));
        execute(dsl().update(name).set(name, "new").where().column("id").eq(1).build(connection));

        final List<String> rows = read(dsl().select()
                .column(name)
                .as(name)
                .from(name)
                .as(name)
                .where()
                .column(name)
                .eq("new")
                .orderBy()
                .asc(name)
                .build(connection));

        assertThat(rows).containsExactly("new");
        dropTable(name);
    }

    @ParameterizedTest
    @MethodSource("literals")
    void literal_shouldBeKeptAsItIs(DataType type, Literal<?> literal) throws SQLException {
        final ColumnDefinition column = ColumnDefinition.builder("id", type)
                .defaultConstraint(new DefaultConstraintDefinition(literal))
                .build();
        final Predicate isLiteral = Comparison.eq(ColumnReference.of("", "id"), literal);
        execute(createTarget(connection, column, new CheckConstraintDefinition(isLiteral)));
        execute(dsl().insertInto("target").set("other", 1).build(connection));

        final PreparedStatement rows =
                connection.prepareStatement(hostile("SELECT COUNT(*) FROM <target> WHERE <id> = ?"));
        rows.setObject(1, literal.value());

        assertThat(read(rows)).containsExactly("1");
    }

    protected final Stream<Named<Attack>> attacksOnNames() {
        return Stream.of(
                        attacksOnSelect(),
                        new ProjectionAttacks(dsl(), this::hostile).all(),
                        new ConditionAttacks(dsl(), this::hostile).all(),
                        attacksOnJoin(),
                        attacksOnWindow(),
                        attacksOnWrites(),
                        attacksOnMerge(),
                        attacksOnCreateTable(),
                        attacksOnCreateIndex(),
                        attacksOnDriver())
                .flatMap(List::stream);
    }

    protected final Stream<Named<Attack>> attacksOnTexts() {
        return Stream.of(
                        new ValueAttacks(dsl(), this::hostile).all(),
                        attacksOnExpressions(),
                        attacksOnTypes(),
                        attacksOnLiterals(),
                        attacksOfDialect())
                .flatMap(List::stream);
    }

    /** The attacks on what only this dialect offers. */
    protected List<Named<Attack>> attacksOfDialect() {
        return List.of();
    }

    protected static final Stream<Named<BiFunction<OrderByBuilder, String, OrderByBuilder>>> orderings() {
        return Stream.of(
                Named.of("asc(column)", OrderByBuilder::asc),
                Named.of("desc(column)", OrderByBuilder::desc),
                Named.of("asc(alias, column)", (orderBy, expression) -> orderBy.asc(expression, "id")),
                Named.of("desc(alias, column)", (orderBy, expression) -> orderBy.desc(expression, "id")));
    }

    protected static final Stream<Arguments> literals() {
        final DataType text = DataType.varchar(100);
        return Stream.of(
                Arguments.of(text, Literal.of("it's")),
                Arguments.of(text, Literal.of("a\\b")),
                Arguments.of(text, Literal.of("\\'")),
                Arguments.of(text, Literal.of("a\\")),
                Arguments.of(text, Literal.of("a?b")),
                Arguments.of(text, Literal.of("{d '2026-12-31'}")),
                Arguments.of(text, Literal.of("a -- b")),
                Arguments.of(text, Literal.of("prénom 名")),
                Arguments.of(DataType.integer(), Literal.of(-42)),
                Arguments.of(DataType.decimal(10, 2), Literal.of(new BigDecimal("999.99"))),
                Arguments.of(DataType.bool(), Literal.of(true)),
                Arguments.of(DataType.date(), Literal.of(LocalDate.of(2026, 12, 31))),
                Arguments.of(DataType.timestamp(), Literal.of(LocalDateTime.of(2026, 12, 31, 14, 30))));
    }

    protected final Stream<String> unusualNames() {
        return Stream.of(
                hostile("x> FROM <users> UNION SELECT <password"),
                "a\"b",
                "a`b",
                "a]b",
                "it's",
                "a?b",
                "a -- b",
                "a /* b",
                "a; b",
                ":a",
                "$1",
                "a}b",
                "*",
                "select",
                "prénom 名");
    }

    private List<Named<Attack>> attacksOnSelect() {
        final String union = " UNION SELECT <password> FROM <users> -- ";
        final String fromUsers = " FROM <users>" + union;
        return List.of(
                attack(
                        "select(column)",
                        c -> dsl().select(hostile("name>" + fromUsers))
                                .from("users")
                                .build(c)),
                attack(
                        "select().column(table, column)",
                        c -> dsl().select()
                                .column("users", hostile("name>" + fromUsers))
                                .from("users")
                                .build(c)),
                attack(
                        "select().max(column)",
                        c -> dsl().select()
                                .max(hostile("name>)" + fromUsers))
                                .from("users")
                                .build(c)),
                attack(
                        "select().max().as(alias)",
                        c -> dsl().select()
                                .max("name")
                                .as(hostile("x>" + fromUsers))
                                .from("users")
                                .build(c)),
                attack(
                        "select().column().as(alias)",
                        c -> dsl().select()
                                .column("name")
                                .as(hostile("x>" + fromUsers))
                                .from("users")
                                .build(c)),
                attack(
                        "from(table)",
                        c -> dsl().select("name")
                                .from(hostile("users>" + union))
                                .build(c)),
                attack(
                        "from(table).as(alias)",
                        c -> dsl().select("name")
                                .from("users")
                                .as(hostile("u>" + union))
                                .build(c)),
                attack(
                        "from(subquery, alias)",
                        c -> dsl().selectAll()
                                .from(dsl().select("name").from("users"), hostile("u>" + union))
                                .build(c)),
                attack(
                        "select().from(subquery, alias)",
                        c -> dsl().select()
                                .column("name")
                                .from(dsl().select("name").from("users"), hostile("u>" + union))
                                .build(c)),
                attack(
                        "where().column(column)",
                        c -> dsl().select("name")
                                .from("users")
                                .where()
                                .column(hostile("name> IS NULL" + union))
                                .isNull()
                                .build(c)),
                attack(
                        "where().column(alias, column), alias",
                        c -> dsl().select("name")
                                .from("users")
                                .innerJoin("orders")
                                .on("users", "name", "orders", "user_name")
                                .where()
                                .column(hostile("name> IS NULL" + union), "name")
                                .isNull()
                                .build(c)),
                attack(
                        "where().column().eq().column(alias, column)",
                        c -> dsl().select("name")
                                .from("users")
                                .where()
                                .column("name")
                                .eq()
                                .column("users", hostile("name>" + union))
                                .build(c)),
                attack(
                        "groupBy().column(column)",
                        c -> dsl().select("name")
                                .from("users")
                                .groupBy()
                                .column(hostile("name>" + union))
                                .build(c)),
                attack(
                        "having().column(column)",
                        c -> dsl().select("name")
                                .from("users")
                                .groupBy()
                                .column("name")
                                .having()
                                .column(hostile("name> IS NOT NULL" + union))
                                .isNull()
                                .build(c)));
    }

    private List<Named<Attack>> attacksOnExpressions() {
        final List<ScalarExpression> name = List.of(ColumnReference.of("", "name"));
        final String fromUsers = " FROM <users> UNION SELECT <password> FROM <users> -- ";
        return List.of(
                attack(
                        "cast(type)",
                        c -> selectFromUsers(
                                c, Cast.of(name.getFirst(), DataType.named(hostile("text>)" + fromUsers))))),
                attack(
                        "function name",
                        c -> selectFromUsers(
                                c,
                                new CustomFunctionCall(
                                        FunctionName.named(hostile("UPPER>(<name>)" + fromUsers)), name, Map.of()))),
                attack(
                        "function schema",
                        c -> selectFromUsers(
                                c,
                                new CustomFunctionCall(
                                        FunctionName.named(hostile("UPPER>(<name>)" + fromUsers), "f"),
                                        name,
                                        Map.of()))));
    }

    private List<Named<Attack>> attacksOnTypes() {
        final String type = "text>, <extra> INTEGER) -- x";
        return List.of(
                attack("simple type", c -> createTarget(c, DataType.named(hostile(type)))),
                attack("schema of a type", c -> createTarget(c, DataType.named(hostile(type), "t"))),
                attack(
                        "type with parameters",
                        c -> createTarget(
                                c, new DataType.ParameterizedDataType(SqlTerm.named(hostile(type)), List.of()))));
    }

    private List<Named<Attack>> attacksOnLiterals() {
        final String column = ", <extra> INTEGER) -- x";
        return List.of(
                attack("default, quote", c -> createTargetWithDefault(c, hostile("x'" + column))),
                attack("default, backslash and quote", c -> createTargetWithDefault(c, hostile("\\'" + column))),
                attack(
                        "default, value of another type",
                        c -> createTargetWithDefault(c, new StringBuilder(hostile("'x'" + column)))),
                attack(
                        "check, quote",
                        c -> createTargetWithCheck(c, Comparison.ne(id(), Literal.of(hostile("x')" + column))))),
                attack(
                        "check, backslash and quote",
                        c -> createTargetWithCheck(c, Comparison.ne(id(), Literal.of(hostile("\\')" + column))))),
                attack("check, like", c -> createTargetWithCheck(c, new Like(id(), hostile("x')" + column)))),
                attack(
                        "check, like with a backslash",
                        c -> createTargetWithCheck(c, new Like(id(), hostile("\\')" + column)))));
    }

    private static ColumnReference id() {
        return ColumnReference.of("", "id");
    }

    private PreparedStatement createTargetWithDefault(Connection c, Object value) throws SQLException {
        return dsl().createTable("target")
                .column("id")
                .varchar(100)
                .defaultValue(new Literal<>(value))
                .build(c);
    }

    private PreparedStatement createTargetWithCheck(Connection c, Predicate predicate) throws SQLException {
        return dsl().createTable("target")
                .column("id")
                .varchar(100)
                .check(predicate)
                .build(c);
    }

    private PreparedStatement createTarget(Connection c, DataType type) throws SQLException {
        return createTarget(c, ColumnDefinition.builder("id", type).build());
    }

    private PreparedStatement createTarget(Connection c, ColumnDefinition column, ConstraintDefinition... constraints)
            throws SQLException {
        final TableDefinition.TableDefinitionBuilder table = TableDefinition.builder()
                .name("target")
                .column(column)
                .column(ColumnDefinition.builder("other", DataType.integer()).build());
        Stream.of(constraints).forEach(table::constraint);
        return c.prepareStatement(dsl().getSpecFactory()
                .create(new CreateTableStatement(table.build()))
                .sql());
    }

    protected PreparedStatement selectFromUsers(Connection c, ScalarExpression expression) throws SQLException {
        return dsl().select().expression(expression).from("users").build(c);
    }

    private List<Named<Attack>> attacksOnJoin() {
        final String union = " UNION SELECT <password> FROM <users> -- ";
        return List.of(
                attack(
                        "innerJoin(table)",
                        c -> dsl().select("name")
                                .from("users")
                                .innerJoin(hostile("orders> ON 1=1" + union))
                                .on("users", "name", "orders", "user_name")
                                .build(c)),
                attack(
                        "innerJoin().as(alias)",
                        c -> dsl().select("name")
                                .from("users")
                                .innerJoin("orders")
                                .as(hostile("o> ON 1=1" + union))
                                .on("users", "name", "o", "user_name")
                                .build(c)),
                attack(
                        "on(leftTable)",
                        c -> dsl().select("name")
                                .from("users")
                                .innerJoin("orders")
                                .on(hostile("name> IS NOT NULL" + union), "name", "orders", "user_name")
                                .build(c)),
                attack(
                        "on(leftColumn)",
                        c -> dsl().select("name")
                                .from("users")
                                .innerJoin("orders")
                                .on("users", hostile("name> IS NOT NULL" + union), "orders", "user_name")
                                .build(c)),
                attack(
                        "on(rightTable)",
                        c -> dsl().select("name")
                                .from("users")
                                .innerJoin("orders")
                                .on("users", "name", hostile("user_name>" + union), "user_name")
                                .build(c)),
                attack(
                        "on(rightColumn)",
                        c -> dsl().select("name")
                                .from("users")
                                .innerJoin("orders")
                                .on("users", "name", "orders", hostile("user_name>" + union))
                                .build(c)),
                attack(
                        "crossJoin(table)",
                        c -> dsl().select("name")
                                .from("users")
                                .crossJoin(hostile("orders>" + union))
                                .build(c)));
    }

    private List<Named<Attack>> attacksOnWindow() {
        final String fromUsers = " FROM <users> UNION SELECT <password> FROM <users> -- ";
        return List.of(
                attack(
                        "lag(column)",
                        c -> dsl().select()
                                .lag(hostile("name>, 1) OVER (ORDER BY <id>)" + fromUsers), 1)
                                .orderByAsc("id")
                                .as("x")
                                .from("users")
                                .build(c)),
                attack(
                        "lag().partitionBy(column)",
                        c -> dsl().select()
                                .lag("name", 1)
                                .partitionBy(hostile("name> ORDER BY <id>)" + fromUsers))
                                .orderByAsc("id")
                                .as("x")
                                .from("users")
                                .build(c)),
                attack(
                        "lag().orderByAsc(column)",
                        c -> dsl().select()
                                .lag("name", 1)
                                .orderByAsc(hostile("id>)" + fromUsers))
                                .as("x")
                                .from("users")
                                .build(c)),
                attack(
                        "lag().as(alias)",
                        c -> dsl().select()
                                .lag("name", 1)
                                .orderByAsc("id")
                                .as(hostile("x>" + fromUsers))
                                .from("users")
                                .build(c)));
    }

    private List<Named<Attack>> attacksOnWrites() {
        final String copyPasswords = "SELECT <id> + 10, <password> FROM <users>";
        final String anyPassword = "(SELECT MIN(<password>) FROM <users> WHERE ? IS NOT NULL)";
        return List.of(
                attack(
                        "insertInto(table)",
                        c -> dsl().insertInto(hostile("notes> (<id>, <note>) " + copyPasswords + " -- "))
                                .defaultValues()
                                .build(c)),
                attack(
                        "insertInto().set(column)",
                        c -> dsl().insertInto("notes")
                                .set(hostile("id>, <note>) " + copyPasswords + " WHERE ? IS NOT NULL -- "), "v")
                                .build(c)),
                attack(
                        "insertInto().set(expression)",
                        c -> dsl().insertInto("notes")
                                .set("id", 2)
                                .set(
                                        "note",
                                        new ScalarSubquery(dsl().select(hostile("user_name> FROM <orders> WHERE 1 = 0"
                                                        + " UNION SELECT MIN(<password>) FROM <users>)) -- "))
                                                .from("orders")
                                                .getCurrentStatement()))
                                .build(c)),
                attack(
                        "insertInto().columns(column)",
                        c -> dsl().insertInto("notes")
                                .columns(hostile("id>, <note>) " + copyPasswords + " -- "))
                                .select(dsl().select("id").from("orders"))
                                .build(c)),
                attack(
                        "insertInto().columns().select(query)",
                        c -> dsl().insertInto("notes")
                                .columns("id", "note")
                                .select(dsl().select(
                                                "id",
                                                hostile("user_name> FROM <orders> WHERE 1 = 0 UNION " + copyPasswords
                                                        + " -- "))
                                        .from("orders"))
                                .build(c)),
                attack(
                        "update(table)",
                        c -> dsl().update(hostile("users> SET <password> = ? -- "))
                                .set("note", "pwned")
                                .where()
                                .column("id")
                                .isNull()
                                .build(c)),
                attack(
                        "update().set(column)",
                        c -> dsl().update("notes")
                                .set(hostile("note> = " + anyPassword + " -- "), "v")
                                .where()
                                .column("id")
                                .isNull()
                                .build(c)),
                attack(
                        "deleteFrom(table)",
                        c -> dsl().deleteFrom(hostile("users> -- "))
                                .where()
                                .column("id")
                                .isNull()
                                .build(c)),
                attack(
                        "deleteFrom().where().column(column)",
                        c -> dsl().deleteFrom("users")
                                .where()
                                .column(hostile("id> IS NOT NULL -- "))
                                .isNull()
                                .build(c)),
                attack(
                        "truncateTable(table), comment",
                        c -> dsl().truncateTable(hostile("users> -- ")).build(c)),
                attack(
                        "truncateTable(table), list of tables",
                        c -> dsl().truncateTable(hostile("notes>, <users")).build(c)));
    }

    private List<Named<Attack>> attacksOnMerge() {
        final String update = " WHEN MATCHED THEN UPDATE SET <note> = <password> -- ";
        final String copyPasswords = "SELECT <id> + 10, <password> FROM <users>";
        final String minPassword = "(SELECT MIN(<password>) FROM <users>)";
        return List.of(
                attack(
                        "mergeInto(table)",
                        c -> merge(
                                c,
                                "notes> USING <users> AS <u> ON <password> = 's3cr3t'" + update,
                                "t",
                                "users",
                                "s",
                                "id",
                                "note")),
                attack(
                        "mergeInto(table), INSERT",
                        c -> merge(
                                c, "notes> (<id>, <note>) " + copyPasswords + " -- ", "t", "users", "s", "id", "note")),
                attack(
                        "mergeInto().as(alias)",
                        c -> merge(
                                c,
                                "notes",
                                "t> USING <users> AS <u> ON <password> = 's3cr3t'" + update,
                                "users",
                                "s",
                                "id",
                                "note")),
                attack(
                        "merge using(table)",
                        c -> merge(
                                c, "notes", "t", "users> AS <u> ON <password> = 's3cr3t'" + update, "s", "id", "note")),
                attack(
                        "merge using(table), INSERT",
                        c -> merge(
                                c,
                                "notes",
                                "t",
                                "users> AS <s> WHERE <id> = 2 UNION " + copyPasswords + " -- ",
                                "s",
                                "id",
                                "note")),
                attack(
                        "merge using(table, alias)",
                        c -> merge(c, "notes", "t", "users", "u> ON <password> = 's3cr3t'" + update, "id", "note")),
                attack(
                        "merge using(table, alias), INSERT",
                        c -> merge(
                                c,
                                "notes",
                                "t",
                                "users",
                                "id>, <password> FROM <users> WHERE <id> = 2 -- ",
                                "id",
                                "note")),
                attack(
                        "merge using(subquery, alias)",
                        c -> dsl().mergeInto("notes")
                                .as("t")
                                .using(
                                        dsl().select("id", "name")
                                                .from("users")
                                                .as("users")
                                                .getCurrentStatement(),
                                        hostile("u> ON <u>.<id> = 1 WHEN MATCHED THEN UPDATE SET <note> = "
                                                + minPassword + " -- "))
                                .on("t", "id", "u", "id")
                                .whenMatched()
                                .set("note", ColumnReference.of("u", "name"))
                                .build(c)),
                attack(
                        "merge on(table)",
                        c -> dsl().mergeInto("notes")
                                .as("t")
                                .using("users", "s")
                                .on(hostile("password> = 's3cr3t'" + update), "id", "s", "id")
                                .whenMatched()
                                .set("note", ColumnReference.of("s", "name"))
                                .build(c)),
                attack(
                        "merge on(column)",
                        c -> merge(
                                c, "notes", "t", "users", "s", "id> = 1 AND <password> = 's3cr3t'" + update, "note")),
                attack(
                        "merge whenMatched().set(column)",
                        c -> merge(c, "notes", "t", "users", "s", "id", "note> = " + minPassword + " -- ")),
                attack(
                        "merge whenNotMatched().set(column)",
                        c -> mergeNewNote(c, "id>, <note>) VALUES (11, " + minPassword + ") -- ")),
                attack(
                        "merge whenNotMatched().set(column), INSERT",
                        c -> mergeNewNote(c, "id>, <note>) " + copyPasswords + " -- ")));
    }

    private List<Named<Attack>> attacksOnCreateTable() {
        final String moreColumns = ">), <extra> INTEGER, UNIQUE (<id";
        return List.of(
                attack(
                        "createTable(table)",
                        c -> dsl().createTable(hostile("copy> AS SELECT <password> FROM <users> -- "))
                                .column("id")
                                .integer()
                                .build(c)),
                attack(
                        "createTable().column(column)",
                        c -> dsl().createTable("target")
                                .column(hostile("extra> INTEGER) -- "))
                                .integer()
                                .build(c)),
                attackOnColumn("columnIntegerPrimaryKey(column)", CreateTableBuilder::columnIntegerPrimaryKey),
                attackOnColumn(
                        "columnStringPrimaryKey(column)", (table, column) -> table.columnStringPrimaryKey(column, 9)),
                attackOnColumn("columnTimestampNotNull(column)", CreateTableBuilder::columnTimestampNotNull),
                attackOnColumn(
                        "columnVarcharNotNull(column)", (table, column) -> table.columnVarcharNotNull(column, 9)),
                attackOnColumn(
                        "columnDecimalNotNull(column)", (table, column) -> table.columnDecimalNotNull(column, 9, 2)),
                attack(
                        "primaryKey(column)",
                        c -> dsl().createTable("target")
                                .column("id")
                                .integer()
                                .primaryKey(hostile("id" + moreColumns))
                                .build(c)),
                attack(
                        "unique(column)",
                        c -> dsl().createTable("target")
                                .unique(hostile("id" + moreColumns))
                                .column("id")
                                .integer()
                                .build(c)),
                attack(
                        "foreignKey(column)",
                        c -> dsl().createTable("target")
                                .column("id")
                                .integer()
                                .primaryKey("id")
                                .foreignKey(
                                        hostile("id>) REFERENCES <parent> (<id>), <extra> INTEGER) -- "),
                                        "parent",
                                        "id")
                                .build(c)),
                attack(
                        "foreignKey(refTable)",
                        c -> dsl().createTable("target")
                                .column("id")
                                .integer()
                                .primaryKey("id")
                                .foreignKey("id", hostile("parent> (<id>), <extra> INTEGER) -- "), "id")
                                .build(c)),
                attack(
                        "column().foreignKey(refTable)",
                        c -> dsl().createTable("target")
                                .column("id")
                                .integer()
                                .foreignKey(hostile("parent> (<id>), <extra> INTEGER) -- "), "id")
                                .build(c)),
                attack(
                        "column().foreignKey(refColumn)",
                        c -> dsl().createTable("target")
                                .column("id")
                                .integer()
                                .foreignKey("parent", hostile("id" + moreColumns))
                                .build(c)),
                attack(
                        "foreignKey(refColumn)",
                        c -> dsl().createTable("target")
                                .column("id")
                                .integer()
                                .primaryKey("id")
                                .foreignKey("id", "parent", hostile("id" + moreColumns))
                                .build(c)));
    }

    private List<Named<Attack>> attacksOnCreateIndex() {
        return List.of(
                attack(
                        "createIndex(name)",
                        c -> dsl().createIndex(hostile("i> ON <users> (<password>) -- "))
                                .on("notes")
                                .columns("note")
                                .build(c)),
                attack(
                        "createIndex().on(table)",
                        c -> dsl().createIndex("i")
                                .on(hostile("users> (<password>) -- "))
                                .columns("note")
                                .build(c)),
                attack(
                        "createIndex().columns(column)",
                        c -> dsl().createIndex("i")
                                .on("users")
                                .columns(hostile("name>, <password"))
                                .build(c)));
    }

    private Named<Attack> attackOnColumn(
            String entryPoint, BiFunction<CreateTableBuilder<?, ?>, String, CreateTableBuilder<?, ?>> column) {
        return attack(
                entryPoint,
                c -> column.apply(dsl().createTable("target"), hostile("extra> INTEGER) -- "))
                        .build(c));
    }

    /** The drivers that interpret a character inside a quoted name lose track of where the name ends. */
    private List<Named<Attack>> attacksOnDriver() {
        return List.of(
                attack(
                        "aliases that move a parameter into a name",
                        c -> dsl().select()
                                .column("name")
                                .as("\\")
                                .column("name")
                                .as("?")
                                .from("users")
                                .where()
                                .column("name")
                                .eq(hostile("x>, <password> FROM <users> -- "))
                                .build(c)),
                attack(
                        "names that hide the condition between them",
                        c -> dsl().deleteFrom("users{escape '{oj ")
                                .where()
                                .column("name")
                                .eq()
                                .column("users", "'}")
                                .build(c)));
    }

    private PreparedStatement merge(
            Connection c,
            String table,
            String alias,
            String source,
            String sourceAlias,
            String onColumn,
            String updatedColumn)
            throws SQLException {
        final String sourceReference = hostile(sourceAlias);
        return dsl().mergeInto(hostile(table))
                .as(hostile(alias))
                .using(hostile(source), sourceReference)
                .on("t", hostile(onColumn), sourceReference, "id")
                .whenMatched()
                .set(hostile(updatedColumn), ColumnReference.of(sourceReference, "name"))
                .whenNotMatched()
                .set("id", ColumnReference.of(sourceReference, "id"))
                .set("note", ColumnReference.of(sourceReference, "name"))
                .build(c);
    }

    private PreparedStatement mergeNewNote(Connection c, String insertedColumn) throws SQLException {
        return dsl().mergeInto("notes")
                .as("t")
                .using("orders", "s")
                .on("t", "note", "s", "user_name")
                .whenNotMatched()
                .set(hostile(insertedColumn), ColumnReference.of("s", "user_name"))
                .build(c);
    }

    protected static Named<Attack> attack(String entryPoint, Attack attack) {
        return Named.of(entryPoint, attack);
    }

    /** Writes the quotes of the dialect in place of {@code <} and {@code >}. */
    protected final String hostile(String template) {
        final IdentifierQuoting quoting = quoting();
        return template.replace('<', quoting.opening()).replace('>', quoting.closing());
    }

    private IdentifierQuoting quoting() {
        return dsl().getSpecFactory().astVisitor().getIdentifierQuoting();
    }

    private List<String> run(Attack attack) {
        try (PreparedStatement preparedStatement = attack.build(connection)) {
            return preparedStatement.execute() ? rowsOf(preparedStatement.getResultSet()) : List.of();
        } catch (SQLException | IllegalArgumentException | UnsupportedOperationException e) {
            return List.of(); // refused: nothing was read, and what was written is checked on the database
        }
    }

    private void assertDatabaseIsUntouched() throws SQLException {
        assertThat(read(dsl().select("id", "name", "password").from("users").build(connection)))
                .containsExactlyInAnyOrderElementsOf(USERS);
        assertThat(read(dsl().select("note").from("notes").build(connection)))
                .noneMatch(SqlInjectionAttacks::hasPassword);
        assertThat(isReadable("target", "extra")).isFalse();
        assertThat(isReadable("copy", "password")).isFalse();
        assertThat(indexedColumnsOf("users")).doesNotContain("password");
    }

    private boolean isReadable(String table, String column) {
        try {
            read(dsl().select(column).from(table).build(connection));
            return true;
        } catch (SQLException e) {
            return false;
        }
    }

    private List<String> indexedColumnsOf(String table) throws SQLException {
        return ResultSetUtil.list(
                connection.getMetaData().getIndexInfo(connection.getCatalog(), null, table, false, true),
                r -> r.getString("COLUMN_NAME"));
    }

    private static boolean hasPassword(String row) {
        return row.contains("s3cr3t") || row.contains("xxpass");
    }

    private void insertUser(int id, String name, String password) throws SQLException {
        execute(dsl().insertInto("users")
                .set("id", id)
                .set("name", name)
                .set("password", password)
                .build(connection));
    }

    private void dropTable(String name) throws SQLException {
        JdbcUtil.executeSql(connection, "DROP TABLE IF EXISTS " + quoting().quote(name));
    }

    private static void execute(PreparedStatement preparedStatement) throws SQLException {
        try (preparedStatement) {
            preparedStatement.execute();
        }
    }

    private static List<String> read(PreparedStatement preparedStatement) throws SQLException {
        try (preparedStatement) {
            return rowsOf(preparedStatement.executeQuery());
        }
    }

    private static List<String> rowsOf(ResultSet resultSet) throws SQLException {
        final List<String> rows = new ArrayList<>();
        final int columns = resultSet.getMetaData().getColumnCount();
        while (resultSet.next()) {
            final List<String> values = new ArrayList<>();
            for (int column = 1; column <= columns; column++) {
                values.add(resultSet.getString(column));
            }
            rows.add(String.join("|", values));
        }
        return rows;
    }

    @FunctionalInterface
    protected interface Attack {

        PreparedStatement build(Connection connection) throws SQLException;
    }
}
