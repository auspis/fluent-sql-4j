package ch.lazymaple.f4j.sql.render.strategy;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.function.OverClause;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

public interface OverClausePsStrategy {
    PreparedStatementSpec handle(OverClause overClause, Visitor<PreparedStatementSpec> visitor, AstContext ctx);
}
