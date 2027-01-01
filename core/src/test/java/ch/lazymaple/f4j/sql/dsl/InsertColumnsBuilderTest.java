package ch.lazymaple.f4j.sql.dsl;

import static ch.lazymaple.f4j.sql.testsupport.SqlAssert.assertThatSql;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.sql.SQLException;

import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.plugin.StandardSqlUtil;
import ch.lazymaple.f4j.sql.testsupport.SqlCaptureHelper;

class InsertColumnsBuilderTest {

    private final DSL dsl = StandardSqlUtil.dsl();
    private final StandardInsertBuilder insertBuilder =
            new StandardInsertBuilder(StandardSqlUtil.preparedStatementSpecFactory(), "archive");

    @Test
    void select() throws SQLException {
        final SqlCaptureHelper sqlCaptureHelper = new SqlCaptureHelper();

        insertBuilder
                .columns("id", "name")
                .select(dsl.select("id", "name")
                        .from("users")
                        .where()
                        .column("active")
                        .eq(false))
                .build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper).isEqualTo("""
                INSERT INTO "archive" ("id", "name") \
                SELECT "users"."id", "users"."name" FROM "users" WHERE "users"."active" = ?\
                """);
    }

    @Test
    void select_shouldRefuseANullQuery() {
        final InsertColumnsBuilder<StandardInsertBuilder> builder = insertBuilder.columns("id");

        assertThatThrownBy(() -> builder.select(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Query cannot be null");
    }

    @Test
    void select_shouldRefuseToFollowSet() {
        final SelectBuilder users = dsl.select("id").from("users");
        final InsertColumnsBuilder<StandardInsertBuilder> builder =
                insertBuilder.set("name", "John").columns("id");

        assertThatThrownBy(() -> builder.select(users))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("An INSERT takes its values from set(...) or from one query");
    }
}
