package ch.lazymaple.f4j.sql.render.standard;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.CLOSE;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.EXCEPT;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.EXCEPT_ALL;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.OPEN;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.expression.ExceptExpression;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.ExceptExpressionPsStrategy;

public class StandardSqlExceptExpressionPsStrategy implements ExceptExpressionPsStrategy {

    @Override
    public PreparedStatementSpec handle(
            ExceptExpression expression, AstToPreparedStatementSpecVisitor astToPsSpecVisitor, AstContext ctx) {
        return astToPsSpecVisitor
                .spec()
                .syntax(OPEN)
                .syntax(OPEN)
                .append(expression.left().accept(astToPsSpecVisitor, ctx))
                .syntax(CLOSE)
                .syntax(expression.distinct() ? EXCEPT : EXCEPT_ALL)
                .syntax(OPEN)
                .append(expression.right().accept(astToPsSpecVisitor, ctx))
                .syntax(CLOSE)
                .syntax(CLOSE)
                .build();
    }
}
