package ch.lazymaple.f4j.sql.render.standard;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.CLOSE;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.INTERSECT;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.INTERSECT_ALL;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.OPEN;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.expression.IntersectExpression;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.IntersectExpressionPsStrategy;

public class StandardSqlIntersectExpressionPsStrategy implements IntersectExpressionPsStrategy {

    @Override
    public PreparedStatementSpec handle(
            IntersectExpression expression, AstToPreparedStatementSpecVisitor astToPsSpecVisitor, AstContext ctx) {
        return astToPsSpecVisitor
                .spec()
                .syntax(OPEN)
                .syntax(OPEN)
                .append(expression.leftSetExpression().accept(astToPsSpecVisitor, ctx))
                .syntax(CLOSE)
                .syntax(
                        expression.type() == IntersectExpression.IntersectType.INTERSECT_ALL
                                ? INTERSECT_ALL
                                : INTERSECT)
                .syntax(OPEN)
                .append(expression.rightSetExpression().accept(astToPsSpecVisitor, ctx))
                .syntax(CLOSE)
                .syntax(CLOSE)
                .build();
    }
}
