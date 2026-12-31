package ch.lazymaple.f4j.sql.render.standard;

import java.util.ArrayList;
import java.util.List;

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
        List<Object> allParameters = new ArrayList<>();
        StringBuilder sql = new StringBuilder();

        PreparedStatementSpec exprDto = item.expression().accept(visitor, ctx);
        allParameters.addAll(exprDto.parameters());

        // Check if expression is a subquery (SelectStatement)
        if (item.expression() instanceof SelectStatement) {
            sql.append("(").append(exprDto.sql()).append(")");
        } else {
            sql.append(exprDto.sql());
        }

        PreparedStatementSpec aliasDto = item.alias().accept(visitor, ctx);
        allParameters.addAll(aliasDto.parameters());
        if (!aliasDto.sql().isEmpty()) {
            sql.append(" ").append(aliasDto.sql());
        }

        return new PreparedStatementSpec(sql.toString(), allParameters);
    }
}
