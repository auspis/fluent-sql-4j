package ch.lazymaple.f4j.sql.render.standard;

import java.util.List;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.function.AggregateCall;
import ch.lazymaple.f4j.sql.ast.function.AggregateCallImpl;
import ch.lazymaple.f4j.sql.ast.function.CountDistinct;
import ch.lazymaple.f4j.sql.ast.function.CountStar;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.AggregateCallPsStrategy;

public class StandardSqlAggregateCallPsStrategy implements AggregateCallPsStrategy {
    @Override
    public PreparedStatementSpec handle(
            AggregateCall aggregateCall, Visitor<PreparedStatementSpec> renderer, AstContext ctx) {
        return switch (aggregateCall) {
            case AggregateCallImpl e -> {
                String functionName = e.operator().name();
                PreparedStatementSpec argResult =
                        e.expression() == null ? null : e.expression().accept(renderer, ctx);
                String argumentSql = argResult == null ? "*" : argResult.sql();
                List<Object> params = argResult == null ? List.of() : argResult.parameters();
                String sql = functionName + "(" + argumentSql + ")";
                yield new PreparedStatementSpec(sql, params);
            }
            case CountDistinct e -> {
                PreparedStatementSpec argResult = e.expression().accept(renderer, ctx);
                String sql = "COUNT(DISTINCT " + argResult.sql() + ")";
                yield new PreparedStatementSpec(sql, argResult.parameters());
            }
            case CountStar e -> {
                yield new PreparedStatementSpec("COUNT(*)", List.of());
            }
            default -> throw new UnsupportedOperationException("Unknown aggregate function: " + aggregateCall);
        };
    }
}
