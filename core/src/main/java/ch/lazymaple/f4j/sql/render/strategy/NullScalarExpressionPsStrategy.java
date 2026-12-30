package ch.lazymaple.f4j.sql.render.strategy;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.expression.NullScalarExpression;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

public interface NullScalarExpressionPsStrategy {
    PreparedStatementSpec handle(
            NullScalarExpression nullScalarExpression, Visitor<PreparedStatementSpec> visitor, AstContext ctx);
}
