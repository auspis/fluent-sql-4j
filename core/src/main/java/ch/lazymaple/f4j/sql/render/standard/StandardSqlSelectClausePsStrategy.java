package ch.lazymaple.f4j.sql.render.standard;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.COMMA;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.STAR;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.query.Select;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.SelectClausePsStrategy;

public class StandardSqlSelectClausePsStrategy implements SelectClausePsStrategy {
    @Override
    public PreparedStatementSpec handle(Select select, AstToPreparedStatementSpecVisitor renderer, AstContext ctx) {
        if (select.projections().isEmpty()) {
            return renderer.spec().syntax(STAR).build();
        }
        return renderer.spec()
                .join(
                        COMMA,
                        select.projections().stream()
                                .map(projection -> projection.accept(renderer, ctx))
                                .toList())
                .build();
    }
}
