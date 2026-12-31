package ch.lazymaple.f4j.sql.render.standard;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.CLOSE;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.COUNT_DISTINCT;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.COUNT_STAR;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.OPEN;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.STAR;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.function.AggregateCall;
import ch.lazymaple.f4j.sql.ast.function.AggregateCallImpl;
import ch.lazymaple.f4j.sql.ast.function.CountDistinct;
import ch.lazymaple.f4j.sql.ast.function.CountStar;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.AggregateCallPsStrategy;

public class StandardSqlAggregateCallPsStrategy implements AggregateCallPsStrategy {
    @Override
    public PreparedStatementSpec handle(
            AggregateCall aggregateCall, AstToPreparedStatementSpecVisitor renderer, AstContext ctx) {
        return switch (aggregateCall) {
            case AggregateCallImpl e ->
                renderer.spec()
                        .syntax(e.operator())
                        .syntax(OPEN)
                        .append(
                                e.expression() == null
                                        ? renderer.spec().syntax(STAR).build()
                                        : e.expression().accept(renderer, ctx))
                        .syntax(CLOSE)
                        .build();
            case CountDistinct e ->
                renderer.spec()
                        .syntax(COUNT_DISTINCT)
                        .append(e.expression().accept(renderer, ctx))
                        .syntax(CLOSE)
                        .build();
            case CountStar e -> renderer.spec().syntax(COUNT_STAR).build();
            default -> throw new UnsupportedOperationException("Unknown aggregate function: " + aggregateCall);
        };
    }
}
