package ch.lazymaple.f4j.sql.dsl;

import java.util.Objects;

import ch.lazymaple.f4j.sql.ast.query.Select;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpecFactory;

/**
 * Base DSL class for building SQL queries in a type-safe, fluent manner.
 * <p>
 * This class serves as the foundation for dialect-specific DSL implementations.
 * Subclasses can extend this class to add dialect-specific functionality, such as
 * custom SQL functions (e.g., MySQL's GROUP_CONCAT, IF, DATE_FORMAT).
 * <p>
 */
public class DSL {

    protected final PreparedStatementSpecFactory specFactory;

    /**
     * Creates a DSL instance configured for a specific SQL dialect.
     * <p>
     * This constructor is used by {@link DSLRegistry} to create dialect-specific
     * DSL instances. It can also be used directly when you have a {@link PreparedStatementSpecFactory}
     * and want to create a DSL instance without going through the registry.
     * <p>
     * <b>Example usage via DSLRegistry (recommended):</b>
     * <pre>{@code
     * DSLRegistry registry = DSLRegistry.createWithServiceLoader();
     * DSL dsl = registry.dslFor("mysql", "8.0.35").orElseThrow();
     * String sql = dsl.select("name").from("users").build();
     * }</pre>
     * <p>
     * <b>Example direct usage:</b>
     * <pre>{@code
     * PreparedStatementSpecFactory specFactory = ...; // obtain from SqlDialectPluginRegistry
     * DSL dsl = new DSL(specFactory);
     * String sql = dsl.select("name").from("users").build();
     * }</pre>
     *
     * @param specFactory the dialect PreparedStatementSpecFactory to use for this DSL instance
     * @throws NullPointerException if {@code specFactory} is {@code null}
     * @see DSLRegistry
     */
    public DSL(PreparedStatementSpecFactory specFactory) {
        this.specFactory = Objects.requireNonNull(specFactory, "PreparedStatementSpecFactory must not be null");
    }

    /**
     * Returns the spec factory used by this DSL instance.
     * <p>
     * This method provides access to the underlying {@link PreparedStatementSpecFactory} for
     * advanced use cases where direct access to the factory is needed.
     *
     * @return the spec factory, never {@code null}
     */
    public PreparedStatementSpecFactory getSpecFactory() {
        return specFactory;
    }

    public CreateTableBuilder<?, ?> createTable(String tableName) {
        return new StandardCreateTableBuilder(specFactory, tableName);
    }

    public CreateIndexBuilder createIndex(String indexName) {
        return new CreateIndexBuilder(specFactory, indexName);
    }

    public TruncateBuilder truncateTable(String tableName) {
        return new TruncateBuilder(specFactory, tableName);
    }

    public <SELF extends SelectProjectionBuilder<SELF>> SelectProjectionBuilder<SELF> select() {
        return new SelectProjectionBuilder<>(specFactory);
    }

    public FromBuilder select(String... columns) {
        return new FromBuilder(specFactory, columns);
    }

    public FromBuilder selectAll() {
        return new FromBuilder(specFactory, Select.of());
    }

    public InsertBuilder<?> insertInto(String tableName) {
        return new StandardInsertBuilder(specFactory, tableName);
    }

    public DeleteBuilder deleteFrom(String tableName) {
        return new DeleteBuilder(specFactory, tableName);
    }

    public UpdateBuilder update(String tableName) {
        return new UpdateBuilder(specFactory, tableName);
    }

    public MergeBuilder mergeInto(String targetTableName) {
        return new MergeBuilder(specFactory, targetTableName);
    }
}
