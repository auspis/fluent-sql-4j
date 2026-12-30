package ch.lazymaple.f4j.sql.render.strategy;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.expression.ArithmeticExpression.BinaryArithmeticExpression;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

public interface BinaryArithmeticExpressionPsStrategy {
    PreparedStatementSpec handle(
            BinaryArithmeticExpression expression, Visitor<PreparedStatementSpec> visitor, AstContext ctx);
}
