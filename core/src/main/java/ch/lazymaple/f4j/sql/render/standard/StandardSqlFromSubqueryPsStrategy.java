package ch.lazymaple.f4j.sql.render.standard;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.query.FromSubquery;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.FromSubqueryPsStrategy;

public class StandardSqlFromSubqueryPsStrategy implements FromSubqueryPsStrategy {

    @Override
    public PreparedStatementSpec handle(
            FromSubquery fromSubquery, Visitor<PreparedStatementSpec> renderer, AstContext ctx) {
        PreparedStatementSpec subqueryResult = fromSubquery.getSubquery().accept(renderer, ctx);

        String sql = "(" + subqueryResult.sql() + ")";

        // Add alias if present (not empty name)
        if (!fromSubquery.getAs().name().isEmpty()) {
            PreparedStatementSpec aliasResult = fromSubquery.getAs().accept(renderer, ctx);
            sql += " AS " + aliasResult.sql();
        }

        return new PreparedStatementSpec(sql, subqueryResult.parameters());
    }
}
