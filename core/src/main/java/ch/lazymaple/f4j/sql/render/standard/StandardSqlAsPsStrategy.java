package ch.lazymaple.f4j.sql.render.standard;

import ch.lazymaple.f4j.sql.ast.Alias;
import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.AsPsStrategy;
import java.util.List;

public class StandardSqlAsPsStrategy implements AsPsStrategy {
    @Override
    public PreparedStatementSpec handle(Alias as, Visitor<PreparedStatementSpec> renderer, AstContext ctx) {
        String sql = renderer.getEscapeStrategy().apply(as.name());
        return new PreparedStatementSpec(sql, List.of());
    }
}
