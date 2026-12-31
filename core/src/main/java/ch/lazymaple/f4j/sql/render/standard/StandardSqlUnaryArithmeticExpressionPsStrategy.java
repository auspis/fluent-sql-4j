package ch.lazymaple.f4j.sql.render.standard;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.expression.ArithmeticExpression.UnaryArithmeticExpression;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.UnaryArithmeticExpressionPsStrategy;

public class StandardSqlUnaryArithmeticExpressionPsStrategy implements UnaryArithmeticExpressionPsStrategy {
    @Override
    public PreparedStatementSpec handle(
            UnaryArithmeticExpression expression, Visitor<PreparedStatementSpec> renderer, AstContext ctx) {
        PreparedStatementSpec exprResult = expression.expression().accept(renderer, ctx);
        String sql = String.format("(%s%s)", expression.operator().sql(), exprResult.sql());
        return new PreparedStatementSpec(sql, exprResult.parameters());
    }
}
