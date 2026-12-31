package ch.lazymaple.f4j.sql.render.standard;

import java.util.List;

import ch.lazymaple.f4j.sql.ast.Alias;
import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.AsPsStrategy;

public class StandardSqlAsPsStrategy implements AsPsStrategy {
    @Override
    public PreparedStatementSpec handle(Alias as, Visitor<PreparedStatementSpec> renderer, AstContext ctx) {
        String sql = renderer.getIdentifierQuoting().quote(as.name());
        return new PreparedStatementSpec(sql, List.of());
    }
}
