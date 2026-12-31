package ch.lazymaple.f4j.sql.render.strategy;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.query.AggregateCallProjection;
import ch.lazymaple.f4j.sql.ast.query.AggregateExpressionProjection;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

public interface AggregationFunctionProjectionPsStrategy {

    PreparedStatementSpec handle(
            AggregateExpressionProjection projection, AstToPreparedStatementSpecVisitor visitor, AstContext ctx);

    default PreparedStatementSpec handle(
            AggregateCallProjection projection, AstToPreparedStatementSpecVisitor visitor, AstContext ctx) {
        return handle((AggregateExpressionProjection) projection, visitor, ctx);
    }
}
