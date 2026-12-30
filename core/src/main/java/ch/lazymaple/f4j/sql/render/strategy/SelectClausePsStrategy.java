package ch.lazymaple.f4j.sql.render.strategy;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.query.Select;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

public interface SelectClausePsStrategy {
    PreparedStatementSpec handle(Select select, Visitor<PreparedStatementSpec> visitor, AstContext ctx);
}
