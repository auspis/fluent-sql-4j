package ch.lazymaple.f4j.sql.render.standard;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.AS;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.query.AggregateExpressionProjection;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.AggregationFunctionProjectionPsStrategy;

public class StandardSqlAggregationFunctionProjectionPsStrategy implements AggregationFunctionProjectionPsStrategy {
    @Override
    public PreparedStatementSpec handle(
            AggregateExpressionProjection aggregateExpressionProjection,
            AstToPreparedStatementSpecVisitor renderer,
            AstContext ctx) {
        PreparedStatementSpec.Builder spec = renderer.spec()
                .append(aggregateExpressionProjection.expression().accept(renderer, ctx));
        String alias = aggregateExpressionProjection.as() != null
                ? aggregateExpressionProjection.as().name()
                : null;
        if (alias != null && !alias.isBlank()) {
            spec.syntax(AS).name(alias);
        }
        return spec.build();
    }
}
