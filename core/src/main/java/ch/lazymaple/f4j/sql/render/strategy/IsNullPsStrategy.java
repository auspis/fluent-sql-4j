package ch.lazymaple.f4j.sql.render.strategy;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.predicate.IsNull;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

public interface IsNullPsStrategy {
    PreparedStatementSpec handle(IsNull isNull, Visitor<PreparedStatementSpec> visitor, AstContext ctx);
}
