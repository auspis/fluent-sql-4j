package ch.lazymaple.f4j.sql.dsl;

import static ch.lazymaple.f4j.sql.testsupport.SqlAssert.assertThatSql;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.sql.SQLException;

import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.plugin.StandardSqlUtil;
import ch.lazymaple.f4j.sql.testsupport.SqlCaptureHelper;

class SelectProjectionBuilderTest {

    private final DSL dsl = StandardSqlUtil.dsl();

    @Test
    void from_shouldReadFromSubquery() throws SQLException {
        final SqlCaptureHelper sqlCaptureHelper = new SqlCaptureHelper();
        final SelectBuilder adults =
                dsl.select("age").from("users").where().column("age").gte(18);

        dsl.select().avg("age").as("averageAge").from(adults, "adults").build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper).isEqualTo("""
                SELECT AVG("adults"."age") AS "averageAge" \
                FROM (SELECT "users"."age" FROM "users" WHERE "users"."age" >= ?) AS "adults"\
                """);
    }

    @Test
    void from_shouldRejectSubqueryWithoutProjections() {
        final SelectBuilder users = dsl.select("age").from("users");
        final SelectProjectionBuilder<?> selectProjectionBuilder = dsl.select();

        assertThatThrownBy(() -> selectProjectionBuilder.from(users, "u"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("At least one projection must be specified before calling from()");
    }
}
