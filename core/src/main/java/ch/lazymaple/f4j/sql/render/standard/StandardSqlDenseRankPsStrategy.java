package ch.lazymaple.f4j.sql.render.standard;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.DENSE_RANK;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.SPACE;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.function.DenseRank;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.DenseRankPsStrategy;

public class StandardSqlDenseRankPsStrategy implements DenseRankPsStrategy {

    @Override
    public PreparedStatementSpec handle(
            DenseRank denseRank, AstToPreparedStatementSpecVisitor visitor, AstContext ctx) {
        PreparedStatementSpec.Builder spec = visitor.spec().syntax(DENSE_RANK);
        if (denseRank.overClause() != null) {
            spec.syntax(SPACE).append(denseRank.overClause().accept(visitor, ctx));
        }
        return spec.build();
    }
}
