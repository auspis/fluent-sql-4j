package ch.lazymaple.f4j.sql.render.standard;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.RANK;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.SPACE;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.function.Rank;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.RankPsStrategy;

public class StandardSqlRankPsStrategy implements RankPsStrategy {

    @Override
    public PreparedStatementSpec handle(Rank rank, AstToPreparedStatementSpecVisitor visitor, AstContext ctx) {
        PreparedStatementSpec.Builder spec = visitor.spec().syntax(RANK);
        if (rank.overClause() != null) {
            spec.syntax(SPACE).append(rank.overClause().accept(visitor, ctx));
        }
        return spec.build();
    }
}
