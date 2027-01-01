package ch.lazymaple.f4j.sql.dsl;

import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReferenceUtil;

/**
 * Builder for WHERE clause that supports both regular column conditions and JSON functions.
 * <p>
 * This builder provides a fluent API for constructing WHERE predicates, including:
 * <ul>
 *   <li>Regular column comparisons via {@link WhereConditionBuilder}</li>
 *   <li>JSON function predicates via {@link WhereJsonExistsBuilder} and {@link WhereJsonFunctionBuilder}</li>
 * </ul>
 * <p>
 * Example usage:
 * <pre>{@code
 * dsl.selectAll()
 *     .from("users")
 *     .where()
 *     .column("name").eq("John")
 *     .and()
 *     .jsonValue("info", "$.city").eq("Rome")
 *     .build();
 * }</pre>
 */
public class WhereBuilder<T extends SupportsWhere<T>> {

    private final T parent;
    private final LogicalCombinator combinator;

    WhereBuilder(T parent, LogicalCombinator combinator) {
        this.parent = parent;
        this.combinator = combinator;
    }

    /**
     * Start a condition on a regular column using the parent's table reference.
     * <p>
     * This method is suitable for single-table queries.
     *
     * @param column the column name (must not contain dot notation)
     * @return a condition builder for the column
     * @throws IllegalArgumentException if column is null, empty, or contains dot notation
     */
    public WhereConditionBuilder<T> column(String column) {
        ColumnReference colRef =
                ColumnReferenceUtil.createValidatedWithTrustedTable(parent.getTableReference(), column);
        return new WhereConditionBuilder<>(parent, colRef, combinator);
    }

    /**
     * Start a condition on a column with explicit table alias.
     * <p>
     * This method is suitable for multi-table queries (e.g., with JOINs) where you need to
     * reference columns from specific tables.
     * <p>
     * Example:
     * <pre>{@code
     * .where()
     * .column("u", "age").gt(18)
     * .and()
     * .column("o", "status").eq("COMPLETED")
     * }</pre>
     *
     * @param alias the table alias (must not contain dot notation)
     * @param column the column name (must not contain dot notation)
     * @return a condition builder for the column
     * @throws IllegalArgumentException if alias or column is null, empty, or contains dot notation
     */
    public WhereConditionBuilder<T> column(String alias, String column) {
        ColumnReference colRef = ColumnReferenceUtil.createValidated(alias, column);
        return new WhereConditionBuilder<>(parent, colRef, combinator);
    }

    /**
     * Start a JSON_EXISTS condition.
     * <p>
     * Example:
     * <pre>{@code
     * .where()
     * .jsonExists("info", "$.email").exists()
     * }</pre>
     *
     * @param column the column containing JSON data
     * @param path the JSON path expression
     * @return a JSON function builder
     */
    public WhereJsonExistsBuilder<T> jsonExists(String column, String path) {
        return jsonExists("", column, path);
    }

    /**
     * Start a JSON_EXISTS condition with table reference.
     *
     * @param table the table reference
     * @param column the column containing JSON data
     * @param path the JSON path expression
     * @return a JSON function builder
     */
    public WhereJsonExistsBuilder<T> jsonExists(String table, String column, String path) {
        return new WhereJsonExistsBuilder<>(parent, jsonDocument(table, column), path, combinator);
    }

    /**
     * Start a JSON_VALUE condition.
     * <p>
     * Example:
     * <pre>{@code
     * .where()
     * .jsonValue("info", "$.city").eq("Rome")
     * }</pre>
     *
     * @param column the column containing JSON data
     * @param path the JSON path expression
     * @return a JSON function builder
     */
    public WhereJsonFunctionBuilder<T> jsonValue(String column, String path) {
        return jsonValue("", column, path);
    }

    /**
     * Start a JSON_VALUE condition with table reference.
     *
     * @param table the table reference
     * @param column the column containing JSON data
     * @param path the JSON path expression
     * @return a JSON function builder
     */
    public WhereJsonFunctionBuilder<T> jsonValue(String table, String column, String path) {
        return new WhereJsonFunctionBuilder<>(
                parent, jsonDocument(table, column), path, WhereJsonFunctionBuilder.JsonFunctionType.VALUE, combinator);
    }

    /**
     * Start a JSON_QUERY condition.
     * <p>
     * Example:
     * <pre>{@code
     * .where()
     * .jsonQuery("info", "$.tags").isNotNull()
     * }</pre>
     *
     * @param column the column containing JSON data
     * @param path the JSON path expression
     * @return a JSON function builder
     */
    public WhereJsonFunctionBuilder<T> jsonQuery(String column, String path) {
        return jsonQuery("", column, path);
    }

    /**
     * Start a JSON_QUERY condition with table reference.
     *
     * @param table the table reference
     * @param column the column containing JSON data
     * @param path the JSON path expression
     * @return a JSON function builder
     */
    public WhereJsonFunctionBuilder<T> jsonQuery(String table, String column, String path) {
        return new WhereJsonFunctionBuilder<>(
                parent, jsonDocument(table, column), path, WhereJsonFunctionBuilder.JsonFunctionType.QUERY, combinator);
    }

    private ColumnReference jsonDocument(String table, String column) {
        String tableReference = (table == null || table.isEmpty()) ? parent.getTableReference() : table;
        return ColumnReferenceUtil.createWithTableReference(tableReference, column);
    }
}
