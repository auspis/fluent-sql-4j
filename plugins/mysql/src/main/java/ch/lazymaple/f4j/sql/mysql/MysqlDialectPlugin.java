package ch.lazymaple.f4j.sql.mysql;

import ch.lazymaple.f4j.sql.dsl.DSL;
import ch.lazymaple.f4j.sql.hook.BuildHookFactory;
import ch.lazymaple.f4j.sql.mysql.render.MySqlFetchPsStrategy;
import ch.lazymaple.f4j.sql.mysql.render.MySqlMergeStatementPsStrategy;
import ch.lazymaple.f4j.sql.mysql.render.MysqlCastPsStrategy;
import ch.lazymaple.f4j.sql.mysql.render.MysqlCurrentDatePsStrategy;
import ch.lazymaple.f4j.sql.mysql.render.MysqlCurrentDateTimePsStrategy;
import ch.lazymaple.f4j.sql.mysql.render.MysqlCustomFunctionCallPsStrategy;
import ch.lazymaple.f4j.sql.mysql.render.MysqlDateArithmeticRenderStrategy;
import ch.lazymaple.f4j.sql.mysql.render.MysqlDefaultValuesPsStrategy;
import ch.lazymaple.f4j.sql.mysql.render.MysqlInsertSourcePsStrategy;
import ch.lazymaple.f4j.sql.mysql.render.MysqlInsertStatementPsStrategy;
import ch.lazymaple.f4j.sql.mysql.render.MysqlIntervalPsStrategy;
import ch.lazymaple.f4j.sql.mysql.render.MysqlJsonExistsPsStrategy;
import ch.lazymaple.f4j.sql.mysql.render.MysqlJsonQueryPsStrategy;
import ch.lazymaple.f4j.sql.mysql.render.MysqlJsonValuePsStrategy;
import ch.lazymaple.f4j.sql.mysql.render.MysqlOnJoinPsStrategy;
import ch.lazymaple.f4j.sql.mysql.render.MysqlTableDefinitionPsStrategy;
import ch.lazymaple.f4j.sql.plugin.SqlDialectPlugin;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.IdentifierQuoting;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpecFactory;
import ch.lazymaple.f4j.sql.render.StringQuoting;

/**
 * Built-in plugin for the MySQL dialect.
 * <p>
 * This plugin provides support for rendering SQL statements according to MySQL syntax
 * and semantics. It leverages MySQL-specific rendering strategies for features such as
 * identifier escaping, pagination, date/time functions, and string operations.
 * <p>
 * <b>What is MySQL?</b>
 * <p>
 * MySQL is an open-source relational database management system (RDBMS) that is widely
 * used in web applications and enterprise systems. This plugin implements MySQL-specific
 * SQL syntax and features, including:
 * <ul>
 *   <li>Backtick identifier escaping (`identifier`) instead of double quotes</li>
 *   <li>LIMIT/OFFSET syntax for pagination</li>
 *   <li>CONCAT() function for string concatenation</li>
 *   <li>DATE_ADD/DATE_SUB for date arithmetic</li>
 *   <li>NOW() and CURDATE() functions for current timestamp and date</li>
 *   <li>LENGTH() function for string/data length operations</li>
 * </ul>
 * <p>
 * <b>MySQL Version Compatibility:</b>
 * <p>
 * This plugin works with MySQL 8.0 and later. The README of the plugin lists the versions on which it is tested.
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
 *     resolver.resolve("mysql", "8.0.35").map(DSL::getSpecFactory);
 *
 * // Or created directly
 * SqlDialectPlugin plugin = MysqlDialectPlugin.instance();
 * PreparedStatementSpecFactory specFactory =
 *     plugin.createDSL(new ServiceLoaderBuildHookFactory()).getSpecFactory();
 * }</pre>
 * <p>
 * <b>MySQL-Specific Features Implemented:</b>
 * <ul>
 *   <li><b>Identifier Escaping:</b> Uses backticks (`table`.`column`) instead of
 *       standard SQL double quotes</li>
 *   <li><b>Pagination:</b> Uses LIMIT n OFFSET m syntax instead of standard SQL
 *       OFFSET n ROWS FETCH NEXT m ROWS ONLY</li>
 *   <li><b>Current Date:</b> Uses CURDATE() instead of CURRENT_DATE</li>
 *   <li><b>Current Timestamp:</b> Uses NOW() instead of CURRENT_TIMESTAMP</li>
 *   <li><b>Date Arithmetic:</b> Uses DATE_ADD() and DATE_SUB() functions instead of
 *       standard SQL date arithmetic operators</li>
 *   <li><b>String Concatenation:</b> Uses CONCAT() function instead of the || operator</li>
 *   <li><b>Data Length:</b> Uses LENGTH() function for measuring string/data length</li>
 * </ul>
 * <p>
 * <b>Limitations and Notes:</b>
 * <ul>
 *   <li>EXCEPT clause: Only supported in MySQL 8.0.31 and later</li>
 *   <li>Window functions: Fully supported in MySQL 8.0+</li>
 *   <li>CTEs (WITH clause): Fully supported in MySQL 8.0+</li>
 * </ul>
 * <p>
 * <b>ServiceLoader Discovery:</b>
 * <p>
 * This plugin is automatically discovered through Java's {@link java.util.ServiceLoader}
 * mechanism via {@link MysqlDialectPluginProvider}. The provider is registered in
 * {@code META-INF/services}.
 *
 * @see SqlDialectPlugin
 * @see MysqlDialectPluginProvider
 * @see <a href="https://dev.mysql.com/doc/">MySQL Documentation</a>
 * @see <a href="https://dev.mysql.com/doc/refman/8.0/en/">MySQL 8.0 Reference Manual</a>
 * @since 1.0
 */
public final class MysqlDialectPlugin {

    /**
     * The canonical name for the MySQL dialect.
     * <p>
     * This name is used for plugin registration and lookup in the {@link ch.lazymaple.f4j.sql.plugin.SqlDialectPluginRegistry}.
     * The registry performs case-insensitive matching, so "MySQL", "mysql", and "MYSQL"
     * will all match this dialect.
     */
    public static final String DIALECT_NAME = "MySQL";

    /**
     * The versions of MySQL that this plugin supports, as a range: 8.0 and later.
     */
    public static final String DIALECT_VERSION = ">=8.0.0";

    private static final SqlDialectPlugin INSTANCE =
            new SqlDialectPlugin(DIALECT_NAME, DIALECT_VERSION, MysqlDialectPlugin::createDSL);

    /**
     * Private constructor to prevent instantiation.
     * <p>
     * This class follows the singleton pattern. Use {@link #instance()} to obtain
     * the plugin instance.
     */
    private MysqlDialectPlugin() {
        // Utility class - prevent instantiation
    }

    /**
     * Creates the MySQL-specific {@link PreparedStatementSpecFactory}.
     * <p>
     * The factory wires MySQL rendering strategies into the {@link AstToPreparedStatementSpecVisitor},
     * including:
     * <ul>
     *   <li>Backtick identifier escaping</li>
     *   <li>LIMIT/OFFSET pagination syntax</li>
     *   <li>CURDATE() for current date</li>
     *   <li>NOW() for current timestamp</li>
     *   <li>DATE_ADD/DATE_SUB for date arithmetic</li>
     * </ul>
     *
     * @return a new {@link PreparedStatementSpecFactory} instance configured for MySQL, never {@code null}
     */
    private static PreparedStatementSpecFactory createPreparedStatementSpecFactory(BuildHookFactory hookFactory) {
        AstToPreparedStatementSpecVisitor astToPsSpecVisitor = AstToPreparedStatementSpecVisitor.builder()
                .identifierQuoting(new IdentifierQuoting('`', '`'))
                .stringQuoting(StringQuoting.BACKSLASH_ESCAPE)
                .castStrategy(new MysqlCastPsStrategy())
                .currentDateStrategy(new MysqlCurrentDatePsStrategy())
                .currentDateTimeStrategy(new MysqlCurrentDateTimePsStrategy())
                .intervalStrategy(new MysqlIntervalPsStrategy())
                .dateArithmeticStrategy(new MysqlDateArithmeticRenderStrategy())
                .customFunctionCallStrategy(new MysqlCustomFunctionCallPsStrategy())
                .paginationStrategy(new MySqlFetchPsStrategy())
                .jsonExistsStrategy(new MysqlJsonExistsPsStrategy())
                .jsonValueStrategy(new MysqlJsonValuePsStrategy())
                .jsonQueryStrategy(new MysqlJsonQueryPsStrategy())
                .onJoinStrategy(new MysqlOnJoinPsStrategy())
                .defaultValuesStrategy(new MysqlDefaultValuesPsStrategy())
                .tableDefinitionStrategy(new MysqlTableDefinitionPsStrategy())
                .insertStatementStrategy(new MysqlInsertStatementPsStrategy())
                .insertSourceStrategy(new MysqlInsertSourcePsStrategy())
                .mergeStatementStrategy(new MySqlMergeStatementPsStrategy())
                .build();

        return new PreparedStatementSpecFactory(astToPsSpecVisitor, hookFactory);
    }

    /**
     * Creates a MySQL-specific DSL instance.
     * <p>
     * Returns a {@link MysqlDSL} instance configured with
     * the MySQL PreparedStatement spec factory. This DSL provides MySQL-specific custom functions like
     * {@code GROUP_CONCAT}, {@code IF}, {@code DATE_FORMAT}, {@code NOW()}, etc.
     * <p>
     * <b>Example usage:</b>
     * <pre>{@code
     * MysqlDSL dsl =
     *     (MysqlDSL) MysqlDialectPlugin.instance().createDSL(new ServiceLoaderBuildHookFactory());
     * PreparedStatement ps = dsl.select(
     *     dsl.groupConcat("name", ", ").as("names")
     * ).from("users").build(connection);
     * }</pre>
     *
     * @return a new {@link ch.lazymaple.f4j.sql.mysql.MysqlDSL} instance configured for MySQL, never {@code null}
     */
    private static DSL createDSL(BuildHookFactory hookFactory) {
        return new MysqlDSL(createPreparedStatementSpecFactory(hookFactory));
    }

    /**
     * Returns the singleton instance of the MySQL dialect plugin.
     * <p>
     * This method is thread-safe and always returns the same instance. The plugin
     * is immutable and can be safely shared across threads.
     * <p>
     * <b>Example usage:</b>
     * <pre>{@code
     * SqlDialectPlugin plugin = MysqlDialectPlugin.instance();
     * PreparedStatementSpecFactory specFactory =
     *     plugin.createDSL(new ServiceLoaderBuildHookFactory()).getSpecFactory();
     * }</pre>
     *
     * @return the singleton MySQL dialect plugin instance, never {@code null}
     */
    public static SqlDialectPlugin instance() {
        return INSTANCE;
    }
}
