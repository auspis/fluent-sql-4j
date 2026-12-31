package ch.lazymaple.f4j.sql.render.standard;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.AS;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.CLOSE;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.OPEN;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.query.FromSubquery;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.FromSubqueryPsStrategy;

public class StandardSqlFromSubqueryPsStrategy implements FromSubqueryPsStrategy {

    @Override
    public PreparedStatementSpec handle(
            FromSubquery fromSubquery, AstToPreparedStatementSpecVisitor renderer, AstContext ctx) {
        PreparedStatementSpec.Builder spec = renderer.spec()
                .syntax(OPEN)
                .append(fromSubquery.getSubquery().accept(renderer, ctx))
                .syntax(CLOSE);
        if (!fromSubquery.getAs().name().isEmpty()) {
            spec.syntax(AS).append(fromSubquery.getAs().accept(renderer, ctx));
        }
        return spec.build();
    }
}
