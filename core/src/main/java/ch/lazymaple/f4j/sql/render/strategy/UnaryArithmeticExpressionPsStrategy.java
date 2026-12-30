package ch.lazymaple.f4j.sql.render.strategy;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.expression.ArithmeticExpression.UnaryArithmeticExpression;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

public interface UnaryArithmeticExpressionPsStrategy {
    PreparedStatementSpec handle(
            UnaryArithmeticExpression expression, Visitor<PreparedStatementSpec> visitor, AstContext ctx);
}
