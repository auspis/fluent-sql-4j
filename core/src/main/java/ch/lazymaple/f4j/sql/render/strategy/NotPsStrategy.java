package ch.lazymaple.f4j.sql.render.strategy;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.predicate.Not;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

public interface NotPsStrategy {
    PreparedStatementSpec handle(Not not, Visitor<PreparedStatementSpec> visitor, AstContext ctx);
}
