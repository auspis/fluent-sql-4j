package ch.lazymaple.f4j.sql.postgresql;

import ch.lazymaple.f4j.sql.dsl.DSL;
import ch.lazymaple.f4j.sql.hook.BuildHookFactory;
import ch.lazymaple.f4j.sql.plugin.SqlDialectPluginRegistry;
import ch.lazymaple.f4j.sql.plugin.SqlDialectResolver;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpecFactory;

/**
 * Test utility factory for creating PostgreSQL AstToPreparedStatementSpecVisitor instances.
 * <p>
 * Provides convenient access to PostgreSQL AST visitors for tests without boilerplate.
 * This class is specific to the PostgreSQL plugin module and uses the plugin's constants.
 *
 * @since 1.0
 */
public final class PostgreSqlAstToPreparedStatementSpecVisitorFactory {

    private static final SqlDialectPluginRegistry REGISTRY = SqlDialectPluginRegistry.createWithServiceLoader();

    private PostgreSqlAstToPreparedStatementSpecVisitorFactory() {
        // Utility class - prevent instantiation
    }

    /**
     * Creates a {@link AstToPreparedStatementSpecVisitor} for PostgreSQL 15.x dialect.
     *
     * @return AstToPreparedStatementSpecVisitor configured for PostgreSQL 15.x
     * @throws IllegalStateException if the PostgreSQL plugin is not available
     */
    public static AstToPreparedStatementSpecVisitor create() {
        return new SqlDialectResolver(REGISTRY, BuildHookFactory.nullObject())
                .resolve(PostgreSqlDialectPlugin.DIALECT_NAME, PostgreSqlDialectPlugin.DIALECT_VERSION)
                .map(DSL::getSpecFactory)
                .orElseThrow()
                .astVisitor();
    }

    /**
     * Creates a complete {@link PreparedStatementSpecFactory} (SQL + PreparedStatement) for PostgreSQL.
     *
     * @return PreparedStatementSpecFactory configured for PostgreSQL 15.x
     * @throws IllegalArgumentException if the PostgreSQL plugin is not available
     */
    public static PreparedStatementSpecFactory dialectRendererPostgreSql() {
        return new SqlDialectResolver(REGISTRY, BuildHookFactory.nullObject())
                .resolve(PostgreSqlDialectPlugin.DIALECT_NAME, PostgreSqlDialectPlugin.DIALECT_VERSION)
                .map(DSL::getSpecFactory)
                .orElseThrow();
    }

    /**
     * Creates a {@link DSL} instance configured for PostgreSQL 15.x.
     *
     * @return DSL instance configured for PostgreSQL 15.x
     * @throws IllegalStateException if the PostgreSQL plugin is not available
     */
    public static DSL dslPostgreSql() {
        return new DSL(dialectRendererPostgreSql());
    }
}
