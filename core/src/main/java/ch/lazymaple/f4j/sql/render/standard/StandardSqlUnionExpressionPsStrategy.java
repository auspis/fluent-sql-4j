package ch.lazymaple.f4j.sql.render.standard;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.CLOSE;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.OPEN;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.UNION;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.UNION_ALL;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.expression.UnionExpression;
import ch.lazymaple.f4j.sql.ast.expression.UnionExpression.UnionType;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.UnionExpressionPsStrategy;

public class StandardSqlUnionExpressionPsStrategy implements UnionExpressionPsStrategy {
    @Override
    public PreparedStatementSpec handle(
            UnionExpression expression, AstToPreparedStatementSpecVisitor astToPsSpecVisitor, AstContext ctx) {
        return astToPsSpecVisitor
                .spec()
                .syntax(OPEN)
                .syntax(OPEN)
                .append(expression.left().accept(astToPsSpecVisitor, ctx))
                .syntax(CLOSE)
                .syntax(expression.type() == UnionType.UNION_DISTINCT ? UNION : UNION_ALL)
                .syntax(OPEN)
                .append(expression.right().accept(astToPsSpecVisitor, ctx))
                .syntax(CLOSE)
                .syntax(CLOSE)
                .build();
    }
}
