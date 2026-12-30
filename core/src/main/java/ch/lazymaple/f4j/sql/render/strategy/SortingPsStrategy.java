package ch.lazymaple.f4j.sql.render.strategy;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.query.Sorting;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

public interface SortingPsStrategy {
    PreparedStatementSpec handle(Sorting sorting, Visitor<PreparedStatementSpec> visitor, AstContext ctx);
}
