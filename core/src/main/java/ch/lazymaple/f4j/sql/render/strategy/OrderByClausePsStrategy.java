package ch.lazymaple.f4j.sql.render.strategy;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.query.OrderBy;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

public interface OrderByClausePsStrategy {
    PreparedStatementSpec handle(OrderBy orderBy, AstToPreparedStatementSpecVisitor visitor, AstContext ctx);
}
