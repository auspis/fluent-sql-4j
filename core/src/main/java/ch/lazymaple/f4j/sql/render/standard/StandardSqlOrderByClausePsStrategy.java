package ch.lazymaple.f4j.sql.render.standard;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.COMMA;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.query.OrderBy;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.OrderByClausePsStrategy;

public class StandardSqlOrderByClausePsStrategy implements OrderByClausePsStrategy {
    @Override
    public PreparedStatementSpec handle(OrderBy clause, AstToPreparedStatementSpecVisitor renderer, AstContext ctx) {
        return renderer.spec()
                .join(
                        COMMA,
                        clause.sortings().stream()
                                .map(sorting -> sorting.accept(renderer, ctx))
                                .toList())
                .build();
    }
}
