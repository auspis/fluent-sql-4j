package ch.lazymaple.f4j.sql.ast.function;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.SqlSyntax;
import ch.lazymaple.f4j.sql.ast.SqlTerm;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.expression.ScalarExpression;

/**
 * A span of time, to add to a date or to take away from it: {@code new Interval(Literal.of(30), IntervalUnit.DAY)}.
 *
 * @param value a whole number, or a column that holds one
 * @param unit an {@link IntervalUnit}, or a constant of the enum with the units of a database
 */
public record Interval(ScalarExpression value, SqlTerm unit) implements ScalarExpression {

    public <K extends Enum<K> & SqlSyntax> Interval(ScalarExpression value, K unit) {
        this(value, SqlTerm.of(unit));
    }

    public enum IntervalUnit implements SqlSyntax {
        YEAR,
        MONTH,
        DAY,
        HOUR,
        MINUTE,
        SECOND;

        @Override
        public String sql() {
            return name();
        }
    }

    @Override
    public <T> T accept(Visitor<T> visitor, AstContext ctx) {
        return visitor.visit(this, ctx);
    }
}
