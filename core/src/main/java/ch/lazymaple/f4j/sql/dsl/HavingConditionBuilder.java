package ch.lazymaple.f4j.sql.dsl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;

import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReferenceUtil;
import ch.lazymaple.f4j.sql.ast.expression.Literal;
import ch.lazymaple.f4j.sql.ast.expression.ScalarSubquery;
import ch.lazymaple.f4j.sql.ast.expression.ValueExpression;
import ch.lazymaple.f4j.sql.ast.predicate.Between;
import ch.lazymaple.f4j.sql.ast.predicate.Comparison;
import ch.lazymaple.f4j.sql.ast.predicate.Comparison.ComparisonOperator;
import ch.lazymaple.f4j.sql.ast.predicate.In;
import ch.lazymaple.f4j.sql.ast.predicate.IsNotNull;
import ch.lazymaple.f4j.sql.ast.predicate.IsNull;
import ch.lazymaple.f4j.sql.ast.predicate.Like;
import ch.lazymaple.f4j.sql.ast.predicate.Predicate;

/**
 * Builder for HAVING conditions in SELECT statements.
 */
public class HavingConditionBuilder {
    private final SelectBuilder parent;
    private final ValueExpression leftSide;
    private final LogicalCombinator combinator;

    HavingConditionBuilder(SelectBuilder parent, ValueExpression leftSide, LogicalCombinator combinator) {
        this.parent = parent;
        this.leftSide = leftSide;
        this.combinator = combinator;
    }

    // String comparisons - with value
    public SelectBuilder eq(String value) {
        return compare(ComparisonOperator.EQUALS, Literal.of(value));
    }

    public SelectBuilder ne(String value) {
        return compare(ComparisonOperator.NOT_EQUALS, Literal.of(value));
    }

    public SelectBuilder gt(String value) {
        return compare(ComparisonOperator.GREATER_THAN, Literal.of(value));
    }

    public SelectBuilder lt(String value) {
        return compare(ComparisonOperator.LESS_THAN, Literal.of(value));
    }

    public SelectBuilder gte(String value) {
        return compare(ComparisonOperator.GREATER_THAN_OR_EQUALS, Literal.of(value));
    }

    public SelectBuilder lte(String value) {
        return compare(ComparisonOperator.LESS_THAN_OR_EQUALS, Literal.of(value));
    }

    // String comparisons - column-to-column
    public ColumnComparator eq() {
        return new ColumnComparator(this, ComparisonOperator.EQUALS);
    }

    public ColumnComparator ne() {
        return new ColumnComparator(this, ComparisonOperator.NOT_EQUALS);
    }

    public ColumnComparator gt() {
        return new ColumnComparator(this, ComparisonOperator.GREATER_THAN);
    }

    public ColumnComparator lt() {
        return new ColumnComparator(this, ComparisonOperator.LESS_THAN);
    }

    public ColumnComparator gte() {
        return new ColumnComparator(this, ComparisonOperator.GREATER_THAN_OR_EQUALS);
    }

    public ColumnComparator lte() {
        return new ColumnComparator(this, ComparisonOperator.LESS_THAN_OR_EQUALS);
    }

    // Number comparisons - with value
    public SelectBuilder eq(Number value) {
        return compare(ComparisonOperator.EQUALS, Literal.of(value));
    }

    public SelectBuilder ne(Number value) {
        return compare(ComparisonOperator.NOT_EQUALS, Literal.of(value));
    }

    public SelectBuilder gt(Number value) {
        return compare(ComparisonOperator.GREATER_THAN, Literal.of(value));
    }

    public SelectBuilder lt(Number value) {
        return compare(ComparisonOperator.LESS_THAN, Literal.of(value));
    }

    public SelectBuilder gte(Number value) {
        return compare(ComparisonOperator.GREATER_THAN_OR_EQUALS, Literal.of(value));
    }

    public SelectBuilder lte(Number value) {
        return compare(ComparisonOperator.LESS_THAN_OR_EQUALS, Literal.of(value));
    }

    // Boolean comparisons - with value
    public SelectBuilder eq(Boolean value) {
        return compare(ComparisonOperator.EQUALS, Literal.of(value));
    }

    public SelectBuilder ne(Boolean value) {
        return compare(ComparisonOperator.NOT_EQUALS, Literal.of(value));
    }

    // LocalDate comparisons - with value
    public SelectBuilder eq(LocalDate value) {
        return compare(ComparisonOperator.EQUALS, Literal.of(value));
    }

    public SelectBuilder ne(LocalDate value) {
        return compare(ComparisonOperator.NOT_EQUALS, Literal.of(value));
    }

    public SelectBuilder gt(LocalDate value) {
        return compare(ComparisonOperator.GREATER_THAN, Literal.of(value));
    }

    public SelectBuilder lt(LocalDate value) {
        return compare(ComparisonOperator.LESS_THAN, Literal.of(value));
    }

    public SelectBuilder gte(LocalDate value) {
        return compare(ComparisonOperator.GREATER_THAN_OR_EQUALS, Literal.of(value));
    }

    public SelectBuilder lte(LocalDate value) {
        return compare(ComparisonOperator.LESS_THAN_OR_EQUALS, Literal.of(value));
    }

    // LocalDateTime comparisons - with value
    public SelectBuilder eq(LocalDateTime value) {
        return compare(ComparisonOperator.EQUALS, Literal.of(value));
    }

    public SelectBuilder ne(LocalDateTime value) {
        return compare(ComparisonOperator.NOT_EQUALS, Literal.of(value));
    }

    public SelectBuilder gt(LocalDateTime value) {
        return compare(ComparisonOperator.GREATER_THAN, Literal.of(value));
    }

    public SelectBuilder lt(LocalDateTime value) {
        return compare(ComparisonOperator.LESS_THAN, Literal.of(value));
    }

    public SelectBuilder gte(LocalDateTime value) {
        return compare(ComparisonOperator.GREATER_THAN_OR_EQUALS, Literal.of(value));
    }

    public SelectBuilder lte(LocalDateTime value) {
        return compare(ComparisonOperator.LESS_THAN_OR_EQUALS, Literal.of(value));
    }

    // String-specific operations
    public SelectBuilder like(String pattern) {
        return addCondition(new Like(leftSide, pattern));
    }

    // Null checks
    public SelectBuilder isNull() {
        return addCondition(new IsNull(leftSide));
    }

    public SelectBuilder isNotNull() {
        return addCondition(new IsNotNull(leftSide));
    }

    // Convenience methods for date ranges
    public SelectBuilder between(LocalDate startDate, LocalDate endDate) {
        return addCondition(new Between(leftSide, Literal.of(startDate), Literal.of(endDate)));
    }

    public SelectBuilder between(LocalDateTime startDateTime, LocalDateTime endDateTime) {
        return addCondition(new Between(leftSide, Literal.of(startDateTime), Literal.of(endDateTime)));
    }

    public SelectBuilder between(Number min, Number max) {
        return addCondition(new Between(leftSide, Literal.of(min), Literal.of(max)));
    }

    // Subquery comparisons
    public SelectBuilder eq(SelectBuilder subquery) {
        return compare(ComparisonOperator.EQUALS, toScalarSubquery(subquery));
    }

    public SelectBuilder ne(SelectBuilder subquery) {
        return compare(ComparisonOperator.NOT_EQUALS, toScalarSubquery(subquery));
    }

    public SelectBuilder gt(SelectBuilder subquery) {
        return compare(ComparisonOperator.GREATER_THAN, toScalarSubquery(subquery));
    }

    public SelectBuilder lt(SelectBuilder subquery) {
        return compare(ComparisonOperator.LESS_THAN, toScalarSubquery(subquery));
    }

    public SelectBuilder gte(SelectBuilder subquery) {
        return compare(ComparisonOperator.GREATER_THAN_OR_EQUALS, toScalarSubquery(subquery));
    }

    public SelectBuilder lte(SelectBuilder subquery) {
        return compare(ComparisonOperator.LESS_THAN_OR_EQUALS, toScalarSubquery(subquery));
    }

    // IN operator
    public SelectBuilder in(String... values) {
        if (values == null || values.length == 0) {
            throw new IllegalArgumentException("At least one value must be provided for IN clause");
        }
        return addCondition(new In(
                leftSide,
                Arrays.stream(values).map(v -> (ValueExpression) Literal.of(v)).toList()));
    }

    public SelectBuilder in(Number... values) {
        if (values == null || values.length == 0) {
            throw new IllegalArgumentException("At least one value must be provided for IN clause");
        }
        return addCondition(new In(
                leftSide,
                Arrays.stream(values).map(v -> (ValueExpression) Literal.of(v)).toList()));
    }

    public SelectBuilder in(Boolean... values) {
        if (values == null || values.length == 0) {
            throw new IllegalArgumentException("At least one value must be provided for IN clause");
        }
        return addCondition(new In(
                leftSide,
                Arrays.stream(values).map(v -> (ValueExpression) Literal.of(v)).toList()));
    }

    public SelectBuilder in(LocalDate... values) {
        if (values == null || values.length == 0) {
            throw new IllegalArgumentException("At least one value must be provided for IN clause");
        }
        return addCondition(new In(
                leftSide,
                Arrays.stream(values).map(v -> (ValueExpression) Literal.of(v)).toList()));
    }

    public SelectBuilder in(LocalDateTime... values) {
        if (values == null || values.length == 0) {
            throw new IllegalArgumentException("At least one value must be provided for IN clause");
        }
        return addCondition(new In(
                leftSide,
                Arrays.stream(values).map(v -> (ValueExpression) Literal.of(v)).toList()));
    }

    // Helper methods
    private SelectBuilder compare(ComparisonOperator operator, ValueExpression rightSide) {
        return addCondition(new Comparison(leftSide, operator, rightSide));
    }

    private ScalarSubquery toScalarSubquery(SelectBuilder subquery) {
        if (subquery == null) {
            throw new IllegalArgumentException("Subquery cannot be null");
        }
        return ScalarSubquery.builder()
                .tableExpression(subquery.getCurrentStatement())
                .build();
    }

    private SelectBuilder addCondition(Predicate condition) {
        return parent.addHavingCondition(condition, combinator);
    }

    /**
     * Intermediate builder for column-to-column comparisons in HAVING clause.
     * Allows fluent syntax: .having().column("o", "total").gt().column("c", "total")
     */
    public static class ColumnComparator {
        private final HavingConditionBuilder parent;
        private final ComparisonOperator operator;

        ColumnComparator(HavingConditionBuilder parent, ComparisonOperator operator) {
            this.parent = parent;
            this.operator = operator;
        }

        /**
         * Compare with a column from another table.
         */
        public SelectBuilder column(String alias, String column) {
            ColumnReference rightColumn = ColumnReferenceUtil.createValidated(alias, column);
            return parent.compare(operator, rightColumn);
        }
    }
}
