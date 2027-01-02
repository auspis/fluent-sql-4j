package ch.lazymaple.f4j.sql.dsl;

import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReferenceUtil;

/**
 * Builder for HAVING clause that supports column conditions.
 * <p>
 * This builder provides a fluent API for constructing HAVING predicates, including:
 * <ul>
 *   <li>Column comparisons via {@link HavingConditionBuilder}</li>
 * </ul>
 * <p>
 * Example usage:
 * <pre>{@code
 * dsl.select()
 *     .column("category")
 *     .countStar().as("total")
 *     .from("products")
 *     .groupBy()
 *         .column("category")
 *     .having()
 *         .column("category").ne("archived")
 *     .andHaving()
 *         .column("category").ne("draft")
 *     .build(connection);
 * }</pre>
 */
public class HavingBuilder {

    private final SelectBuilder parent;
    private final LogicalCombinator combinator;

    HavingBuilder(SelectBuilder parent, LogicalCombinator combinator) {
        this.parent = parent;
        this.combinator = combinator;
    }

    /**
     * Start a condition on a column or aggregate function using the parent's table reference.
     * <p>
     * This method is suitable for single-table queries or when referencing aggregate functions.
     *
     * @param column the column name or aggregate function expression (must not contain dot notation)
     * @return a condition builder for the column
     * @throws IllegalArgumentException if column is null, empty, or contains dot notation
     */
    public HavingConditionBuilder column(String column) {
        ColumnReference colRef =
                ColumnReferenceUtil.createValidatedWithTrustedTable(parent.getTableReference(), column);
        return new HavingConditionBuilder(parent, colRef, combinator);
    }

    /**
     * Start a condition on a column with explicit table alias.
     * <p>
     * This method is suitable for multi-table queries (e.g., with JOINs) where you need to
     * reference columns from specific tables in HAVING conditions.
     *
     * @param alias the table alias (must not contain dot notation)
     * @param column the column name (must not contain dot notation)
     * @return a condition builder for the column
     * @throws IllegalArgumentException if alias or column is null, empty, or contains dot notation
     */
    public HavingConditionBuilder column(String alias, String column) {
        ColumnReference colRef = ColumnReferenceUtil.createValidated(alias, column);
        return new HavingConditionBuilder(parent, colRef, combinator);
    }
}
