package ch.lazymaple.f4j.sql.plugin;

import ch.lazymaple.f4j.sql.dsl.DSL;
import ch.lazymaple.f4j.sql.hook.BuildHookFactory;
import ch.lazymaple.f4j.sql.plugin.standard.StandardSQLDialectPlugin;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpecFactory;

/**
 * Test utility factory for creating Standard SQL renderers.
 * <p>
 * Provides convenient access to Standard SQL renderers for tests without boilerplate.
 * This class is specific to the Standard SQL plugin module and uses the plugin's constants.
 *
 * @since 1.0
 */
public final class StandardSqlUtil {

    private static final SqlDialectPluginRegistry REGISTRY = SqlDialectPluginRegistry.createWithServiceLoader();

    private StandardSqlUtil() {
        // Utility class - prevent instantiation
    }

    /**
     * Creates a complete {@link PreparedStatementSpecFactory} (SQL + PreparedStatement) for Standard SQL:2008.
     *
     * @return PreparedStatementSpecFactory configured for Standard SQL:2008
     * @throws IllegalArgumentException if the StandardSQL plugin is not available
     */
    public static PreparedStatementSpecFactory preparedStatementSpecFactory() {
        return new SqlDialectResolver(REGISTRY, BuildHookFactory.nullObject())
                .resolve(StandardSQLDialectPlugin.DIALECT_NAME, StandardSQLDialectPlugin.DIALECT_VERSION)
                .map(DSL::getSpecFactory)
                .orElseThrow();
    }

    /**
     * Creates a {@link DSL} instance configured for Standard SQL:2008.
     *
     * @return DSL instance configured for Standard SQL:2008
     * @throws IllegalStateException if the StandardSQL plugin is not available
     */
    public static DSL dsl() {
        return new DSL(preparedStatementSpecFactory());
    }
}
