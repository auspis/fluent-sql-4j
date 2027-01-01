package e2e;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigInteger;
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
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.params.AfterParameterizedClassInvocation;
import org.junit.jupiter.params.BeforeParameterizedClassInvocation;
import org.junit.jupiter.params.Parameter;
import org.junit.jupiter.params.ParameterizedClass;
import org.junit.jupiter.params.provider.ValueSource;
import org.testcontainers.mysql.MySQLContainer;

import ch.lazymaple.f4j.sql.Result;
import ch.lazymaple.f4j.sql.ast.ddl.DataType;
import ch.lazymaple.f4j.sql.ast.ddl.StandardDataType;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.expression.Literal;
import ch.lazymaple.f4j.sql.ast.function.DateArithmetic;
import ch.lazymaple.f4j.sql.ast.function.Interval;
import ch.lazymaple.f4j.sql.ast.function.Interval.IntervalUnit;
import ch.lazymaple.f4j.sql.ast.function.Trim;
import ch.lazymaple.f4j.sql.dsl.DSL;
import ch.lazymaple.f4j.sql.dsl.DSLRegistry;
import ch.lazymaple.f4j.sql.dsl.OrderByBuilder;
import ch.lazymaple.f4j.sql.mysql.MysqlDSL;
import ch.lazymaple.f4j.sql.mysql.MysqlDataType;
import ch.lazymaple.f4j.sql.mysql.MysqlDialectPlugin;
import ch.lazymaple.f4j.sql.mysql.MysqlIntervalUnit;
import ch.lazymaple.f4j.sql.testsupport.ResultSetUtil;
import ch.lazymaple.f4j.sql.testsupport.ResultSetUtil.RowMapper;
import ch.lazymaple.f4j.sql.testsupport.TestDatabaseUtil;
import ch.lazymaple.f4j.sql.testsupport.annotation.E2ETest;

/**
 * End-to-end tests for MysqlDSLE2E with DSLRegistry and real MySQL database.
 * <p>
 * These tests verify that the plugin integrates correctly with the registry,
 * is discoverable via ServiceLoader, and produces functional SQL renderers
 * that work with real MySQL database operations using Testcontainers.
 * <p>
 * They run on each version that the README of the plugin declares as supported.
 */
@E2ETest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ParameterizedClass
@ValueSource(strings = {"mysql:8.0", "mysql:8.4", "mysql:9.7", "mysql:26.10"})
class MysqlDSLE2E {

    @Parameter
    private String image;

    private MySQLContainer mysql;
    private String databaseVersion;

    private static DSLRegistry registry;
    private static Connection connection;
    private static RowMapper<String> nameMapper;

    private MysqlDSL dsl;

    @BeforeParameterizedClassInvocation
    void startDatabase() throws Exception {
        mysql = new MySQLContainer(image).withTmpFs(Map.of("/var/lib/mysql", "rw"));
        mysql.start();
        registry = DSLRegistry.createWithServiceLoader();

        connection = DriverManager.getConnection(mysql.getJdbcUrl(), mysql.getUsername(), mysql.getPassword());
        databaseVersion = connection.getMetaData().getDatabaseProductVersion();

        TestDatabaseUtil.MySQL.dropUsersTable(connection);
        TestDatabaseUtil.MySQL.createUsersTable(connection);
        TestDatabaseUtil.MySQL.dropOrdersTable(connection);
        TestDatabaseUtil.MySQL.createOrdersTable(connection);
        TestDatabaseUtil.MySQL.createUsersUpdatesTable(connection);
        TestDatabaseUtil.MySQL.insertSampleUsersUpdates(connection);

        nameMapper = r -> r.getString("name");
    }

    @AfterParameterizedClassInvocation
    void stopDatabase() throws Exception {
        connection.close();
        mysql.stop();
    }

    @BeforeEach
    void setUp() throws SQLException {
        dsl = registry.dslFor(MysqlDialectPlugin.DIALECT_NAME, databaseVersion, MysqlDSL.class)
                .orElseThrow();
        TestDatabaseUtil.MySQL.truncateUsers(connection);
        TestDatabaseUtil.MySQL.insertSampleUsers(connection);
        TestDatabaseUtil.MySQL.truncateOrders(connection);
        TestDatabaseUtil.MySQL.insertSampleOrders(connection);
    }

    @Test
    void pluginDiscoveryOk() {
        Result<DSL> dslResult = registry.dslFor(MysqlDialectPlugin.DIALECT_NAME, databaseVersion);
        assertThat(dslResult).isInstanceOf(Result.Success.class);
        assertThat(dslResult.orElseThrow()).isNotNull().isInstanceOf(MysqlDSL.class);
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

        List<List<String>> results = ResultSetUtil.list(
                ps,
                r -> List.of(r.getString("name"), r.getBigDecimal("order_total").toPlainString()));

        List<List<String>> expected =
                List.of(List.of("Alice", "39.99"), List.of("Charlie", "49.99"), List.of("John Doe", "40.98"));

        assertThat(results).containsExactlyElementsOf(expected);
    }

    @Test
    void createIndex() throws SQLException {
        try (PreparedStatement ps = dsl.createIndex("idx_contact")
                .on("users")
                .columns("name", "email")
                .build(connection)) {
            ps.execute();
        }

        final ResultSet indexes =
                connection.getMetaData().getIndexInfo(connection.getCatalog(), null, "users", false, true);
        assertThat(ResultSetUtil.list(indexes, r -> r.getString("INDEX_NAME") + " " + r.getString("COLUMN_NAME")))
                .containsSubsequence("idx_contact name", "idx_contact email");
    }

    @Test
    void createTableWithAnIndex() throws SQLException {
        try (PreparedStatement ps = dsl.createTable("contacts")
                .column("email")
                .varchar(100)
                .index("idx_email", "email")
                .build(connection)) {
            ps.execute();
        }

        final ResultSet indexes =
                connection.getMetaData().getIndexInfo(connection.getCatalog(), null, "contacts", false, true);
        assertThat(ResultSetUtil.list(indexes, r -> r.getString("INDEX_NAME") + " " + r.getString("COLUMN_NAME")))
                .containsExactly("idx_email email");
    }

    @Test
    void insertOfDefaultValues() throws SQLException {
        try (PreparedStatement ps = dsl.createTable("audits")
                .column("status")
                .varchar(20)
                .defaultValue(Literal.of("new"))
                .build(connection)) {
            ps.execute();
        }

        try (PreparedStatement ps = dsl.insertInto("audits").defaultValues().build(connection)) {
            ps.executeUpdate();
        }

        final PreparedStatement audits = dsl.select("status").from("audits").build(connection);
        assertThat(ResultSetUtil.list(audits, r -> r.getString("status"))).containsExactly("new");
    }

    @Test
    void mergeStatementWithRealDatabase() throws SQLException {
        // Build and execute MERGE statement using DSL
        try (var ps = dsl.mergeInto("users")
                .as("tgt")
                .using("users_updates", "src")
                .on("tgt", "id", "src", "id")
                .whenMatched()
                .set("name", ColumnReference.of("src", "name"))
                .set("email", ColumnReference.of("src", "email"))
                .set("age", ColumnReference.of("src", "age"))
                .set("active", ColumnReference.of("src", "active"))
                .set("birthdate", ColumnReference.of("src", "birthdate"))
                .set("createdAt", ColumnReference.of("src", "createdAt"))
                .set("address", ColumnReference.of("src", "address"))
                .set("preferences", ColumnReference.of("src", "preferences"))
                .whenNotMatched()
                .set("id", ColumnReference.of("src", "id"))
                .set("name", ColumnReference.of("src", "name"))
                .set("email", ColumnReference.of("src", "email"))
                .set("age", ColumnReference.of("src", "age"))
                .set("active", ColumnReference.of("src", "active"))
                .set("birthdate", ColumnReference.of("src", "birthdate"))
                .set("createdAt", ColumnReference.of("src", "createdAt"))
                .set("address", ColumnReference.of("src", "address"))
                .set("preferences", ColumnReference.of("src", "preferences"))
                .build(connection)) {
            int affectedRows = ps.executeUpdate();
            // MySQL ON DUPLICATE KEY UPDATE returns affected rows count
            // 1 = inserted, 2 = updated (technically 1 deleted + 1 inserted in MySQL's logic)
            assertThat(affectedRows).isGreaterThan(0);
        }

        // Verify John Doe was updated
        try (var ps = connection.prepareStatement("SELECT * FROM users WHERE id = 1");
                var rs = ps.executeQuery()) {
            assertThat(rs.next()).isTrue();
            assertThat(rs.getInt("id")).isEqualTo(1);
            assertThat(rs.getString("name")).isEqualTo("John Doe");
            assertThat(rs.getString("email")).isEqualTo("john.newemail@example.com");
            assertThat(rs.getInt("age")).isEqualTo(31);
            assertThat(rs.getBoolean("active")).isTrue();
        }

        // Verify new user was inserted
        try (var ps = connection.prepareStatement("SELECT * FROM users WHERE id = 11");
                var rs = ps.executeQuery()) {
            assertThat(rs.next()).isTrue();
            assertThat(rs.getInt("id")).isEqualTo(11);
            assertThat(rs.getString("name")).isEqualTo("New User");
            assertThat(rs.getString("email")).isEqualTo("newuser@example.com");
            assertThat(rs.getInt("age")).isEqualTo(28);
            assertThat(rs.getBoolean("active")).isTrue();
        }

        // Verify total count (original 10 + 1 new = 11)
        try (var ps = connection.prepareStatement("SELECT COUNT(*) as cnt FROM users");
                var rs = ps.executeQuery()) {
            assertThat(rs.next()).isTrue();
            assertThat(rs.getInt("cnt")).isEqualTo(11);
        }
    }

    @Test
    void mergeInsertsOnlyTheRowsThatDoNotMatch() throws SQLException {
        try (PreparedStatement ps = dsl.mergeInto("users")
                .as("tgt")
                .using("users_updates", "src")
                .on("tgt", "name", "src", "name")
                .whenNotMatched()
                .set("id", ColumnReference.of("src", "id"))
                .set("name", ColumnReference.of("src", "name"))
                .set("email", ColumnReference.of("src", "email"))
                .build(connection)) {
            ps.executeUpdate();
        }

        final PreparedStatement users = dsl.select("email")
                .from("users")
                .where()
                .column("name")
                .in("John Doe", "New User")
                .orderBy()
                .asc("id")
                .build(connection);
        assertThat(ResultSetUtil.list(users, r -> r.getString("email")))
                .containsExactly("john@example.com", "newuser@example.com");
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
    void groupConcatFunction() throws SQLException {
        RowMapper<List<String>> mapper = r -> List.of(r.getString("names"), r.getString("age"));
        List<List<String>> expected = List.of(
                List.of("Bob", "15"),
                List.of("Jane Smith, Diana", "25"),
                List.of("Grace", "28"),
                List.of("John Doe, Charlie, Henry", "30"),
                List.of("Alice, Frank", "35"),
                List.of("Eve", "40"));
        OrderByBuilder selectBuilder = dsl.select()
                .column("age")
                .groupConcat("name")
                .separator(", ")
                .as("names")
                .from("users")
                .groupBy()
                .column("age")
                .orderBy()
                .asc("age");

        // prepared statement
        try (PreparedStatement ps = selectBuilder.build(connection)) {
            assertThat(ResultSetUtil.list(ps, mapper)).containsAll(expected);
        }
    }

    @Test
    void ifFunction() throws SQLException {
        RowMapper<List<String>> mapper =
                r -> List.of(r.getString("name"), r.getString("age"), r.getString("age_group"));
        List<List<String>> expected = List.of(
                List.of("Alice", "35", "adult"),
                List.of("Bob", "15", "minor"),
                List.of("Charlie", "30", "adult"),
                List.of("Diana", "25", "adult"),
                List.of("Eve", "40", "adult"),
                List.of("Frank", "35", "adult"),
                List.of("Grace", "28", "adult"),
                List.of("Henry", "30", "adult"),
                List.of("Jane Smith", "25", "adult"),
                List.of("John Doe", "30", "adult"));
        var builder = dsl.select()
                .column("name")
                .column("age")
                .ifExpr()
                .when("users", "age")
                .gte(18)
                .then("adult")
                .otherwise("minor")
                .as("age_group")
                .from("users")
                .orderBy()
                .asc("name");

        // prepared statement
        try (PreparedStatement ps = builder.build(connection)) {
            assertThat(ResultSetUtil.list(ps, mapper)).containsAll(expected);
        }
    }

    // JSON Functions E2E Tests
    // Tests verify JSON functions work with real MySQL database using existing test data.
    // Users 8, 9, 10 have JSON data in address and preferences columns.

    @Test
    void jsonExistsChecksPathInJson() throws SQLException {
        // Users 8 (Frank), 9 (Grace), 10 (Henry) have address JSON with city field
        List<String> names = ResultSetUtil.list(
                dsl.select()
                        .column("name")
                        .from("users")
                        .where()
                        .jsonExists("address", "$.city")
                        .exists()
                        .orderBy()
                        .asc("id")
                        .build(connection),
                r -> r.getString("name"));

        assertThat(names).containsExactly("Frank", "Grace", "Henry");
    }

    @Test
    void jsonExistsFailsOnError() throws SQLException {
        final PreparedStatement ps = dsl.select()
                .jsonExists("name", "$.city")
                .failOnError()
                .as("has_city")
                .from("users")
                .where()
                .column("id")
                .eq(8)
                .build(connection);

        assertThatThrownBy(ps::executeQuery).isInstanceOf(SQLException.class).hasMessageContaining("Invalid JSON text");
    }

    @Test
    void jsonValueExtractsCityFromAddress() throws SQLException {
        // Extract city for user 8 (Frank - Milan)
        List<String> cities = ResultSetUtil.list(
                dsl.select()
                        .jsonValue("address", "$.city")
                        .as("city")
                        .from("users")
                        .where()
                        .column("id")
                        .eq(8)
                        .build(connection),
                r -> r.getString("city"));

        assertThat(cities).containsExactly("Milan");
    }

    @Test
    void jsonValueReturnsTheAskedType() throws SQLException {
        final PreparedStatement ps = dsl.select()
                .jsonValue("address", "$.zip")
                .returning(DataType.of(MysqlDataType.UNSIGNED))
                .as("zip")
                .from("users")
                .where()
                .column("id")
                .eq(8)
                .build(connection);

        assertThat(ResultSetUtil.list(ps, r -> r.getObject("zip"))).containsExactly(new BigInteger("20100"));
    }

    @Test
    void jsonValueReturnsTheDefaultOnEmpty() throws SQLException {
        final PreparedStatement ps = dsl.select()
                .jsonValue("address", "$.floor")
                .defaultOnEmpty("it's \\ unknown")
                .as("floor")
                .from("users")
                .where()
                .column("id")
                .eq(8)
                .build(connection);

        assertThat(ResultSetUtil.list(ps, r -> r.getString("floor"))).containsExactly("it's \\ unknown");
    }

    @Test
    void jsonValueFailsOnEmpty() throws SQLException {
        final PreparedStatement ps = dsl.select()
                .jsonValue("address", "$.floor")
                .failOnEmpty()
                .as("floor")
                .from("users")
                .where()
                .column("id")
                .eq(8)
                .build(connection);

        assertThatThrownBy(ps::executeQuery)
                .isInstanceOf(SQLException.class)
                .hasMessageContaining("No value was found");
    }

    @Test
    void jsonValueFailsOnError() throws SQLException {
        final PreparedStatement ps = dsl.select()
                .jsonValue("address", "$.city")
                .returning(DataType.of(MysqlDataType.UNSIGNED))
                .failOnError()
                .as("city")
                .from("users")
                .where()
                .column("id")
                .eq(8)
                .build(connection);

        assertThatThrownBy(ps::executeQuery).isInstanceOf(SQLException.class).hasMessageContaining("out of range");
    }

    /** Without a type, the JSON_VALUE of MySQL gives NULL for a text of more than 512 characters. */
    @Test
    void jsonValueWithDefaultReadsLongTexts() throws SQLException {
        final String text = "x".repeat(600);
        try (PreparedStatement update =
                connection.prepareStatement("UPDATE users SET address = JSON_OBJECT('city', ?) WHERE id = 8")) {
            update.setString(1, text);
            update.executeUpdate();
        }

        final PreparedStatement ps = dsl.select()
                .jsonValue("address", "$.city")
                .defaultOnEmpty("none")
                .as("city")
                .from("users")
                .where()
                .column("id")
                .eq(8)
                .build(connection);

        assertThat(ResultSetUtil.list(ps, r -> r.getString("city"))).containsExactly(text);
    }

    @Test
    void jsonQueryExtractsFullObject() throws SQLException {
        // Extract full address object for user 9 (Grace - Rome)
        List<String> addresses = ResultSetUtil.list(
                dsl.select()
                        .jsonQuery("address", "$")
                        .as("addr")
                        .from("users")
                        .where()
                        .column("id")
                        .eq(9)
                        .build(connection),
                r -> r.getString("addr"));

        assertThat(addresses).hasSize(1);
        String address = addresses.get(0);
        assertThat(address).contains("Rome", "Via Torino 45", "00100", "Italy");
    }

    @Test
    void jsonQueryReturnsTheAskedType() throws SQLException {
        final PreparedStatement ps = dsl.select()
                .jsonQuery("address", "$.city")
                .returning(DataType.of(StandardDataType.CHAR))
                .as("addr")
                .from("users")
                .where()
                .column("id")
                .eq(8)
                .build(connection);

        assertThat(ResultSetUtil.list(ps, r -> r.getString("addr"))).containsExactly("Milan");
    }

    @Test
    void jsonQueryReturnsTheDefaultOnEmpty() throws SQLException {
        final PreparedStatement ps = dsl.select()
                .jsonQuery("address", "$.phones")
                .defaultOnEmpty("[]")
                .as("addr")
                .from("users")
                .where()
                .column("id")
                .eq(8)
                .build(connection);

        assertThat(ResultSetUtil.list(ps, r -> r.getString("addr"))).containsExactly("[]");
    }

    @Test
    void jsonQueryWithDefaultReadsAnObject() throws SQLException {
        final PreparedStatement ps = dsl.select()
                .jsonQuery("address", "$")
                .defaultOnEmpty("{}")
                .as("addr")
                .from("users")
                .where()
                .column("id")
                .eq(8)
                .build(connection);

        assertThat(ResultSetUtil.list(ps, r -> r.getString("addr")))
                .singleElement()
                .asString()
                .startsWith("{")
                .contains("Milan");
    }

    @Test
    void jsonQueryWithDefaultGivesNullForMoreValues() throws SQLException {
        final PreparedStatement ps = dsl.select()
                .jsonQuery("address", "$.*")
                .defaultOnEmpty("[]")
                .as("addr")
                .from("users")
                .where()
                .column("id")
                .eq(8)
                .build(connection);

        assertThat(ResultSetUtil.list(ps, r -> r.getString("addr"))).containsOnlyNulls();
    }

    @Test
    void jsonQueryFailsOnEmpty() throws SQLException {
        final PreparedStatement ps = dsl.select()
                .jsonQuery("address", "$.phones")
                .failOnEmpty()
                .as("addr")
                .from("users")
                .where()
                .column("id")
                .eq(8)
                .build(connection);

        assertThatThrownBy(ps::executeQuery)
                .isInstanceOf(SQLException.class)
                .hasMessageContaining("No value was found");
    }

    @Test
    void complexJsonQueryWithMultipleFunctions() throws SQLException {
        // Combine JSON_EXISTS, JSON_VALUE, WHERE with JSON conditions
        RowMapper<List<String>> mapper = r -> List.of(r.getString("name"), r.getString("city"));

        List<List<String>> results = ResultSetUtil.list(
                dsl.select()
                        .column("name")
                        .jsonValue("address", "$.city")
                        .as("city")
                        .from("users")
                        .where()
                        .jsonValue("address", "$.city")
                        .eq("Milan")
                        .or()
                        .jsonValue("address", "$.city")
                        .eq("Rome")
                        .orderBy()
                        .asc("city")
                        .build(connection),
                mapper);

        assertThat(results).hasSize(2);
        assertThat(results)
                .extracting(r -> r.get(0), r -> r.get(1))
                .containsExactly(
                        org.assertj.core.api.Assertions.tuple("Frank", "Milan"),
                        org.assertj.core.api.Assertions.tuple("Grace", "Rome"));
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
    void groupConcatFunctionWithPreparedStatement() throws SQLException {
        // Use GROUP_CONCAT to concatenate names by age group
        var selectBuilder = dsl.select()
                .column("age")
                .groupConcat("name")
                .separator(", ")
                .as("names")
                .from("users")
                .groupBy()
                .column("age")
                .orderBy()
                .asc("age");

        // Execute and verify results
        try (PreparedStatement ps = selectBuilder.build(connection);
                var rs = ps.executeQuery()) {
            boolean found30YearOlds = false;
            while (rs.next()) {
                int age = rs.getInt("age");
                String names = rs.getString("names");
                assertThat(names).isNotNull();

                // Verify 30-year-olds are concatenated
                if (age == 30) {
                    found30YearOlds = true;
                    // Should contain multiple names separated by ", "
                    assertThat(names).contains(", ");
                    assertThat(names.split(", ")).hasSizeGreaterThanOrEqualTo(2);
                }
            }
            assertThat(found30YearOlds).isTrue();
        }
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
    void datePlusIntervalOfMysqlUnit() throws SQLException {
        final DateArithmetic sum = DateArithmetic.addition(
                ColumnReference.of("users", "createdAt"), new Interval(Literal.of(2), MysqlIntervalUnit.WEEK));

        final PreparedStatement ps = dsl.select()
                .expression(sum)
                .as("result")
                .from("users")
                .where()
                .column("id")
                .eq(1)
                .build(connection);

        assertThat(ResultSetUtil.list(ps, r -> r.getObject("result", LocalDateTime.class)))
                .containsExactly(LocalDateTime.of(2023, 1, 15, 0, 0));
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
    void dateFormatFunction() throws SQLException {
        // Get DSL from registry
        var dsl =
                registry.dslFor(MysqlDialectPlugin.DIALECT_NAME, MysqlDSL.class).orElseThrow();

        // Use DATE_FORMAT fluent API to format birthdates
        var selectBuilder = dsl.select()
                .column("name")
                .dateFormat("birthdate", "%Y-%m-%d")
                .as("formatted_date")
                .from("users")
                .orderBy()
                .asc("name")
                .fetch(5);

        try (PreparedStatement ps = selectBuilder.build(connection);
                var rs = ps.executeQuery()) {
            int count = 0;
            while (rs.next()) {
                count++;
                String name = rs.getString("name");
                String formattedDate = rs.getString("formatted_date");

                assertThat(name).isNotNull();
                assertThat(formattedDate).isNotNull();
                // Verify format is YYYY-MM-DD
                assertThat(formattedDate).matches("\\d{4}-\\d{2}-\\d{2}");
            }
            assertThat(count).isEqualTo(5);
        }
    }

    @Test
    void complexQueryWithMultipleMySQLFunctions() throws SQLException {
        // Combine multiple MySQL custom functions: GROUP_CONCAT and COUNT
        var selectBuilder = dsl.select()
                .column("age")
                .groupConcat("name")
                .separator(" | ")
                .as("users_list")
                .countStar()
                .as("user_count")
                .from("users")
                .where()
                .column("active")
                .eq(true)
                .groupBy()
                .column("age")
                .orderBy()
                .asc("age");

        try (PreparedStatement ps = selectBuilder.build(connection);
                var rs = ps.executeQuery()) {
            boolean foundResults = false;
            while (rs.next()) {
                foundResults = true;
                int age = rs.getInt("age");
                String usersList = rs.getString("users_list");
                int userCount = rs.getInt("user_count");

                assertThat(age).isGreaterThan(0);
                assertThat(usersList).isNotNull();
                assertThat(userCount).isGreaterThanOrEqualTo(1);

                // Verify GROUP_CONCAT with custom separator
                if (userCount > 1) {
                    assertThat(usersList).contains(" | ");
                }
            }
            assertThat(foundResults).isTrue();
        }
    }

    @Test
    void concatFunctionWithBuilder() throws SQLException {
        var selectBuilder = dsl.select()
                .concat()
                .column("name")
                .column("email")
                .as("name_email")
                .from("users")
                .where()
                .column("id")
                .eq(1);

        try (PreparedStatement ps = selectBuilder.build(connection);
                var rs = ps.executeQuery()) {
            assertThat(rs.next()).isTrue();
            String result = rs.getString("name_email");
            assertThat(result).isEqualTo("John Doejohn@example.com");
        }
    }

    @Test
    void coalesceFunctionWithBuilder() throws SQLException {
        // COALESCE returns first non-NULL value
        var selectBuilder = dsl.select()
                .coalesce()
                .column("email")
                .column("name")
                .as("contact")
                .from("users")
                .where()
                .column("id")
                .eq(1);

        try (PreparedStatement ps = selectBuilder.build(connection);
                var rs = ps.executeQuery()) {
            assertThat(rs.next()).isTrue();
            String result = rs.getString("contact");
            assertThat(result).isEqualTo("john@example.com");
        }
    }

    @Test
    void ifnullFunction() throws SQLException {
        // Add a row with NULL email for testing
        try (var stmt = connection.createStatement()) {
            stmt.execute(
                    "INSERT INTO users VALUES (99, 'Test User', NULL, 30, true, '1990-01-01', '2023-01-01', NULL, NULL)");
        }

        var selectBuilder = dsl.select()
                .column("name")
                .ifnull("email", "no-email@example.com")
                .as("contact_email")
                .from("users")
                .where()
                .column("id")
                .eq(99);

        try (PreparedStatement ps = selectBuilder.build(connection);
                var rs = ps.executeQuery()) {
            assertThat(rs.next()).isTrue();
            String name = rs.getString("name");
            String email = rs.getString("contact_email");
            assertThat(name).isEqualTo("Test User");
            assertThat(email).isEqualTo("no-email@example.com");
        }
    }

    @Test
    void inheritedSumAggregateFunction() throws SQLException {
        var selectBuilder = dsl.select().sum("age").as("total_age").from("users");

        try (PreparedStatement ps = selectBuilder.build(connection);
                var rs = ps.executeQuery()) {
            assertThat(rs.next()).isTrue();
            int totalAge = rs.getInt("total_age");
            assertThat(totalAge).isEqualTo(293); // Sum of all ages: 30+25+15+35+30+25+40+35+28+30
        }
    }

    @Test
    void inheritedCountDistinctAggregateFunction() throws SQLException {
        var selectBuilder =
                dsl.select().countDistinct("age").as("distinct_ages").from("users");

        try (PreparedStatement ps = selectBuilder.build(connection);
                var rs = ps.executeQuery()) {
            assertThat(rs.next()).isTrue();
            int distinctAges = rs.getInt("distinct_ages");
            assertThat(distinctAges).isEqualTo(6); // Distinct ages: 15, 25, 28, 30, 35, 40
        }
    }

    @Test
    void ifFunctionWithComplexCondition() throws SQLException {
        var selectBuilder = dsl.select()
                .column("name")
                .ifExpr()
                .when("age")
                .gte(30)
                .then("Adult")
                .otherwise("Young")
                .as("age_category")
                .from("users")
                .orderBy()
                .asc("id");

        try (PreparedStatement ps = selectBuilder.build(connection);
                var rs = ps.executeQuery()) {
            int count = 0;
            while (rs.next()) {
                count++;
                String name = rs.getString("name");
                String category = rs.getString("age_category");

                assertThat(name).isNotNull();
                assertThat(category).isIn("Adult", "Young");

                // Verify specific cases
                if (name.equals("John Doe")) {
                    assertThat(category).isEqualTo("Adult"); // age = 30
                } else if (name.equals("Bob")) {
                    assertThat(category).isEqualTo("Young"); // age = 15
                }
            }
            assertThat(count).isEqualTo(10);
        }
    }

    @Test
    void parameterBindingPreventsSqlInjection() throws SQLException {
        // Insert a user with single quotes in name via raw SQL (mimics PreparedStatement binding)
        String maliciousPayload = "O'Reilly'); DROP TABLE users; --";
        try (var stmt = connection.createStatement()) {
            stmt.execute(String.format(
                    "INSERT INTO users VALUES (99, '%s', 'oreilly@example.com', 30, true, '1990-01-01', '2023-01-01', NULL, NULL)",
                    maliciousPayload.replace("'", "''")));
        }

        // Verify retrieval by id: name should be exactly the payload (no double-escaping)
        try (PreparedStatement ps = dsl.select()
                        .column("name")
                        .from("users")
                        .where()
                        .column("id")
                        .eq(99)
                        .build(connection);
                var rs = ps.executeQuery()) {
            assertThat(rs.next()).isTrue();
            String retrievedName = rs.getString("name");
            assertThat(retrievedName).isEqualTo(maliciousPayload);
        }

        // Verify select filtered by name with single quote (parameter binding)
        try (PreparedStatement ps = dsl.select()
                        .column("id")
                        .column("name")
                        .from("users")
                        .where()
                        .column("name")
                        .eq(maliciousPayload)
                        .build(connection);
                var rs = ps.executeQuery()) {
            assertThat(rs.next()).isTrue();
            assertThat(rs.getInt("id")).isEqualTo(99);
            assertThat(rs.getString("name")).isEqualTo(maliciousPayload);
        }

        // Verify table integrity: count should be 11 (10 fixture + 1 inserted)
        try (PreparedStatement ps = connection.prepareStatement("SELECT COUNT(*) as cnt FROM users");
                var rs = ps.executeQuery()) {
            assertThat(rs.next()).isTrue();
            assertThat(rs.getInt("cnt")).isEqualTo(11);
        }
    }
}
