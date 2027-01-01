package ch.lazymaple.f4j.sql.mysql;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;

import ch.lazymaple.f4j.sql.Result;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.dsl.DSL;
import ch.lazymaple.f4j.sql.dsl.DSLRegistry;
import ch.lazymaple.f4j.sql.dsl.MergeBuilder;
import ch.lazymaple.f4j.sql.dsl.SelectBuilder;
import ch.lazymaple.f4j.sql.testsupport.SqlCaptureHelper;
import ch.lazymaple.f4j.sql.testsupport.annotation.ComponentTest;

/**
 * Component test verifying that MySQLDSL is correctly integrated
 * into the plugin system and can be retrieved via DSLRegistry.
 */
@ComponentTest
class MysqlDSLComponentTest {

    @Test
    void shouldRetrieveMySQLDSLFromRegistry() {
        DSLRegistry registry = DSLRegistry.createWithServiceLoader();

        DSL dsl = registry.dslFor(MysqlDialectPlugin.DIALECT_NAME, "8.0.35").orElseThrow();

        // Verify we got MySQLDSL, not base DSL
        assertThat(dsl).isInstanceOf(MysqlDSL.class);
    }

    @ParameterizedTest
    @ValueSource(strings = {"8.0.46", "8.0.35-0ubuntu0.22.04.1", "8.4.13", "9.7.4", "26.10.0"})
    void dslFor_shouldFindTheVersionsThatMySQLReports(String version) {
        final DSLRegistry registry = DSLRegistry.createWithServiceLoader();

        final Result<DSL> result = registry.dslFor(MysqlDialectPlugin.DIALECT_NAME, version);

        assertThat(result.orElseThrow()).isInstanceOf(MysqlDSL.class);
    }

    @Test
    void dslFor_shouldRefuseAnOlderVersion() {
        final DSLRegistry registry = DSLRegistry.createWithServiceLoader();

        final Result<DSL> result = registry.dslFor(MysqlDialectPlugin.DIALECT_NAME, "5.7.44");

        assertThat(result.isFailure()).isTrue();
    }

    @Test
    void mysqlDslHasStandardAndCustomMethodsToo() {
        DSLRegistry registry = DSLRegistry.createWithServiceLoader();
        MysqlDSL mysqlDsl = registry.dslFor(MysqlDialectPlugin.DIALECT_NAME, "8.0.35", MysqlDSL.class)
                .orElseThrow();

        assertThat(mysqlDsl).isNotNull();

        assertThat(mysqlDsl.select("name")).isNotNull();
        assertThat(mysqlDsl.insertInto("users")).isNotNull();

        assertThat(mysqlDsl.groupConcat("names", ",")).isNotNull();
    }

    @Test
    void shouldHaveMySQLPreparedStatementSpecFactoryConfigured() throws SQLException {
        DSLRegistry registry = DSLRegistry.createWithServiceLoader();

        MysqlDSL dsl = registry.dslFor(MysqlDialectPlugin.DIALECT_NAME, "8.0.35", MysqlDSL.class)
                .orElseThrow();

        // Verify the specFactory is not null and properly configured
        assertThat(dsl.getSpecFactory()).isNotNull();

        // Build a simple query to verify specFactory works
        Connection connection = mock(Connection.class);
        PreparedStatement ps = mock(PreparedStatement.class);
        ArgumentCaptor<String> sqlCaptor = ArgumentCaptor.forClass(String.class);
        when(connection.prepareStatement(sqlCaptor.capture())).thenReturn(ps);

        dsl.select("name", "email").from("users").build(connection);

        // MySQL uses backticks for identifiers
        assertThat(sqlCaptor.getValue()).contains("`name`");
        assertThat(sqlCaptor.getValue()).contains("`email`");
        assertThat(sqlCaptor.getValue()).contains("`users`");
    }

    @Test
    void shouldRenderTruncateWithMySqlEscaping() throws SQLException {
        DSLRegistry registry = DSLRegistry.createWithServiceLoader();

        MysqlDSL dsl = registry.dslFor(MysqlDialectPlugin.DIALECT_NAME, "8.0.35", MysqlDSL.class)
                .orElseThrow();

        Connection connection = mock(Connection.class);
        PreparedStatement ps = mock(PreparedStatement.class);
        ArgumentCaptor<String> sqlCaptor = ArgumentCaptor.forClass(String.class);
        when(connection.prepareStatement(sqlCaptor.capture())).thenReturn(ps);

        dsl.truncateTable("users").build(connection);

        assertThat(sqlCaptor.getValue()).isEqualTo("TRUNCATE TABLE `users`");
    }

    @Test
    void fullJoin_shouldBeRefused() throws SQLException {
        final DSL dsl = DSLRegistry.createWithServiceLoader()
                .dslFor(MysqlDialectPlugin.DIALECT_NAME, "8.0.35")
                .orElseThrow();
        final SelectBuilder selectBuilder =
                dsl.selectAll().from("users").fullJoin("roles").on("users", "role_id", "roles", "id");
        final Connection connection = new SqlCaptureHelper().getConnection();

        assertThatThrownBy(() -> selectBuilder.build(connection)).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void merge_shouldBeRefused() throws SQLException {
        final DSL dsl = DSLRegistry.createWithServiceLoader()
                .dslFor(MysqlDialectPlugin.DIALECT_NAME, "8.0.35")
                .orElseThrow();
        final MergeBuilder.WhenNotMatchedInsertBuilder mergeBuilder = dsl.mergeInto("users")
                .using("users_updates", "src")
                .on("users", "id", "src", "id")
                .whenNotMatched()
                .set("id", ColumnReference.of("src", "id"));
        final Connection connection = new SqlCaptureHelper().getConnection();

        assertThatThrownBy(() -> mergeBuilder.build(connection)).isInstanceOf(UnsupportedOperationException.class);
    }
}
