package ch.lazymaple.f4j.sql.render.standard;

import ch.lazymaple.f4j.sql.ast.Alias;
import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.AsPsStrategy;

public class StandardSqlAsPsStrategy implements AsPsStrategy {
    @Override
    public PreparedStatementSpec handle(Alias as, AstToPreparedStatementSpecVisitor renderer, AstContext ctx) {
        return renderer.spec().name(as.name()).build();
    }
}
