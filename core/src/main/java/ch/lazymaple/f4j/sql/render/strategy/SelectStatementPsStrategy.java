package ch.lazymaple.f4j.sql.render.strategy;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.query.SelectStatement;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

public interface SelectStatementPsStrategy {
    PreparedStatementSpec handle(
            SelectStatement selectStatement, Visitor<PreparedStatementSpec> visitor, AstContext ctx);
}
