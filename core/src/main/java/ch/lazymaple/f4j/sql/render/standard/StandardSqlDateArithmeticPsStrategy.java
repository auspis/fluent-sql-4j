package ch.lazymaple.f4j.sql.render.standard;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.expression.ArithmeticExpression;
import ch.lazymaple.f4j.sql.ast.function.DateArithmetic;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.DateArithmeticPsStrategy;

/** Writes a {@link DateArithmetic} as a sum or a difference: {@code ("born" + CAST(? AS INTEGER) * INTERVAL '1' DAY)}. */
public class StandardSqlDateArithmeticPsStrategy implements DateArithmeticPsStrategy {

    @Override
    public PreparedStatementSpec handle(
            DateArithmetic dateArithmetic, AstToPreparedStatementSpecVisitor astToPsSpecVisitor, AstContext ctx) {
        final ArithmeticExpression arithmeticExpression = dateArithmetic.isAddition()
                ? ArithmeticExpression.addition(dateArithmetic.dateExpression(), dateArithmetic.interval())
                : ArithmeticExpression.subtraction(dateArithmetic.dateExpression(), dateArithmetic.interval());
        return arithmeticExpression.accept(astToPsSpecVisitor, ctx);
    }
}
