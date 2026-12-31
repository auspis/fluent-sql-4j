package integration;

import static org.assertj.core.api.Assertions.assertThat;

import java.sql.Connection;
import java.sql.SQLException;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.expression.Literal;
import ch.lazymaple.f4j.sql.ast.predicate.Comparison;
import ch.lazymaple.f4j.sql.ast.query.From;
import ch.lazymaple.f4j.sql.ast.query.Select;
import ch.lazymaple.f4j.sql.ast.query.SelectStatement;
import ch.lazymaple.f4j.sql.ast.query.Where;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.testsupport.TestDatabaseUtil;
import ch.lazymaple.f4j.sql.testsupport.annotation.IntegrationTest;

/**
 * Integration tests for AstToPreparedStatementSpecVisitor with H2 in-memory database.
 */
@IntegrationTest
class AstToPreparedStatementSpecVisitorTest {

    private Connection connection;
    private AstToPreparedStatementSpecVisitor specFactory;

    @BeforeEach
    void setUp() throws SQLException {
        connection = TestDatabaseUtil.H2.createConnection();
        specFactory = new AstToPreparedStatementSpecVisitor();

        TestDatabaseUtil.H2.createUsersTable(connection);
        TestDatabaseUtil.H2.insertSampleUsers(connection);
    }

    @AfterEach
    void tearDown() throws SQLException {
        if (connection != null && !connection.isClosed()) {
            connection.close();
        }
    }

    @Test
    void selectUserByNameGeneratesCorrectSqlAndParameters() throws SQLException {
        // Build SELECT statement using the AST
        SelectStatement selectStmt = SelectStatement.builder()
                .select(Select.of()) // Empty select generates SELECT *
                .from(From.fromTable("users"))
                .where(Where.of(Comparison.eq(ColumnReference.of("users", "name"), Literal.of("John Doe"))))
                .build();

        // Generate SQL and parameters using AstToPreparedStatementSpecVisitor
        AstContext context = new AstContext();
        PreparedStatementSpec result = selectStmt.accept(specFactory, context);

        // Verify generated SQL and parameters
        assertThat(result.sql()).isEqualTo("SELECT * FROM \"users\" WHERE \"name\" = ?");
        assertThat(result.parameters()).containsExactly("John Doe");

        // Execute the generated SQL on real H2 database to verify it works
        try (var ps = connection.prepareStatement(result.sql())) {
            for (int i = 0; i < result.parameters().size(); i++) {
                ps.setObject(i + 1, result.parameters().get(i));
            }

            var rs = ps.executeQuery();
            assertThat(rs.next()).isTrue();
            assertThat(rs.getString("name")).isEqualTo("John Doe");
            assertThat(rs.getInt("age")).isEqualTo(30);
            assertThat(rs.next()).isFalse();
        }
    }
}
