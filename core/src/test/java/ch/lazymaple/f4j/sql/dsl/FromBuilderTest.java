package ch.lazymaple.f4j.sql.dsl;

import static ch.lazymaple.f4j.sql.testsupport.SqlAssert.assertThatSql;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.sql.SQLException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import ch.lazymaple.f4j.sql.plugin.StandardSqlUtil;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpecFactory;
import ch.lazymaple.f4j.sql.testsupport.SqlCaptureHelper;

class FromBuilderTest {

    private final PreparedStatementSpecFactory specFactory = StandardSqlUtil.preparedStatementSpecFactory();

    @Test
    void from_shouldQualifyColumnsWithSubqueryAlias() throws SQLException {
        final SqlCaptureHelper sqlCaptureHelper = new SqlCaptureHelper();
        final SelectBuilder subquery = new FromBuilder(specFactory, "id").from("users");

        new FromBuilder(specFactory, "id").from(subquery, "u").build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper)
                .isEqualTo("SELECT \"u\".\"id\" FROM (SELECT \"users\".\"id\" FROM \"users\") AS \"u\"");
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   "})
    void from_shouldRejectBlankTableName(String tableName) {
        final FromBuilder fromBuilder = new FromBuilder(specFactory, "*");

        assertThatThrownBy(() -> fromBuilder.from(tableName))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("TableIdentifier name cannot be null or empty");
    }

    @Test
    void from_shouldRejectNullSubquery() {
        final FromBuilder fromBuilder = new FromBuilder(specFactory, "*");

        assertThatThrownBy(() -> fromBuilder.from((SelectBuilder) null, "alias"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Subquery cannot be null");
    }

    @Test
    void from_shouldRejectNullSubqueryAlias() {
        final SelectBuilder subquery = new FromBuilder(specFactory, "*").from("users");
        final FromBuilder fromBuilder = new FromBuilder(specFactory, "*");

        assertThatThrownBy(() -> fromBuilder.from(subquery, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Alias cannot be null or empty for subquery");
    }

    @Test
    void from_shouldRejectEmptySubqueryAlias() {
        final SelectBuilder subquery = new FromBuilder(specFactory, "*").from("users");
        final FromBuilder fromBuilder = new FromBuilder(specFactory, "*");

        assertThatThrownBy(() -> fromBuilder.from(subquery, ""))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Alias cannot be null or empty for subquery");
    }
}
