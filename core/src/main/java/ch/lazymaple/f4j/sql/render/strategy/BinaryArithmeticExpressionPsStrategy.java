package ch.lazymaple.f4j.sql.render.strategy;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.expression.ArithmeticExpression.BinaryArithmeticExpression;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

public interface BinaryArithmeticExpressionPsStrategy {
    PreparedStatementSpec handle(
            BinaryArithmeticExpression expression, AstToPreparedStatementSpecVisitor visitor, AstContext ctx);
}
