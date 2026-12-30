package ch.lazymaple.f4j.sql.render.strategy;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.predicate.IsNotNull;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

public interface IsNotNullPsStrategy {
    PreparedStatementSpec handle(IsNotNull isNotNull, Visitor<PreparedStatementSpec> visitor, AstContext ctx);
}
