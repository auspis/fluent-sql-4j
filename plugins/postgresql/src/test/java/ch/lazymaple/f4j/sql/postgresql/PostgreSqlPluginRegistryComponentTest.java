package ch.lazymaple.f4j.sql.postgresql;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ch.lazymaple.f4j.sql.Result;
import ch.lazymaple.f4j.sql.dsl.DSL;
import ch.lazymaple.f4j.sql.hook.BuildHookFactory;
import ch.lazymaple.f4j.sql.plugin.SqlDialectPlugin;
import ch.lazymaple.f4j.sql.plugin.SqlDialectPluginRegistry;
import ch.lazymaple.f4j.sql.plugin.SqlDialectResolver;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpecFactory;
import ch.lazymaple.f4j.sql.testsupport.annotation.ComponentTest;

/**
 * Component tests for PostgreSqlDialectPlugin with SqlDialectRegistry.
 * <p>
 * These tests verify that the plugin integrates correctly with the registry,
 * is discoverable via ServiceLoader.
 */
@ComponentTest
class PostgreSqlPluginRegistryComponentTest {

    private SqlDialectPluginRegistry pluginRegistry;

    private Result<PreparedStatementSpecFactory> resolveSpecFactory(
            SqlDialectPluginRegistry registry, String dialect, String version) {
        return new SqlDialectResolver(registry, BuildHookFactory.nullObject())
                .resolve(dialect, version)
                .map(DSL::getSpecFactory);
    }

    private Result<PreparedStatementSpecFactory> resolveSpecFactory(SqlDialectPluginRegistry registry, String dialect) {
        return resolveSpecFactory(registry, dialect, null);
    }

    @BeforeEach
    void setUp() {
        pluginRegistry = SqlDialectPluginRegistry.createWithServiceLoader();
    }

    @Test
    void registration() {
        assertThat(pluginRegistry.isEmpty()).isFalse();
        assertThat(pluginRegistry.isSupported(PostgreSqlDialectPlugin.DIALECT_NAME))
                .isTrue();
        assertThat(pluginRegistry.isSupported("postgresql")).isTrue(); // case-insensitive
        assertThat(pluginRegistry.isSupported("POSTGRESQL")).isTrue();
    }

    @Test
    void shouldBeIntegratedWithMultiplePlugins() {
        assertThat(pluginRegistry.size()).isGreaterThanOrEqualTo(2);

        assertThat(pluginRegistry.getSupportedDialects()).contains("postgresql");
    }

    @Test
    void shouldWorkWithRegistryManualRegistration() {
        SqlDialectPluginRegistry emptyRegistry = SqlDialectPluginRegistry.empty();
        assertThat(emptyRegistry.isSupported(PostgreSqlDialectPlugin.DIALECT_NAME))
                .isFalse();

        SqlDialectPlugin plugin = PostgreSqlDialectPlugin.instance();
        SqlDialectPluginRegistry newRegistry = emptyRegistry.register(plugin);

        assertThat(newRegistry.isSupported(PostgreSqlDialectPlugin.DIALECT_NAME))
                .isTrue();
        Result<PreparedStatementSpecFactory> result =
                resolveSpecFactory(newRegistry, PostgreSqlDialectPlugin.DIALECT_NAME, "15.2.0");
        assertThat(result).isInstanceOf(Result.Success.class);
    }

    @Test
    void getSpecFactory() {
        Result<PreparedStatementSpecFactory> result =
                resolveSpecFactory(pluginRegistry, PostgreSqlDialectPlugin.DIALECT_NAME, "15.2.0");

        assertThat(result).isInstanceOf(Result.Success.class);
        PreparedStatementSpecFactory specFactory = result.orElseThrow();
        assertThat(specFactory).isNotNull();
    }

    @Test
    void versionMatching() {
        // Should match PostgreSQL 15.x versions (using ^15.0.0 range)
        Result<PreparedStatementSpecFactory> version1500 =
                resolveSpecFactory(pluginRegistry, PostgreSqlDialectPlugin.DIALECT_NAME, "15.0.0");
        assertThat(version1500).isInstanceOf(Result.Success.class);

        Result<PreparedStatementSpecFactory> version1520 =
                resolveSpecFactory(pluginRegistry, PostgreSqlDialectPlugin.DIALECT_NAME, "15.2.0");
        assertThat(version1520).isInstanceOf(Result.Success.class);

        Result<PreparedStatementSpecFactory> version1590 =
                resolveSpecFactory(pluginRegistry, PostgreSqlDialectPlugin.DIALECT_NAME, "15.9.0");
        assertThat(version1590).isInstanceOf(Result.Success.class);

        // Should NOT match PostgreSQL 14 or 16
        Result<PreparedStatementSpecFactory> version1400 =
                resolveSpecFactory(pluginRegistry, PostgreSqlDialectPlugin.DIALECT_NAME, "14.10.0");
        assertThat(version1400).isInstanceOf(Result.Failure.class);

        Result<PreparedStatementSpecFactory> version1600 =
                resolveSpecFactory(pluginRegistry, PostgreSqlDialectPlugin.DIALECT_NAME, "16.0.0");
        assertThat(version1600).isInstanceOf(Result.Failure.class);
    }

    @Test
    void getSpecFactoryWithoutVersion() {
        // When version is not specified, should return available plugin
        Result<PreparedStatementSpecFactory> result =
                resolveSpecFactory(pluginRegistry, PostgreSqlDialectPlugin.DIALECT_NAME);

        assertThat(result).isInstanceOf(Result.Success.class);
        assertThat(result.orElseThrow()).isNotNull();
    }
}
