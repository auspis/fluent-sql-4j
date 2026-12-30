package ch.lazymaple.f4j.sql.render.strategy;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.dml.InsertStatement;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

public interface InsertStatementPsStrategy {
    PreparedStatementSpec handle(
            InsertStatement insertStatement, Visitor<PreparedStatementSpec> visitor, AstContext ctx);
}
