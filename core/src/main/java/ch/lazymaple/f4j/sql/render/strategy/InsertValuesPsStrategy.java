package ch.lazymaple.f4j.sql.render.strategy;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.dml.InsertData.InsertValues;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

public interface InsertValuesPsStrategy {
    PreparedStatementSpec handle(InsertValues insertValues, Visitor<PreparedStatementSpec> visitor, AstContext ctx);
}
