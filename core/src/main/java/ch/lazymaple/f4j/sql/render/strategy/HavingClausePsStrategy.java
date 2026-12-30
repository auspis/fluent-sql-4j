package ch.lazymaple.f4j.sql.render.strategy;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.query.Having;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

public interface HavingClausePsStrategy {
    PreparedStatementSpec handle(Having having, Visitor<PreparedStatementSpec> visitor, AstContext ctx);
}
