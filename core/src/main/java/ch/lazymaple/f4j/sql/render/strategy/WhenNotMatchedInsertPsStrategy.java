package ch.lazymaple.f4j.sql.render.strategy;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.dml.MergeAction.WhenNotMatchedInsert;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

public interface WhenNotMatchedInsertPsStrategy {

    PreparedStatementSpec handle(WhenNotMatchedInsert item, AstToPreparedStatementSpecVisitor visitor, AstContext ctx);
}
