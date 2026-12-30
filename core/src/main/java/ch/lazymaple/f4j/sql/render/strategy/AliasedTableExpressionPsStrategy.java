package ch.lazymaple.f4j.sql.render.strategy;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.expression.AliasedTableExpression;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

/**
 * Strategy for rendering {@link AliasedTableExpression} in PreparedStatement context.
 *
 * @since 1.0
 */
public interface AliasedTableExpressionPsStrategy {

    /**
     * Handles rendering of an aliased table expression.
     *
     * @param item the aliased table expression to render
     * @param visitor the PreparedStatement visitor
     * @param ctx the AST context
     * @return the PreparedStatement DTO with SQL and parameters
     */
    PreparedStatementSpec handle(
            AliasedTableExpression item, AstToPreparedStatementSpecVisitor visitor, AstContext ctx);
}
