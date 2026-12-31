package ch.lazymaple.f4j.sql.dsl;

import static ch.lazymaple.f4j.sql.testsupport.SqlAssert.assertThatSql;

import java.sql.SQLException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.plugin.StandardSqlUtil;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpecFactory;
import ch.lazymaple.f4j.sql.testsupport.SqlCaptureHelper;

class JoinSpecBuilderTest {

    private final PreparedStatementSpecFactory specFactory = StandardSqlUtil.preparedStatementSpecFactory();
    private SqlCaptureHelper sqlCaptureHelper;

    @BeforeEach
    void setUp() throws SQLException {
        sqlCaptureHelper = new SqlCaptureHelper();
    }

    @Test
    void on_shouldKeepJoinAddedSinceItsStart() throws SQLException {
        final SelectBuilder selectBuilder = new DSL(specFactory).selectAll().from("users");
        final JoinSpecBuilder orders = selectBuilder.innerJoin("orders");
        final JoinSpecBuilder items = selectBuilder.leftJoin("items");

        orders.on("users", "id", "orders", "user_id");
        items.on("users", "id", "items", "user_id");
        selectBuilder.build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper)
                .isEqualTo(
                        "SELECT * FROM \"users\" INNER JOIN \"orders\" ON \"users\".\"id\" = \"orders\".\"user_id\" LEFT JOIN \"items\" ON \"users\".\"id\" = \"items\".\"user_id\"");
    }

    @Test
    void on_shouldKeepAliasSetSinceItsStart() throws SQLException {
        final TableSelectBuilder tableSelectBuilder =
                new DSL(specFactory).selectAll().from("users");
        final JoinSpecBuilder orders = tableSelectBuilder.innerJoin("orders");
        tableSelectBuilder.as("u");

        orders.on("u", "id", "orders", "user_id");
        tableSelectBuilder.build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper)
                .isEqualTo(
                        "SELECT * FROM \"users\" AS \"u\" INNER JOIN \"orders\" ON \"u\".\"id\" = \"orders\".\"user_id\"");
    }
}
