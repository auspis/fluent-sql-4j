package ch.lazymaple.f4j.sql.dsl;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import ch.lazymaple.f4j.sql.plugin.StandardSqlUtil;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpecFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class FromBuilderTest {

    private final PreparedStatementSpecFactory specFactory = StandardSqlUtil.preparedStatementSpecFactory();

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
