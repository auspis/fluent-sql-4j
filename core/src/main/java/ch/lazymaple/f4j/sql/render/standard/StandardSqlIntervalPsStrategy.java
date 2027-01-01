package ch.lazymaple.f4j.sql.render.standard;

import static ch.lazymaple.f4j.sql.ast.expression.ArithmeticOperator.MULTIPLICATION;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.INTERVAL;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.SPACE;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.ddl.DataType;
import ch.lazymaple.f4j.sql.ast.expression.Cast;
import ch.lazymaple.f4j.sql.ast.function.Interval;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.IntervalPsStrategy;

/**
 * Writes an {@link Interval} as a multiple of one unit: {@code CAST(? AS INTEGER) * INTERVAL '1' DAY}.
 *
 * <p>In the SQL standard an interval such as {@code INTERVAL '30' DAY} is a literal, which takes no {@code ?}.
 */
public class StandardSqlIntervalPsStrategy implements IntervalPsStrategy {

    @Override
    public PreparedStatementSpec handle(
            Interval interval, AstToPreparedStatementSpecVisitor astToPsSpecVisitor, AstContext ctx) {
        return astToPsSpecVisitor
                .spec()
                .append(Cast.of(interval.value(), DataType.integer()).accept(astToPsSpecVisitor, ctx))
                .syntax(SPACE)
                .syntax(MULTIPLICATION)
                .syntax(SPACE)
                .syntax(INTERVAL)
                .literal("1")
                .syntax(SPACE)
                .term(interval.unit())
                .build();
    }
}
