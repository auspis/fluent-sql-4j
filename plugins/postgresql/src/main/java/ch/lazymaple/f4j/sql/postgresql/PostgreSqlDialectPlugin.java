package ch.lazymaple.f4j.sql.postgresql;

import ch.lazymaple.f4j.sql.dsl.DSL;
import ch.lazymaple.f4j.sql.hook.BuildHookFactory;
import ch.lazymaple.f4j.sql.plugin.SqlDialectPlugin;
import ch.lazymaple.f4j.sql.postgresql.render.PostgreSqlCustomFunctionCallPsStrategy;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.IdentifierQuoting;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpecFactory;
import ch.lazymaple.f4j.sql.render.StringQuoting;

/**
 * Built-in plugin for the PostgreSQL dialect.
 * <p>
 * This plugin provides support for rendering SQL statements according to PostgreSQL syntax
 * and semantics. It leverages PostgreSQL-specific rendering strategies for features such as
 * string aggregation, array functions, JSON operations, and date/time manipulation.
 * <p>
 * <b>What is PostgreSQL?</b>
 * <p>
 * PostgreSQL is a powerful, open-source object-relational database system with a strong
 * reputation for reliability, feature robustness, and performance. This plugin implements
 * PostgreSQL-specific SQL syntax and features, including:
 * <ul>
 *   <li>STRING_AGG() function for string aggregation with ordering</li>
 *   <li>ARRAY_AGG() for array aggregation</li>
 *   <li>JSONB_AGG() for JSON aggregation</li>
 *   <li>TO_CHAR() for date/time formatting</li>
 *   <li>DATE_TRUNC() for date truncation</li>
 *   <li>AGE() for interval calculation</li>
 * </ul>
 * <p>
 * <b>PostgreSQL Version Compatibility:</b>
 * <p>
 * This plugin works with PostgreSQL 17 and later. The README of the plugin lists the versions on which it is
 * tested.
 * <p>
 * <b>Design Characteristics:</b>
 * <ul>
 *   <li><b>Immutable</b>: This class is a singleton with no mutable state</li>
 *   <li><b>Thread-safe</b>: Can be safely used from multiple threads</li>
 *   <li><b>Stateless</b>: Rendering logic lives in the {@link PreparedStatementSpecFactory} strategies</li>
 * </ul>
 * <p>
 * <b>Usage Example:</b>
 * <pre>{@code
 * // Automatically discovered via ServiceLoader
 * SqlDialectPluginRegistry registry = SqlDialectPluginRegistry.createWithServiceLoader();
 * SqlDialectResolver resolver = new SqlDialectResolver(registry, new ServiceLoaderBuildHookFactory());
 * Result<PreparedStatementSpecFactory> result =
 *     resolver.resolve("postgresql", "17.5").map(DSL::getSpecFactory);
 *
 * // Or created directly
 * SqlDialectPlugin plugin = PostgreSqlDialectPlugin.instance();
 * PreparedStatementSpecFactory specFactory =
 *     plugin.createDSL(new ServiceLoaderBuildHookFactory()).getSpecFactory();
 * }</pre>
 * <p>
 * <b>ServiceLoader Discovery:</b>
 * <p>
 * This plugin is automatically discovered through Java's {@link java.util.ServiceLoader}
 * mechanism via {@link PostgreSqlDialectPluginProvider}. The provider is registered in
 * {@code META-INF/services}.
 *
 * @see SqlDialectPlugin
 * @see PostgreSqlDialectPluginProvider
 * @since 1.0
 */
public final class PostgreSqlDialectPlugin {

    /**
     * The canonical name for the PostgreSQL dialect.
     * <p>
     * This name is used for plugin registration and lookup in the {@link ch.lazymaple.f4j.sql.plugin.SqlDialectPluginRegistry}.
     * The registry performs case-insensitive matching, so "PostgreSQL", "postgresql", and "POSTGRESQL"
     * will all match this dialect.
     */
    public static final String DIALECT_NAME = "PostgreSQL";

    /**
     * The versions of PostgreSQL that this plugin supports, as a range: 17 and later.
     */
    public static final String DIALECT_VERSION = ">=17.0.0";

    private static final SqlDialectPlugin INSTANCE =
            new SqlDialectPlugin(DIALECT_NAME, DIALECT_VERSION, PostgreSqlDialectPlugin::dsl);

    /**
     * Private constructor to prevent instantiation.
     * <p>
     * This class follows the singleton pattern. Use {@link #instance()} to obtain
     * the plugin instance.
     */
    private PostgreSqlDialectPlugin() {
        // Utility class - prevent instantiation
    }

    /**
     * Creates the PostgreSQL-specific {@link PreparedStatementSpecFactory}.
     * <p>
     * The factory wires PostgreSQL rendering strategies into the {@link AstToPreparedStatementSpecVisitor}, including:
     * <ul>
     *   <li>STRING_AGG for string aggregation</li>
     *   <li>ARRAY_AGG for array aggregation</li>
     *   <li>JSONB_AGG for JSON aggregation</li>
     *   <li>TO_CHAR for date formatting</li>
     *   <li>DATE_TRUNC for date truncation</li>
     *   <li>AGE for interval calculation</li>
     * </ul>
     *
     * @return a new {@link PreparedStatementSpecFactory} instance configured for PostgreSQL, never {@code null}
     */
    private static PreparedStatementSpecFactory createPreparedStatementSpecFactory(BuildHookFactory hookFactory) {
        AstToPreparedStatementSpecVisitor astToPsSpecVisitor = AstToPreparedStatementSpecVisitor.builder()
                .identifierQuoting(IdentifierQuoting.standard())
                .stringQuoting(StringQuoting.ESCAPE_STRING)
                .customFunctionCallStrategy(new PostgreSqlCustomFunctionCallPsStrategy())
                .build();

        return new PreparedStatementSpecFactory(astToPsSpecVisitor, hookFactory);
    }

    /**
     * Creates a PostgreSQL-specific DSL instance.
     * <p>
     * Returns a {@link PostgreSqlDSL} instance configured with
     * the PostgreSQL PreparedStatement spec factory. This DSL provides PostgreSQL-specific custom functions like
     * {@code STRING_AGG}, {@code ARRAY_AGG}, {@code JSONB_AGG}, {@code TO_CHAR}, etc.
     * <p>
     * <b>Example usage:</b>
     * <pre>{@code
     * PostgreSqlDSL dsl =
     *     (PostgreSqlDSL) PostgreSqlDialectPlugin.instance().createDSL(new ServiceLoaderBuildHookFactory());
     * PreparedStatement ps = dsl.select(
     *     dsl.stringAgg("name")
     *         .separator(", ")
     *         .orderBy("name")
     *         .build()
     *         .as("names")
     * ).from("users").build(connection);
     * }</pre>
     *
     * @return a new {@link PostgreSqlDSL} instance configured for PostgreSQL, never {@code null}
     */
    private static DSL dsl(BuildHookFactory hookFactory) {
        return new PostgreSqlDSL(createPreparedStatementSpecFactory(hookFactory));
    }

    /**
     * Returns the singleton instance of the PostgreSQL dialect plugin.
     * <p>
     * This method is thread-safe and always returns the same instance. The plugin
     * is immutable and can be safely shared across threads.
     * <p>
     * <b>Example usage:</b>
     * <pre>{@code
     * SqlDialectPlugin plugin = PostgreSqlDialectPlugin.instance();
     * PreparedStatementSpecFactory specFactory =
     *     plugin.createDSL(new ServiceLoaderBuildHookFactory()).getSpecFactory();
     * }</pre>
     *
     * @return the singleton PostgreSQL dialect plugin instance, never {@code null}
     */
    public static SqlDialectPlugin instance() {
        return INSTANCE;
    }
}
