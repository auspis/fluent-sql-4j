package ch.lazymaple.f4j.sql.render.strategy;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.dml.TruncateStatement;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

public interface TruncateStatementPsStrategy {
    PreparedStatementSpec handle(
            TruncateStatement truncateStatement, AstToPreparedStatementSpecVisitor visitor, AstContext ctx);
}
