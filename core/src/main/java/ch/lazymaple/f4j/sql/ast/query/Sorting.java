package ch.lazymaple.f4j.sql.ast.query;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.SqlSyntax;
import ch.lazymaple.f4j.sql.ast.Visitable;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.expression.ScalarExpression;
import ch.lazymaple.f4j.sql.ast.expression.ValueExpression;
import ch.lazymaple.f4j.sql.ast.function.AggregateExpression;

/**
 * Represents a sorting specification in an ORDER BY clause.
 *
 * <p>A sorting specification can be either:
 * <ul>
 *   <li>A {@link ScalarExpression}: column references, literals, functions, etc.
 *   <li>An {@link AggregateExpression}: aggregate functions like SUM(), AVG(), etc.
 * </ul>
 *
 * <p>The {@link #expression} is a {@link ValueExpression} which encompasses both scalar and
 * aggregate expressions. Predicates and set expressions are NOT allowed in ORDER BY.
 */
public record Sorting(ValueExpression expression, SortOrder sortOrder) implements Visitable {

    public enum SortOrder implements SqlSyntax {
        ASC("ASC"),
        DESC("DESC"),
        DEFAULT("");

        private final String sql;

        SortOrder(String sql) {
            this.sql = sql;
        }

        @Override
        public String sql() {
            return sql;
        }
    }

    public static Sorting asc(ScalarExpression expression) {
        return new Sorting(expression, SortOrder.ASC);
    }

    public static Sorting asc(AggregateExpression expression) {
        return new Sorting(expression, SortOrder.ASC);
    }

    public static Sorting desc(ScalarExpression expression) {
        return new Sorting(expression, SortOrder.DESC);
    }

    public static Sorting desc(AggregateExpression expression) {
        return new Sorting(expression, SortOrder.DESC);
    }

    public static Sorting by(ScalarExpression expression) {
        return new Sorting(expression, SortOrder.DEFAULT);
    }

    public static Sorting by(AggregateExpression expression) {
        return new Sorting(expression, SortOrder.DEFAULT);
    }

    @Override
    public <T> T accept(Visitor<T> visitor, AstContext ctx) {
        return visitor.visit(this, ctx);
    }
}
