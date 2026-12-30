package ch.lazymaple.f4j.sql.render.strategy;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.TableIdentifier;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

public interface TablePsStrategy {
    PreparedStatementSpec handle(TableIdentifier table, Visitor<PreparedStatementSpec> visitor, AstContext ctx);
}
