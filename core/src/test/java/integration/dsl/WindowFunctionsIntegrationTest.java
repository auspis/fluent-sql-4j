package integration.dsl;

import static org.assertj.core.api.Assertions.assertThat;

import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.function.OverClause;
import ch.lazymaple.f4j.sql.ast.function.WindowFunction;
import ch.lazymaple.f4j.sql.ast.query.ScalarExpressionProjection;
import ch.lazymaple.f4j.sql.ast.query.Select;
import ch.lazymaple.f4j.sql.ast.query.Sorting;
import ch.lazymaple.f4j.sql.dsl.SelectBuilder;
import ch.lazymaple.f4j.sql.plugin.StandardSqlUtil;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpecFactory;
import ch.lazymaple.f4j.sql.testsupport.TestDatabaseUtil;
import ch.lazymaple.f4j.sql.testsupport.annotation.IntegrationTest;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@IntegrationTest
class WindowFunctionsIntegrationTest {

    private Connection connection;
    private PreparedStatementSpecFactory specFactory;

    @BeforeEach
    void setUp() throws SQLException {
        connection = TestDatabaseUtil.H2.createConnection();
        specFactory = StandardSqlUtil.preparedStatementSpecFactory();
        prepareData();
    }

    @AfterEach
    void tearDown() throws SQLException {
        TestDatabaseUtil.H2.closeConnection(connection);
    }

    @Test
    void rowNumberOrdersBySalary() throws SQLException {
        Select select = Select.builder()
                .projection(new ScalarExpressionProjection(ColumnReference.of("employees", "name")))
                .projection(new ScalarExpressionProjection(ColumnReference.of("employees", "salary")))
                .projection(new ScalarExpressionProjection(
                        WindowFunction.rowNumber(OverClause.builder()
                                .orderBy(Sorting.desc(ColumnReference.of("employees", "salary")))
                                .build()),
                        "row_num"))
                .build();

        PreparedStatement ps =
                new SelectBuilder(specFactory, select).from("employees").build(connection);

        List<List<Object>> rows = ch.lazymaple.f4j.sql.testsupport.ResultSetUtil.list(
                ps, rs -> List.of(rs.getString("name"), rs.getInt("row_num")));

        assertThat(rows)
                .containsExactly(List.of("Alice", 1), List.of("Bob", 2), List.of("Carol", 3), List.of("Dave", 4));
    }

    @Test
    void rowNumberPartitionByDepartment() throws SQLException {
        Select select = Select.builder()
                .projection(new ScalarExpressionProjection(ColumnReference.of("employees", "department")))
                .projection(new ScalarExpressionProjection(ColumnReference.of("employees", "name")))
                .projection(new ScalarExpressionProjection(ColumnReference.of("employees", "salary")))
                .projection(new ScalarExpressionProjection(
                        WindowFunction.rowNumber(OverClause.builder()
                                .partitionBy(ColumnReference.of("employees", "department"))
                                .orderBy(Sorting.desc(ColumnReference.of("employees", "salary")))
                                .build()),
                        "dept_row_num"))
                .build();

        PreparedStatement ps =
                new SelectBuilder(specFactory, select).from("employees").build(connection);

        List<List<Object>> rows = ch.lazymaple.f4j.sql.testsupport.ResultSetUtil.list(
                ps, rs -> List.of(rs.getString("department"), rs.getString("name"), rs.getInt("dept_row_num")));

        assertThat(rows)
                .containsExactly(
                        List.of("Engineering", "Alice", 1),
                        List.of("Engineering", "Bob", 2),
                        List.of("HR", "Carol", 1),
                        List.of("HR", "Dave", 2));
    }

    private void prepareData() throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            stmt.executeUpdate("DROP TABLE IF EXISTS employees");
            stmt.executeUpdate(
                    "CREATE TABLE employees (id INT PRIMARY KEY, name VARCHAR(100), department VARCHAR(50), salary INT)");
            stmt.executeUpdate("INSERT INTO employees (id, name, department, salary) VALUES "
                    + "(1, 'Alice', 'Engineering', 90000), "
                    + "(2, 'Bob', 'Engineering', 80000), "
                    + "(3, 'Carol', 'HR', 70000), "
                    + "(4, 'Dave', 'HR', 60000)");
        }
    }
}
