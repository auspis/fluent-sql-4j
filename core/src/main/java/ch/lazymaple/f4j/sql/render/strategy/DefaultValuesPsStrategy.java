package ch.lazymaple.f4j.sql.render.strategy;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.dml.InsertData.DefaultValues;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;

public interface DefaultValuesPsStrategy {
    PreparedStatementSpec handle(
            DefaultValues defaultValues, AstToPreparedStatementSpecVisitor visitor, AstContext ctx);
}
