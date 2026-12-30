package ch.lazymaple.f4j.sql.render.strategy;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.query.Where;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

public interface WhereClausePsStrategy {
    PreparedStatementSpec handle(Where where, Visitor<PreparedStatementSpec> visitor, AstContext ctx);
}
