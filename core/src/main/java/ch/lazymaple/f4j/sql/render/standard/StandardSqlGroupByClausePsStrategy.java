package ch.lazymaple.f4j.sql.render.standard;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.COMMA;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.query.GroupBy;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.GroupByClausePsStrategy;

public class StandardSqlGroupByClausePsStrategy implements GroupByClausePsStrategy {
    @Override
    public PreparedStatementSpec handle(GroupBy clause, AstToPreparedStatementSpecVisitor renderer, AstContext ctx) {
        return renderer.spec()
                .join(
                        COMMA,
                        clause.groupingExpressions().stream()
                                .map(expression -> expression.accept(renderer, ctx))
                                .toList())
                .build();
    }
}
