package ch.lazymaple.f4j.sql.render.standard;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.AND;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.BETWEEN;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.predicate.Between;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.BetweenPsStrategy;

public class StandardSqlBetweenPsStrategy implements BetweenPsStrategy {
    @Override
    public PreparedStatementSpec handle(Between between, AstToPreparedStatementSpecVisitor renderer, AstContext ctx) {
        return renderer.spec()
                .append(between.testExpression().accept(renderer, ctx))
                .syntax(BETWEEN)
                .append(between.startExpression().accept(renderer, ctx))
                .syntax(AND)
                .append(between.endExpression().accept(renderer, ctx))
                .build();
    }
}
