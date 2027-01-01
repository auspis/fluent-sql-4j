package ch.lazymaple.f4j.sql.postgresql;

import static org.assertj.core.api.Assertions.assertThat;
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
import ch.lazymaple.f4j.sql.dsl.DSL;
import ch.lazymaple.f4j.sql.dsl.DSLRegistry;
import ch.lazymaple.f4j.sql.testsupport.annotation.ComponentTest;

/**
 * Component test verifying that PostgreSqlDSL is correctly integrated
 * into the plugin system and can be retrieved via DSLRegistry.
 */
@ComponentTest
class PostgreSqlDSLComponentTest {

    @Test
    void shouldRetrievePostgreSQLDSLFromRegistry() {
        DSLRegistry registry = DSLRegistry.createWithServiceLoader();

        DSL dsl = registry.dslFor(PostgreSqlDialectPlugin.DIALECT_NAME, "17.5").orElseThrow();

        // Verify we got PostgreSqlDSL, not base DSL
        assertThat(dsl).isInstanceOf(PostgreSqlDSL.class);
    }

    @ParameterizedTest
    @ValueSource(strings = {"17.12", "17.5 (Debian 17.5-1.pgdg13+1)", "18.0", "19.0"})
    void dslFor_shouldFindTheVersionsThatPostgreSQLReports(String version) {
        final DSLRegistry registry = DSLRegistry.createWithServiceLoader();

        final Result<DSL> result = registry.dslFor(PostgreSqlDialectPlugin.DIALECT_NAME, version);

        assertThat(result.orElseThrow()).isInstanceOf(PostgreSqlDSL.class);
    }

    @Test
    void dslFor_shouldRefuseAnOlderVersion() {
        final DSLRegistry registry = DSLRegistry.createWithServiceLoader();

        final Result<DSL> result = registry.dslFor(PostgreSqlDialectPlugin.DIALECT_NAME, "16.9");

        assertThat(result.isFailure()).isTrue();
    }

    @Test
    void postgreSqlDslHasStandardAndCustomMethodsToo() {
        DSLRegistry registry = DSLRegistry.createWithServiceLoader();
        PostgreSqlDSL postgresDsl = registry.dslFor(PostgreSqlDialectPlugin.DIALECT_NAME, "17.5", PostgreSqlDSL.class)
                .orElseThrow();

        assertThat(postgresDsl).isNotNull();

        assertThat(postgresDsl.select("name")).isNotNull();
        assertThat(postgresDsl.insertInto("users")).isNotNull();

        assertThat(postgresDsl.stringAgg("name")).isNotNull();
        assertThat(postgresDsl.arrayAgg("tags")).isNotNull();
    }

    @Test
    void shouldHavePostgreSQLRendererConfigured() throws SQLException {
        DSLRegistry registry = DSLRegistry.createWithServiceLoader();

        PostgreSqlDSL dsl = registry.dslFor(PostgreSqlDialectPlugin.DIALECT_NAME, "17.5", PostgreSqlDSL.class)
                .orElseThrow();

        // Verify the specFactory is not null and properly configured
        assertThat(dsl.getSpecFactory()).isNotNull();

        // Build a simple query to verify specFactory works
        Connection connection = mock(Connection.class);
        PreparedStatement ps = mock(PreparedStatement.class);
        ArgumentCaptor<String> sqlCaptor = ArgumentCaptor.forClass(String.class);
        when(connection.prepareStatement(sqlCaptor.capture())).thenReturn(ps);

        dsl.select("name", "email").from("users").build(connection);

        // PostgreSQL uses double quotes for identifiers
        assertThat(sqlCaptor.getValue()).contains("\"name\"");
        assertThat(sqlCaptor.getValue()).contains("\"email\"");
        assertThat(sqlCaptor.getValue()).contains("\"users\"");
    }
}
