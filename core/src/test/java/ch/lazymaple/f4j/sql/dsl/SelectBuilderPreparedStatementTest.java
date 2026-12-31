package ch.lazymaple.f4j.sql.dsl;

import static ch.lazymaple.f4j.sql.testsupport.SqlAssert.assertThatSql;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;

import java.sql.PreparedStatement;
import java.sql.SQLException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.plugin.StandardSqlUtil;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpecFactory;
import ch.lazymaple.f4j.sql.testsupport.SqlCaptureHelper;

class SelectBuilderPreparedStatementTest {

    private PreparedStatementSpecFactory specFactory;
    private SqlCaptureHelper sqlCaptureHelper;

    @BeforeEach
    void setUp() throws SQLException {
        specFactory = StandardSqlUtil.preparedStatementSpecFactory();
        sqlCaptureHelper = new SqlCaptureHelper();
    }

    @Test
    void buildRequiresConnection() {
        SelectBuilder builder = new DSL(specFactory)
                .selectAll()
                .from("users")
                .where()
                .column("age")
                .gt(20);

        assertThatThrownBy(() -> builder.build(null)).isInstanceOf(NullPointerException.class);
    }

    @Test
    void buildCompilesWithoutError() throws SQLException {
        PreparedStatement result = new FromBuilder(specFactory, "name", "email")
                .from("users")
                .where()
                .column("age")
                .gte(18)
                .and()
                .column("status")
                .eq("active")
                .build(sqlCaptureHelper.getConnection());

        assertThat(result).isSameAs(sqlCaptureHelper.getPreparedStatement());
        assertThatSql(sqlCaptureHelper)
                .isEqualTo("SELECT \"name\", \"email\" FROM \"users\" WHERE (\"age\" >= ?) AND (\"status\" = ?)");
        verify(sqlCaptureHelper.getPreparedStatement()).setObject(1, 18);
        verify(sqlCaptureHelper.getPreparedStatement()).setObject(2, "active");
    }

    @Test
    void buildWithJoinCompilesWithoutError() throws SQLException {
        PreparedStatement result = new FromBuilder(specFactory, "name", "email")
                .from("users")
                .as("u")
                .innerJoin("orders")
                .as("o")
                .on("u", "id", "o", "user_id")
                .where()
                .column("status")
                .eq("active")
                .build(sqlCaptureHelper.getConnection());

        assertThat(result).isSameAs(sqlCaptureHelper.getPreparedStatement());
        assertThatSql(sqlCaptureHelper)
                .isEqualTo(
                        "SELECT \"u\".\"name\", \"u\".\"email\" FROM \"users\" AS \"u\" INNER JOIN \"orders\" AS \"o\" ON \"u\".\"id\" = \"o\".\"user_id\" WHERE \"u\".\"status\" = ?");
        verify(sqlCaptureHelper.getPreparedStatement()).setObject(1, "active");
    }
}
