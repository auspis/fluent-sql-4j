package ch.lazymaple.f4j.sql.render.strategy;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.predicate.NullPredicate;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

public interface NullPredicatePsStrategy {
    PreparedStatementSpec handle(NullPredicate expression, Visitor<PreparedStatementSpec> visitor, AstContext ctx);
}
