package ch.lazymaple.f4j.sql.render.strategy;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.query.From;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

public interface FromClausePsStrategy {
    PreparedStatementSpec handle(From from, Visitor<PreparedStatementSpec> visitor, AstContext ctx);
}
