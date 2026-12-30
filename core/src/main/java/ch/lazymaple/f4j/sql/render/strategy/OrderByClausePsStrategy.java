package ch.lazymaple.f4j.sql.render.strategy;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.query.OrderBy;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

public interface OrderByClausePsStrategy {
    PreparedStatementSpec handle(OrderBy orderBy, Visitor<PreparedStatementSpec> visitor, AstContext ctx);
}
