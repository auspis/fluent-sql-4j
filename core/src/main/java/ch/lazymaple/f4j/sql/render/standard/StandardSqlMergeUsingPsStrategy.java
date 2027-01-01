package ch.lazymaple.f4j.sql.render.standard;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.dml.MergeUsing;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.MergeUsingPsStrategy;

public class StandardSqlMergeUsingPsStrategy implements MergeUsingPsStrategy {

    @Override
    public PreparedStatementSpec handle(MergeUsing item, AstToPreparedStatementSpecVisitor visitor, AstContext ctx) {
        return item.source().accept(visitor, ctx.withFeatures(AstContext.Feature.SUBQUERY));
    }
}
