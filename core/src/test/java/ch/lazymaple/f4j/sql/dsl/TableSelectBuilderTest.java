package ch.lazymaple.f4j.sql.dsl;

import static ch.lazymaple.f4j.sql.testsupport.SqlAssert.assertThatSql;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.function.Consumer;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import ch.lazymaple.f4j.sql.ast.function.AggregateCall;
import ch.lazymaple.f4j.sql.ast.query.AggregateCallProjection;
import ch.lazymaple.f4j.sql.ast.query.Select;
import ch.lazymaple.f4j.sql.plugin.StandardSqlUtil;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpecFactory;
import ch.lazymaple.f4j.sql.testsupport.SqlCaptureHelper;

class TableSelectBuilderTest {

    private final PreparedStatementSpecFactory specFactory = StandardSqlUtil.preparedStatementSpecFactory();
    private SqlCaptureHelper sqlCaptureHelper;

    @BeforeEach
    void setUp() throws SQLException {
        sqlCaptureHelper = new SqlCaptureHelper();
    }

    @Test
    void as() throws SQLException {
        final SelectBuilder selectBuilder = new FromBuilder(specFactory, "name", "email")
                .from("users")
                .as("u")
                .where()
                .column("name")
                .eq("John");

        final PreparedStatement preparedStatement = selectBuilder.build(sqlCaptureHelper.getConnection());

        assertThat(preparedStatement).isSameAs(sqlCaptureHelper.getPreparedStatement());
        assertThatSql(sqlCaptureHelper)
                .isEqualTo("SELECT \"name\", \"email\" FROM \"users\" AS \"u\" WHERE \"name\" = ?");
        verify(sqlCaptureHelper.getPreparedStatement()).setObject(1, "John");
    }

    @Test
    void as_shouldNotRetargetCountStar() throws SQLException {
        final Select select = Select.of(new AggregateCallProjection(AggregateCall.countStar()));

        new FromBuilder(specFactory, select).from("users").as("u").build(sqlCaptureHelper.getConnection());

        assertThatSql(sqlCaptureHelper).isEqualTo("SELECT COUNT(*) FROM \"users\" AS \"u\"");
    }

    @Test
    void as_shouldRejectNullAlias() {
        final TableSelectBuilder tableSelectBuilder =
                new DSL(specFactory).selectAll().from("users");

        assertThatThrownBy(() -> tableSelectBuilder.as(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Alias cannot be null or empty");
    }

    @Test
    void as_shouldRejectEmptyAlias() {
        final TableSelectBuilder tableSelectBuilder =
                new DSL(specFactory).selectAll().from("users");

        assertThatThrownBy(() -> tableSelectBuilder.as(""))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Alias cannot be null or empty");
    }

    @Test
    void as_shouldRejectBlankAlias() {
        final TableSelectBuilder tableSelectBuilder =
                new DSL(specFactory).selectAll().from("users");

        assertThatThrownBy(() -> tableSelectBuilder.as("   "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Alias cannot be null or empty");
    }

    @ParameterizedTest
    @MethodSource("stepsAfterFrom")
    void as_shouldRejectBuilderChangedSinceFrom(Consumer<TableSelectBuilder> step) {
        final TableSelectBuilder tableSelectBuilder =
                new DSL(specFactory).selectAll().from("users");
        step.accept(tableSelectBuilder);

        assertThatThrownBy(() -> tableSelectBuilder.as("u"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("as() must follow from(table)");
    }

    static Stream<Consumer<TableSelectBuilder>> stepsAfterFrom() {
        return Stream.of(
                builder -> builder.crossJoin("orders"),
                builder -> builder.where().column("age").gt(18),
                builder -> builder.groupBy().column("age").fetch(10),
                builder -> builder.having().column("id").gt(1),
                builder -> builder.orderBy().asc("name").done(),
                builder -> builder.fetch(10),
                builder -> builder.as("a"));
    }
}
