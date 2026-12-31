package ch.lazymaple.f4j.sql.render.standard;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.query.AggregateExpressionProjection;
import ch.lazymaple.f4j.sql.render.IdentifierQuoting;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.AggregationFunctionProjectionPsStrategy;

public class StandardSqlAggregationFunctionProjectionPsStrategy implements AggregationFunctionProjectionPsStrategy {
    @Override
    public PreparedStatementSpec handle(
            AggregateExpressionProjection aggregateExpressionProjection,
            Visitor<PreparedStatementSpec> renderer,
            AstContext ctx) {
        IdentifierQuoting identifierQuoting = renderer.getIdentifierQuoting();

        // The AggregateExpressionProjection wraps an AggregateExpression (e.g., COUNT, SUM, etc.)
        var expr = aggregateExpressionProjection.expression();
        PreparedStatementSpec exprResult = expr.accept(renderer, ctx);
        String sql = exprResult.sql();
        // Handle alias if present
        String alias = aggregateExpressionProjection.as() != null
                ? aggregateExpressionProjection.as().name()
                : null;
        if (alias != null && !alias.isBlank()) {
            sql += " AS " + identifierQuoting.quote(alias);
        }
        return new PreparedStatementSpec(sql, exprResult.parameters());
    }
}
