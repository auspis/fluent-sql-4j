package ch.lazymaple.f4j.sql.render.standard;

import java.util.ArrayList;
import java.util.List;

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

        PreparedStatementSpec leftPart = expression.left().accept(astToPsSpecVisitor, ctx);
        PreparedStatementSpec rightPart = expression.right().accept(astToPsSpecVisitor, ctx);

        String sql = String.format(
                "((%s) %s (%s))",
                leftPart.sql(),
                (expression.type() == UnionType.UNION_DISTINCT ? "UNION" : "UNION ALL"),
                rightPart.sql());

        List<Object> parameters = new ArrayList<>();
        parameters.addAll(leftPart.parameters());
        parameters.addAll(rightPart.parameters());

        return new PreparedStatementSpec(sql, parameters);
    }
}
