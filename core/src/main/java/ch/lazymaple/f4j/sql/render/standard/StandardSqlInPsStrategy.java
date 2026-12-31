package ch.lazymaple.f4j.sql.render.standard;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.CLOSE;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.COMMA;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.IN;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.predicate.In;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.InPsStrategy;

public class StandardSqlInPsStrategy implements InPsStrategy {
    @Override
    public PreparedStatementSpec handle(In in, AstToPreparedStatementSpecVisitor renderer, AstContext ctx) {
        return renderer.spec()
                .append(in.expression().accept(renderer, ctx))
                .syntax(IN)
                .join(
                        COMMA,
                        in.values().stream()
                                .map(value -> value.accept(renderer, ctx))
                                .toList())
                .syntax(CLOSE)
                .build();
    }
}
