package ch.lazymaple.f4j.sql.render.strategy;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.dml.InsertData.InsertSource;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

public interface InsertSourcePsStrategy {
    PreparedStatementSpec handle(InsertSource insertSource, Visitor<PreparedStatementSpec> visitor, AstContext ctx);
}
