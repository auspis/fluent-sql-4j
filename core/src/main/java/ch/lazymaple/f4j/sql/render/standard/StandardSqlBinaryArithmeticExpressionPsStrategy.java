package ch.lazymaple.f4j.sql.render.standard;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.CLOSE;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.OPEN;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.SPACE;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.expression.ArithmeticExpression.BinaryArithmeticExpression;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.BinaryArithmeticExpressionPsStrategy;

public class StandardSqlBinaryArithmeticExpressionPsStrategy implements BinaryArithmeticExpressionPsStrategy {
    @Override
    public PreparedStatementSpec handle(
            BinaryArithmeticExpression expression, AstToPreparedStatementSpecVisitor renderer, AstContext ctx) {
        return renderer.spec()
                .syntax(OPEN)
                .append(expression.lhs().accept(renderer, ctx))
                .syntax(SPACE)
                .syntax(expression.operator())
                .syntax(SPACE)
                .append(expression.rhs().accept(renderer, ctx))
                .syntax(CLOSE)
                .build();
    }
}
