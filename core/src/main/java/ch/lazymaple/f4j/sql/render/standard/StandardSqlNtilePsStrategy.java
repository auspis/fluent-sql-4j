package ch.lazymaple.f4j.sql.render.standard;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.CLOSE;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.NTILE;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.SPACE;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.function.Ntile;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.NtilePsStrategy;

public class StandardSqlNtilePsStrategy implements NtilePsStrategy {

    @Override
    public PreparedStatementSpec handle(Ntile ntile, AstToPreparedStatementSpecVisitor visitor, AstContext ctx) {
        PreparedStatementSpec.Builder spec =
                visitor.spec().syntax(NTILE).number(ntile.buckets()).syntax(CLOSE);
        if (ntile.overClause() != null) {
            spec.syntax(SPACE).append(ntile.overClause().accept(visitor, ctx));
        }
        return spec.build();
    }
}
