package ch.lazymaple.f4j.sql.render.strategy;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.query.ScalarExpressionProjection;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

public interface ScalarExpressionProjectionPsStrategy {
    PreparedStatementSpec handle(
            ScalarExpressionProjection projection, Visitor<PreparedStatementSpec> visitor, AstContext ctx);
}
