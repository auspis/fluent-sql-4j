package ch.lazymaple.f4j.sql.render.strategy;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.predicate.AndOr;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

public interface AndOrPsStrategy {
    PreparedStatementSpec handle(AndOr andOr, Visitor<PreparedStatementSpec> visitor, AstContext ctx);
}
