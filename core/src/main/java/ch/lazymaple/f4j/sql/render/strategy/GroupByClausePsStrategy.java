package ch.lazymaple.f4j.sql.render.strategy;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.query.GroupBy;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

public interface GroupByClausePsStrategy {
    PreparedStatementSpec handle(GroupBy groupBy, Visitor<PreparedStatementSpec> visitor, AstContext ctx);
}
