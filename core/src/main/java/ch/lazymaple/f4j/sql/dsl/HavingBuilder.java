package ch.lazymaple.f4j.sql.dsl;

import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReferenceUtil;
import ch.lazymaple.f4j.sql.ast.expression.ValueExpression;
import ch.lazymaple.f4j.sql.ast.function.AggregateCall;

/**
 * The left side of a HAVING condition: a column or an aggregate.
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
 *         .countStar().gt(5)
 *     .andHaving()
 *         .sum("price").lte(1000)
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
     * Start a condition on a column using the parent's table reference.
     *
     * @param column the column name (must not contain dot notation)
     * @return a condition builder for the column
     * @throws IllegalArgumentException if column is null, empty, or contains dot notation
     */
    public HavingConditionBuilder column(String column) {
        return condition(ofTheFromTable(column));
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
        return condition(ColumnReferenceUtil.createValidated(alias, column));
    }

    public HavingConditionBuilder countStar() {
        return condition(AggregateCall.countStar());
    }

    public HavingConditionBuilder count(String column) {
        return condition(AggregateCall.count(ofTheFromTable(column)));
    }

    public HavingConditionBuilder count(String alias, String column) {
        return condition(AggregateCall.count(ColumnReferenceUtil.createValidated(alias, column)));
    }

    public HavingConditionBuilder countDistinct(String column) {
        return condition(AggregateCall.countDistinct(ofTheFromTable(column)));
    }

    public HavingConditionBuilder countDistinct(String alias, String column) {
        return condition(AggregateCall.countDistinct(ColumnReferenceUtil.createValidated(alias, column)));
    }

    public HavingConditionBuilder sum(String column) {
        return condition(AggregateCall.sum(ofTheFromTable(column)));
    }

    public HavingConditionBuilder sum(String alias, String column) {
        return condition(AggregateCall.sum(ColumnReferenceUtil.createValidated(alias, column)));
    }

    public HavingConditionBuilder avg(String column) {
        return condition(AggregateCall.avg(ofTheFromTable(column)));
    }

    public HavingConditionBuilder avg(String alias, String column) {
        return condition(AggregateCall.avg(ColumnReferenceUtil.createValidated(alias, column)));
    }

    public HavingConditionBuilder min(String column) {
        return condition(AggregateCall.min(ofTheFromTable(column)));
    }

    public HavingConditionBuilder min(String alias, String column) {
        return condition(AggregateCall.min(ColumnReferenceUtil.createValidated(alias, column)));
    }

    public HavingConditionBuilder max(String column) {
        return condition(AggregateCall.max(ofTheFromTable(column)));
    }

    public HavingConditionBuilder max(String alias, String column) {
        return condition(AggregateCall.max(ColumnReferenceUtil.createValidated(alias, column)));
    }

    private ColumnReference ofTheFromTable(String column) {
        return ColumnReferenceUtil.createValidatedWithTrustedTable(parent.getTableReference(), column);
    }

    private HavingConditionBuilder condition(ValueExpression leftSide) {
        return new HavingConditionBuilder(parent, leftSide, combinator);
    }
}
