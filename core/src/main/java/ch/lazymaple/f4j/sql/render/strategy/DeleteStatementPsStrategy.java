package ch.lazymaple.f4j.sql.render.strategy;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.dml.DeleteStatement;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

public interface DeleteStatementPsStrategy {
    PreparedStatementSpec handle(
            DeleteStatement deleteStatement, Visitor<PreparedStatementSpec> visitor, AstContext ctx);
}
