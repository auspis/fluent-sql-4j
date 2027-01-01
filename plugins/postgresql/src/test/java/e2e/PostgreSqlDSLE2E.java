package e2e;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.params.AfterParameterizedClassInvocation;
import org.junit.jupiter.params.BeforeParameterizedClassInvocation;
import org.junit.jupiter.params.Parameter;
import org.junit.jupiter.params.ParameterizedClass;
import org.junit.jupiter.params.provider.ValueSource;
import org.testcontainers.postgresql.PostgreSQLContainer;

import ch.lazymaple.f4j.sql.Result;
import ch.lazymaple.f4j.sql.ast.ddl.DataType;
import ch.lazymaple.f4j.sql.ast.expression.ArithmeticExpression;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.expression.Literal;
import ch.lazymaple.f4j.sql.ast.expression.ScalarSubquery;
import ch.lazymaple.f4j.sql.ast.function.DateArithmetic;
import ch.lazymaple.f4j.sql.ast.function.Interval;
import ch.lazymaple.f4j.sql.ast.function.Interval.IntervalUnit;
import ch.lazymaple.f4j.sql.ast.function.Trim;
import ch.lazymaple.f4j.sql.ast.function.UnaryString;
import ch.lazymaple.f4j.sql.dsl.DSL;
import ch.lazymaple.f4j.sql.dsl.DSLRegistry;
import ch.lazymaple.f4j.sql.dsl.SelectBuilder;
import ch.lazymaple.f4j.sql.postgresql.PostgreSqlDSL;
import ch.lazymaple.f4j.sql.postgresql.PostgreSqlDialectPlugin;
import ch.lazymaple.f4j.sql.testsupport.ResultSetUtil;
import ch.lazymaple.f4j.sql.testsupport.ResultSetUtil.RowMapper;
import ch.lazymaple.f4j.sql.testsupport.TestDatabaseUtil;
import ch.lazymaple.f4j.sql.testsupport.annotation.E2ETest;

/**
 * End-to-end tests for PostgreSqlDSL with DSLRegistry and real PostgreSQL database.
 * <p>
 * These tests verify that the plugin integrates correctly with the registry,
 * is discoverable via ServiceLoader, and produces functional SQL renderers
 * that work with real PostgreSQL database operations using Testcontainers.
 * <p>
 * They run on each version that the README of the plugin declares as supported.
 */
@E2ETest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ParameterizedClass
@ValueSource(strings = {"postgres:17-alpine", "postgres:18-alpine", "postgres:19-alpine"})
class PostgreSqlDSLE2E {

    @Parameter
    private String image;

    private PostgreSQLContainer postgres;
    private String databaseVersion;

    private static DSLRegistry registry;
    private static Connection connection;
    private static RowMapper<String> nameMapper;

    private PostgreSqlDSL dsl;

    @BeforeParameterizedClassInvocation
    void startDatabase() throws Exception {
        postgres = new PostgreSQLContainer(image);
        postgres.start();
        registry = DSLRegistry.createWithServiceLoader();

        connection = DriverManager.getConnection(postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword());
        databaseVersion = connection.getMetaData().getDatabaseProductVersion();

        TestDatabaseUtil.PostgreSQL.dropUsersTable(connection);
        TestDatabaseUtil.PostgreSQL.createUsersTable(connection);
        TestDatabaseUtil.PostgreSQL.dropOrdersTable(connection);
        TestDatabaseUtil.PostgreSQL.createOrdersTable(connection);
        TestDatabaseUtil.PostgreSQL.createUsersUpdatesTable(connection);
        TestDatabaseUtil.PostgreSQL.insertSampleUsersUpdates(connection);

        nameMapper = r -> r.getString("name");
    }

    @AfterParameterizedClassInvocation
    void stopDatabase() throws Exception {
        connection.close();
        postgres.stop();
    }

    @BeforeEach
    void setUp() throws SQLException {
        dsl = (PostgreSqlDSL) registry.dslFor(PostgreSqlDialectPlugin.DIALECT_NAME, databaseVersion)
                .orElseThrow();
        TestDatabaseUtil.PostgreSQL.truncateUsers(connection);
        TestDatabaseUtil.PostgreSQL.insertSampleUsers(connection);
        TestDatabaseUtil.PostgreSQL.truncateOrders(connection);
        TestDatabaseUtil.PostgreSQL.insertSampleOrders(connection);
    }

    @Test
    void pluginDiscoveryOk() {
        Result<DSL> dslResult = registry.dslFor(PostgreSqlDialectPlugin.DIALECT_NAME, databaseVersion);
        assertThat(dslResult).isInstanceOf(Result.Success.class);
        assertThat(dslResult.orElseThrow()).isNotNull().isInstanceOf(PostgreSqlDSL.class);
    }

    @Test
    void select() throws SQLException {
        PreparedStatement ps = dsl.select()
                .column("users", "name")
                .column("users", "email")
                .from("users")
                .where()
                .column("email")
                .eq("john@example.com")
                .build(connection);

        assertThat(ResultSetUtil.list(ps, nameMapper)).hasSize(1).containsAll(List.of("John Doe"));
    }

    @Test
    void pagination() throws SQLException {
        PreparedStatement ps = dsl.select()
                .column("users", "name")
                .column("users", "email")
                .from("users")
                .orderBy()
                .asc("name")
                .fetch(3)
                .offset(1)
                .build(connection);

        assertThat(ResultSetUtil.list(ps, nameMapper)).hasSize(3).containsAll(List.of("Bob", "Charlie", "Diana"));
    }

    @Test
    void windowFunctionRowNumberOrdersByAgeDescending() throws SQLException {
        RowMapper<List<String>> mapper = r -> List.of(r.getString("name"), String.valueOf(r.getInt("age_rank")));

        PreparedStatement ps = dsl.select()
                .column("users", "name")
                .column("users", "age")
                .rowNumber()
                .orderByDesc("users", "age")
                .orderByAsc("users", "id")
                .as("age_rank")
                .from("users")
                .orderBy()
                .desc("age")
                .asc("id")
                .build(connection);

        List<List<String>> results = new ArrayList<>(ResultSetUtil.list(ps, mapper));

        results.sort(Comparator.comparingInt(r -> Integer.parseInt(r.get(1))));

        // Verify complete ranking by age descending
        assertThat(results)
                .containsExactly(
                        List.of("Eve", "1"),
                        List.of("Alice", "2"),
                        List.of("Frank", "3"),
                        List.of("John Doe", "4"),
                        List.of("Charlie", "5"),
                        List.of("Henry", "6"),
                        List.of("Grace", "7"),
                        List.of("Jane Smith", "8"),
                        List.of("Diana", "9"),
                        List.of("Bob", "10"));
    }

    @Test
    void windowFunctionRowNumberPartitionsByActive() throws SQLException {
        RowMapper<List<String>> mapper = r -> List.of(
                r.getString("name"), Boolean.toString(r.getBoolean("active")), String.valueOf(r.getInt("active_rank")));

        PreparedStatement ps = dsl.select()
                .column("users", "name")
                .column("users", "active")
                .rowNumber()
                .partitionBy("users", "active")
                .orderByDesc("users", "age")
                .orderByAsc("users", "id")
                .as("active_rank")
                .from("users")
                .orderBy()
                .desc("active")
                .desc("age")
                .asc("id")
                .build(connection);

        List<List<String>> results = new ArrayList<>(ResultSetUtil.list(ps, mapper));

        results.sort(Comparator.<List<String>, Boolean>comparing(r -> Boolean.parseBoolean(r.get(1)))
                .reversed()
                .thenComparingInt(r -> Integer.parseInt(r.get(2))));

        // Verify ranking within each partition (active/inactive)
        assertThat(results)
                .containsExactly(
                        List.of("Eve", "true", "1"),
                        List.of("Alice", "true", "2"),
                        List.of("Frank", "true", "3"),
                        List.of("John Doe", "true", "4"),
                        List.of("Charlie", "true", "5"),
                        List.of("Henry", "true", "6"),
                        List.of("Jane Smith", "true", "7"),
                        List.of("Grace", "false", "1"),
                        List.of("Diana", "false", "2"),
                        List.of("Bob", "false", "3"));
    }

    @Test
    void innerJoinUsersWithOrders() throws SQLException {
        PreparedStatement ps = dsl.select()
                .column("users", "name")
                .sum("orders", "total")
                .as("order_total")
                .from("users")
                .innerJoin("orders")
                .on("users", "id", "orders", "userId")
                .groupBy()
                .column("users", "name")
                .orderBy()
                .asc("name")
                .build(connection);

        RowMapper<List<String>> mapper =
                r -> List.of(r.getString("name"), r.getBigDecimal("order_total").toPlainString());

        assertThat(ResultSetUtil.list(ps, mapper))
                .containsExactly(List.of("Alice", "39.99"), List.of("Charlie", "49.99"), List.of("John Doe", "40.98"));
    }

    @Test
    void createIndex() throws SQLException {
        try (PreparedStatement ps = dsl.createIndex("idx_contact")
                .on("users")
                .columns("name", "email")
                .build(connection)) {
            ps.execute();
        }

        final ResultSet indexes = connection.getMetaData().getIndexInfo(null, null, "users", false, true);
        assertThat(ResultSetUtil.list(indexes, r -> r.getString("INDEX_NAME") + " " + r.getString("COLUMN_NAME")))
                .containsSubsequence("idx_contact name", "idx_contact email");
    }

    @Test
    void insert_expressionShouldBeComputedByTheDatabase() throws SQLException {
        try (PreparedStatement ps = dsl.insertInto("users")
                .set("id", 11)
                .set("name", UnaryString.upper(Literal.of("ann")))
                .set("age", ArithmeticExpression.multiplication(Literal.of(3), Literal.of(10)))
                .build(connection)) {
            ps.executeUpdate();
        }

        final PreparedStatement user = dsl.select("name", "age")
                .from("users")
                .where()
                .column("id")
                .eq(11)
                .build(connection);
        assertThat(ResultSetUtil.list(user, r -> r.getString("name") + " " + r.getInt("age")))
                .containsExactly("ANN 30");
    }

    @Test
    void insert_shouldReadTheRowsOfAQuery() throws SQLException {
        final SelectBuilder newUsers = dsl.select("id", "name", "age")
                .from("users_updates")
                .where()
                .column("id")
                .gt(10);

        try (PreparedStatement ps = dsl.insertInto("users")
                .columns("id", "name", "age")
                .select(newUsers)
                .build(connection)) {
            ps.executeUpdate();
        }

        final PreparedStatement user = dsl.select("name", "age")
                .from("users")
                .where()
                .column("id")
                .eq(11)
                .build(connection);
        assertThat(ResultSetUtil.list(user, r -> r.getString("name") + " " + r.getInt("age")))
                .containsExactly("New User 28");
    }

    @Test
    void update_subqueryShouldReadTheUpdatedRow() throws SQLException {
        final SelectBuilder ordersOfTheUser = dsl.select()
                .countStar()
                .from("orders")
                .where()
                .column("orders", "userId")
                .eq()
                .column("users", "id");

        try (PreparedStatement ps = dsl.update("users")
                .set("age", new ScalarSubquery(ordersOfTheUser.getCurrentStatement()))
                .build(connection)) {
            ps.executeUpdate();
        }

        final PreparedStatement users = dsl.select("age")
                .from("users")
                .where()
                .column("id")
                .in(1, 2, 4)
                .orderBy()
                .asc("id")
                .build(connection);
        assertThat(ResultSetUtil.list(users, r -> r.getInt("age"))).containsExactly(2, 0, 1);
    }

    @Test
    void mergeStoresDates() throws SQLException {
        final LocalDate birthdate = LocalDate.of(1999, 1, 23);
        final LocalDateTime updatedAt = LocalDateTime.of(2027, 1, 1, 9, 30, 15);
        final LocalDateTime createdAt = LocalDateTime.of(2027, 1, 2, 18, 45, 30);

        try (PreparedStatement ps = dsl.mergeInto("users")
                .as("tgt")
                .using("users_updates", "src")
                .on("tgt", "id", "src", "id")
                .whenMatched()
                .set("birthdate", birthdate)
                .set("createdAt", updatedAt)
                .whenNotMatched()
                .set("id", ColumnReference.of("src", "id"))
                .set("birthdate", birthdate)
                .set("createdAt", createdAt)
                .build(connection)) {
            ps.executeUpdate();
        }

        final PreparedStatement users = dsl.select("birthdate", "createdAt")
                .from("users")
                .where()
                .column("id")
                .in(1, 11)
                .orderBy()
                .asc("id")
                .build(connection);
        assertThat(ResultSetUtil.list(
                        users,
                        r -> List.of(
                                r.getObject("birthdate", LocalDate.class),
                                r.getObject("createdAt", LocalDateTime.class))))
                .containsExactly(List.of(birthdate, updatedAt), List.of(birthdate, createdAt));
    }

    @Test
    void stringAggFunctionWithBuilder() throws SQLException {
        PreparedStatement ps = dsl.select()
                .column("age")
                .expression(
                        dsl.stringAgg("name").orderBy("name").separator(", ").build())
                .as("names")
                .from("users")
                .groupBy()
                .column("age")
                .orderBy()
                .asc("age")
                .build(connection);

        RowMapper<List<String>> mapper = r -> List.of(r.getString("names"), r.getString("age"));

        assertThat(ResultSetUtil.list(ps, mapper))
                .containsExactly(
                        List.of("Bob", "15"),
                        List.of("Diana, Jane Smith", "25"),
                        List.of("Grace", "28"),
                        List.of("Charlie, Henry, John Doe", "30"),
                        List.of("Alice, Frank", "35"),
                        List.of("Eve", "40"));
    }

    @Test
    void arrayAggFunctionWithBuilder() throws SQLException {
        PreparedStatement ps = dsl.select()
                .column("age")
                .expression(dsl.arrayAgg("name").orderBy("name").build())
                .as("names_array")
                .from("users")
                .where()
                .column("age")
                .eq(30)
                .groupBy()
                .column("age")
                .build(connection);

        RowMapper<List<String>> mapper = r -> {
            String[] names = (String[]) r.getArray("names_array").getArray();
            return List.of(names);
        };

        assertThat(ResultSetUtil.list(ps, mapper)).containsExactly(List.of("Charlie", "Henry", "John Doe"));
    }

    @Test
    void coalesceAndNullIfFunctionsWithBuilder() throws SQLException {
        PreparedStatement ps = dsl.select()
                .column("name")
                .expression(dsl.coalesce(
                        dsl.nullIf(ColumnReference.of("users", "email"), Literal.of("john@example.com")),
                        Literal.of("no-email@example.com")))
                .as("contact_email")
                .from("users")
                .where()
                .column("id")
                .eq(1)
                .or()
                .column("id")
                .eq(2)
                .orderBy()
                .asc("id")
                .build(connection);

        RowMapper<List<String>> mapper = r -> List.of(r.getString("name"), r.getString("contact_email"));

        assertThat(ResultSetUtil.list(ps, mapper))
                .containsExactly(
                        List.of("John Doe", "no-email@example.com"), List.of("Jane Smith", "jane@example.com"));
    }

    @Test
    void datePlusInterval() throws SQLException {
        final DateArithmetic sum = DateArithmetic.addition(
                ColumnReference.of("users", "createdAt"), new Interval(Literal.of(30), IntervalUnit.DAY));

        final PreparedStatement ps = dsl.select()
                .expression(sum)
                .as("result")
                .from("users")
                .where()
                .column("id")
                .eq(1)
                .build(connection);

        assertThat(ResultSetUtil.list(ps, r -> r.getObject("result", LocalDateTime.class)))
                .containsExactly(LocalDateTime.of(2023, 1, 31, 0, 0));
    }

    @Test
    void dateMinusInterval() throws SQLException {
        final DateArithmetic difference = DateArithmetic.subtraction(
                ColumnReference.of("users", "createdAt"), new Interval(Literal.of(1), IntervalUnit.MONTH));

        final PreparedStatement ps = dsl.select()
                .expression(difference)
                .as("result")
                .from("users")
                .where()
                .column("id")
                .eq(1)
                .build(connection);

        assertThat(ResultSetUtil.list(ps, r -> r.getObject("result", LocalDateTime.class)))
                .containsExactly(LocalDateTime.of(2022, 12, 1, 0, 0));
    }

    @Test
    void trimmedText() throws SQLException {
        final Literal<String> text = Literal.of("  Ann  ");

        final PreparedStatement ps = dsl.select()
                .expression(Trim.trimBoth(text))
                .as("both")
                .expression(Trim.trimLeading(text))
                .as("leading")
                .expression(Trim.trimTrailing(text))
                .as("trailing")
                .from("users")
                .fetch(1)
                .build(connection);

        assertThat(ResultSetUtil.list(
                        ps, r -> List.of(r.getString("both"), r.getString("leading"), r.getString("trailing"))))
                .containsExactly(List.of("Ann", "Ann  ", "  Ann"));
    }

    @Test
    void toCharAndDateTruncFunctionsWithBuilder() throws SQLException {
        PreparedStatement ps = dsl.select()
                .column("name")
                .expression(dsl.toChar(ColumnReference.of("users", "birthdate"), "YYYY-MM-DD"))
                .as("formatted_date")
                .expression(dsl.dateTrunc("month", ColumnReference.of("users", "birthdate")))
                .as("month_start")
                .from("users")
                .where()
                .column("id")
                .eq(1)
                .build(connection);

        try (var rs = ps.executeQuery()) {
            assertThat(rs.next()).isTrue();
            assertThat(rs.getString("name")).isEqualTo("John Doe");
            assertThat(rs.getString("formatted_date")).matches("\\d{4}-\\d{2}-\\d{2}");
            assertThat(rs.getDate("month_start")).isNotNull();
        }
    }

    @Test
    void jsonbAggFunctionWithBuilder() throws SQLException {
        PreparedStatement ps = dsl.select()
                .column("age")
                .expression(dsl.jsonbAgg("name").orderBy("name").build())
                .as("names_json")
                .from("users")
                .where()
                .column("age")
                .eq(30)
                .groupBy()
                .column("age")
                .build(connection);

        RowMapper<String> mapper = r -> r.getString("names_json");

        List<String> results = ResultSetUtil.list(ps, mapper);

        assertThat(results).hasSize(1);
        assertThat(results.get(0)).contains("Charlie", "Henry", "John Doe");
    }

    @Test
    void aggregateFunctionsShouldWork() throws SQLException {
        PreparedStatement ps =
                dsl.select().sum("age").as("total_age").from("users").build(connection);

        RowMapper<Integer> sumMapper = r -> r.getInt("total_age");
        List<Integer> totals = ResultSetUtil.list(ps, sumMapper);

        assertThat(totals).hasSize(1);
        assertThat(totals.get(0)).isEqualTo(293); // Sum of all sample user ages
    }

    @Test
    void countDistinctShouldWork() throws SQLException {
        PreparedStatement ps = dsl.select()
                .countDistinct("age")
                .as("distinct_ages")
                .from("users")
                .build(connection);

        RowMapper<Integer> countMapper = r -> r.getInt("distinct_ages");
        List<Integer> counts = ResultSetUtil.list(ps, countMapper);

        assertThat(counts).hasSize(1);
        assertThat(counts.get(0)).isEqualTo(6); // Distinct ages: 15, 25, 28, 30, 35, 40
    }

    @Test
    void jsonExists_failOnError() throws SQLException {
        final PreparedStatement ps = dsl.select()
                .jsonExists("address", "strict $.missing")
                .failOnError()
                .as("has_missing")
                .from("users")
                .where()
                .column("name")
                .eq("Frank")
                .build(connection);

        assertThatThrownBy(ps::executeQuery)
                .isInstanceOf(SQLException.class)
                .hasMessageContaining("does not contain key");
    }

    @Test
    void jsonValue_defaultOnEmpty() throws SQLException {
        final PreparedStatement ps = dsl.select()
                .jsonValue("address", "$.missing")
                .defaultOnEmpty("it's a\\b")
                .as("missing")
                .from("users")
                .where()
                .column("name")
                .eq("Frank")
                .build(connection);

        final List<String> values = ResultSetUtil.list(ps, r -> r.getString("missing"));

        assertThat(values).containsExactly("it's a\\b");
    }

    @Test
    void jsonValue_defaultOnEmptyShouldBeConvertedToTheReturningType() throws SQLException {
        final PreparedStatement ps = dsl.select()
                .jsonValue("address", "$.missing")
                .returning(DataType.decimal(10, 2))
                .defaultOnEmpty("0.00")
                .as("missing")
                .from("users")
                .where()
                .column("name")
                .eq("Frank")
                .build(connection);

        final List<BigDecimal> values = ResultSetUtil.list(ps, r -> r.getBigDecimal("missing"));

        assertThat(values).containsExactly(new BigDecimal("0.00"));
    }

    @Test
    void jsonValue_failOnError() throws SQLException {
        final PreparedStatement ps = dsl.select()
                .jsonValue("address", "$.city")
                .returning(DataType.integer())
                .failOnError()
                .as("city")
                .from("users")
                .where()
                .column("name")
                .eq("Frank")
                .build(connection);

        assertThatThrownBy(ps::executeQuery)
                .isInstanceOf(SQLException.class)
                .hasMessageContaining("invalid input syntax");
    }

    @Test
    void jsonQuery_defaultOnEmpty() throws SQLException {
        final PreparedStatement ps = dsl.select()
                .jsonQuery("address", "$.missing")
                .defaultOnEmpty("[]")
                .as("missing")
                .from("users")
                .where()
                .column("name")
                .eq("Frank")
                .build(connection);

        final List<String> values = ResultSetUtil.list(ps, r -> r.getString("missing"));

        assertThat(values).containsExactly("[]");
    }
}
