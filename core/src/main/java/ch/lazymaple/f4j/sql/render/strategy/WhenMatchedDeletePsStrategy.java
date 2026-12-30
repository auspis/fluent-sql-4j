package ch.lazymaple.f4j.sql.render.strategy;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.dml.MergeAction.WhenMatchedDelete;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

public interface WhenMatchedDeletePsStrategy {

    PreparedStatementSpec handle(WhenMatchedDelete item, AstToPreparedStatementSpecVisitor visitor, AstContext ctx);
}
