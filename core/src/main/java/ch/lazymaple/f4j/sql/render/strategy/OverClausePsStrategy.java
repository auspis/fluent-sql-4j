package ch.lazymaple.f4j.sql.render.strategy;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.function.OverClause;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

public interface OverClausePsStrategy {
    PreparedStatementSpec handle(OverClause overClause, AstToPreparedStatementSpecVisitor visitor, AstContext ctx);
}
