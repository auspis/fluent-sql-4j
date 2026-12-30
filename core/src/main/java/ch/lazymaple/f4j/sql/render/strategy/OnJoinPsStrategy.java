package ch.lazymaple.f4j.sql.render.strategy;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.query.OnJoin;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

public interface OnJoinPsStrategy {
    PreparedStatementSpec handle(OnJoin onJoin, Visitor<PreparedStatementSpec> visitor, AstContext ctx);
}
