package ch.lazymaple.f4j.sql.render.strategy;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.query.FromSubquery;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

public interface FromSubqueryPsStrategy {
    PreparedStatementSpec handle(FromSubquery fromSubquery, Visitor<PreparedStatementSpec> visitor, AstContext ctx);
}
