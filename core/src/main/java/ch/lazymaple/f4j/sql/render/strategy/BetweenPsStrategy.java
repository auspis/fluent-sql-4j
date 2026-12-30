package ch.lazymaple.f4j.sql.render.strategy;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.predicate.Between;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

public interface BetweenPsStrategy {
    PreparedStatementSpec handle(Between between, Visitor<PreparedStatementSpec> visitor, AstContext ctx);
}
