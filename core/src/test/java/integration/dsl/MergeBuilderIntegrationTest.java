package integration.dsl;

import static org.assertj.core.api.Assertions.assertThat;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.dsl.DSL;
import ch.lazymaple.f4j.sql.plugin.StandardSqlUtil;
import ch.lazymaple.f4j.sql.testsupport.TestDatabaseUtil;
import ch.lazymaple.f4j.sql.testsupport.annotation.IntegrationTest;

@IntegrationTest
class MergeBuilderIntegrationTest {

    private Connection connection;
    private DSL dsl;

    @BeforeEach
    void setUp() throws SQLException {
        connection = TestDatabaseUtil.H2.createConnection();
        dsl = StandardSqlUtil.dsl();
        TestDatabaseUtil.H2.createUsersTable(connection);
        TestDatabaseUtil.H2.createUsersUpdatesTable(connection);
        TestDatabaseUtil.H2.insertSampleUsers(connection);
        TestDatabaseUtil.H2.insertSampleUsersUpdates(connection);
    }

    @AfterEach
    void tearDown() throws SQLException {
        TestDatabaseUtil.H2.closeConnection(connection);
    }

    @Test
    void merge_aliasKeepsItsCase() throws SQLException {
        try (PreparedStatement ps = dsl.mergeInto("users")
                .as("TGT")
                .using("users_updates", "SRC")
                .on("TGT", "id", "SRC", "id")
                .whenMatched()
                .set("name", ColumnReference.of("SRC", "name"))
                .build(connection)) {
            final int updated = ps.executeUpdate();

            assertThat(updated).isPositive();
        }
    }
}
