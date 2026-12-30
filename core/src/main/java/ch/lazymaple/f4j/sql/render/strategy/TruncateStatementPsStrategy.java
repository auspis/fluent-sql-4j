package ch.lazymaple.f4j.sql.render.strategy;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.dml.TruncateStatement;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

public interface TruncateStatementPsStrategy {
    PreparedStatementSpec handle(
            TruncateStatement truncateStatement, Visitor<PreparedStatementSpec> visitor, AstContext ctx);
}
