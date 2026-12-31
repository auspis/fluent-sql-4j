package ch.lazymaple.f4j.sql.render.standard;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.CLOSE;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.OPEN;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.SPACE;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.expression.AliasedTableExpression;
import ch.lazymaple.f4j.sql.ast.query.SelectStatement;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.AliasedTableExpressionPsStrategy;

/**
 * Standard SQL implementation for rendering {@link AliasedTableExpression}.
 * Wraps subqueries in parentheses and appends the alias.
 *
 * @since 1.0
 */
public class StandardSqlAliasedTableExpressionPsStrategy implements AliasedTableExpressionPsStrategy {

    @Override
    public PreparedStatementSpec handle(
            AliasedTableExpression item, AstToPreparedStatementSpecVisitor visitor, AstContext ctx) {
        PreparedStatementSpec expressionSpec = item.expression().accept(visitor, ctx);
        PreparedStatementSpec.Builder spec = visitor.spec();
        if (item.expression() instanceof SelectStatement) {
            spec.syntax(OPEN).append(expressionSpec).syntax(CLOSE);
        } else {
            spec.append(expressionSpec);
        }
        PreparedStatementSpec aliasSpec = item.alias().accept(visitor, ctx);
        if (!aliasSpec.isEmpty()) {
            spec.syntax(SPACE).append(aliasSpec);
        }
        return spec.build();
    }
}
