package ch.lazymaple.f4j.sql.render.standard;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.COMMA;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.query.From;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.FromClausePsStrategy;

public class StandardSqlFromClausePsStrategy implements FromClausePsStrategy {
    @Override
    public PreparedStatementSpec handle(From clause, AstToPreparedStatementSpecVisitor renderer, AstContext ctx) {
        return renderer.spec()
                .join(
                        COMMA,
                        clause.sources().stream()
                                .map(source -> source.accept(renderer, ctx))
                                .toList())
                .build();
    }
}
