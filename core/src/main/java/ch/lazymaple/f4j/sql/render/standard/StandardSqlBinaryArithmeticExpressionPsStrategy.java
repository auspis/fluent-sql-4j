package ch.lazymaple.f4j.sql.render.standard;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.expression.ArithmeticExpression.BinaryArithmeticExpression;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.BinaryArithmeticExpressionPsStrategy;
import java.util.ArrayList;
import java.util.List;

public class StandardSqlBinaryArithmeticExpressionPsStrategy implements BinaryArithmeticExpressionPsStrategy {
    @Override
    public PreparedStatementSpec handle(
            BinaryArithmeticExpression expression, Visitor<PreparedStatementSpec> renderer, AstContext ctx) {
        PreparedStatementSpec lhsResult = expression.lhs().accept(renderer, ctx);
        PreparedStatementSpec rhsResult = expression.rhs().accept(renderer, ctx);

        String sql = String.format("(%s %s %s)", lhsResult.sql(), expression.operator(), rhsResult.sql());

        List<Object> parameters = new ArrayList<>();
        parameters.addAll(lhsResult.parameters());
        parameters.addAll(rhsResult.parameters());

        return new PreparedStatementSpec(sql, parameters);
    }
}
