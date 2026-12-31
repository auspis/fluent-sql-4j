package ch.lazymaple.f4j.sql.render.standard;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.CLOSE;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.OPEN;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.expression.ArithmeticExpression.UnaryArithmeticExpression;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.UnaryArithmeticExpressionPsStrategy;

public class StandardSqlUnaryArithmeticExpressionPsStrategy implements UnaryArithmeticExpressionPsStrategy {
    @Override
    public PreparedStatementSpec handle(
            UnaryArithmeticExpression expression, AstToPreparedStatementSpecVisitor renderer, AstContext ctx) {
        return renderer.spec()
                .syntax(OPEN)
                .syntax(expression.operator())
                .append(expression.expression().accept(renderer, ctx))
                .syntax(CLOSE)
                .build();
    }
}
