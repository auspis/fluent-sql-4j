package ch.lazymaple.f4j.sql.mysql;

import ch.lazymaple.f4j.sql.dsl.DSL;
import ch.lazymaple.f4j.sql.hook.BuildHookFactory;
import ch.lazymaple.f4j.sql.plugin.SqlDialectPluginRegistry;
import ch.lazymaple.f4j.sql.plugin.SqlDialectResolver;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpecFactory;

/**
 * Test utility factory for creating MySQL AstToPreparedStatementSpecVisitor instances.
 * <p>
 * Provides convenient access to MySQL AST visitors for tests without boilerplate.
 * This class is specific to the MySQL plugin module and uses the plugin's constants.
 *
 * @since 1.0
 */
public final class MysqlAstToPreparedStatementSpecVisitorFactory {

    private static final SqlDialectPluginRegistry REGISTRY = SqlDialectPluginRegistry.createWithServiceLoader();

    private MysqlAstToPreparedStatementSpecVisitorFactory() {
        // Utility class - prevent instantiation
    }

    /**
     * Creates a {@link AstToPreparedStatementSpecVisitor} for MySQL 8.x dialect.
     *
     * @return AstToPreparedStatementSpecVisitor configured for MySQL 8.x
     * @throws IllegalStateException if the MySQL plugin is not available
     */
    public static AstToPreparedStatementSpecVisitor create() {
        return new SqlDialectResolver(REGISTRY, BuildHookFactory.nullObject())
                .resolve(MysqlDialectPlugin.DIALECT_NAME, MysqlDialectPlugin.DIALECT_VERSION)
                .map(DSL::getSpecFactory)
                .orElseThrow()
                .astVisitor();
    }

    /**
     * Creates a complete {@link PreparedStatementSpecFactory} (PreparedStatement) for MySQL.
     *
     * @return PreparedStatementSpecFactory configured for MySQL 8.x
     * @throws IllegalArgumentException if the MySQL plugin is not available
     */
    public static PreparedStatementSpecFactory preparedStatementSpecFactory() {
        return new SqlDialectResolver(REGISTRY, BuildHookFactory.nullObject())
                .resolve(MysqlDialectPlugin.DIALECT_NAME, MysqlDialectPlugin.DIALECT_VERSION)
                .map(DSL::getSpecFactory)
                .orElseThrow();
    }
}
