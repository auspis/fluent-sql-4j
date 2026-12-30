package ch.lazymaple.f4j.sql.render.strategy;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.predicate.In;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

public interface InPsStrategy {
    PreparedStatementSpec handle(In in, Visitor<PreparedStatementSpec> visitor, AstContext ctx);
}
