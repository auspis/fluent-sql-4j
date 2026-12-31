package ch.lazymaple.f4j.sql.render.standard;

import java.util.List;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.dml.InsertData.DefaultValues;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.DefaultValuesPsStrategy;

public class StandardSqlDefaultValuesPsStrategy implements DefaultValuesPsStrategy {
    @Override
    public PreparedStatementSpec handle(
            DefaultValues defaultValues, Visitor<PreparedStatementSpec> renderer, AstContext ctx) {
        // For SQL DEFAULT VALUES
        return new PreparedStatementSpec("DEFAULT VALUES", List.of());
    }
}
