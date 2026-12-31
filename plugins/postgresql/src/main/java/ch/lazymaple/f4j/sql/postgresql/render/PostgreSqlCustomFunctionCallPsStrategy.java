package ch.lazymaple.f4j.sql.postgresql.render;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.function.CustomFunctionCall;
import ch.lazymaple.f4j.sql.ast.function.FunctionName;
import ch.lazymaple.f4j.sql.ast.function.FunctionOptionKeys;
import ch.lazymaple.f4j.sql.ast.query.OrderBy;
import ch.lazymaple.f4j.sql.postgresql.PostgreSqlFunction;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlCustomFunctionCallPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.CustomFunctionCallPsStrategy;

/**
 * PostgreSQL-aware rendering for custom function calls.
 */
public final class PostgreSqlCustomFunctionCallPsStrategy implements CustomFunctionCallPsStrategy {

    private static final FunctionName STRING_AGG = FunctionName.of(PostgreSqlFunction.STRING_AGG);
    private static final Set<FunctionName> AGGREGATES = Set.of(
            STRING_AGG, FunctionName.of(PostgreSqlFunction.ARRAY_AGG), FunctionName.of(PostgreSqlFunction.JSONB_AGG));

    private final CustomFunctionCallPsStrategy fallback = new StandardSqlCustomFunctionCallPsStrategy();

    @Override
    public PreparedStatementSpec handle(
            CustomFunctionCall functionCall, AstToPreparedStatementSpecVisitor astToPsSpecVisitor, AstContext ctx) {
        return AGGREGATES.contains(functionCall.functionName())
                ? renderAggregate(functionCall, astToPsSpecVisitor, ctx)
                : fallback.handle(functionCall, astToPsSpecVisitor, ctx);
    }

    private PreparedStatementSpec renderAggregate(
            CustomFunctionCall functionCall, AstToPreparedStatementSpecVisitor visitor, AstContext ctx) {
        PreparedStatementSpec valueSpec = functionCall.arguments().getFirst().accept(visitor, ctx);
        List<Object> params = new ArrayList<>(valueSpec.parameters());
        Map<String, Object> options = functionCall.options();

        StringBuilder sql = new StringBuilder(
                        functionCall.functionName().term().sql(visitor.getIdentifierQuoting()::quote))
                .append("(");
        if (Boolean.TRUE.equals(options.get(FunctionOptionKeys.DISTINCT))) {
            sql.append("DISTINCT ");
        }
        sql.append(valueSpec.sql());
        if (STRING_AGG.equals(functionCall.functionName())) {
            sql.append(", ?");
            params.add(options.getOrDefault(FunctionOptionKeys.SEPARATOR, ","));
        }
        OrderBy orderBy = (OrderBy) options.get(FunctionOptionKeys.ORDER_BY);
        if (orderBy != null) {
            PreparedStatementSpec orderBySpec = orderBy.accept(visitor, ctx);
            sql.append(" ORDER BY ").append(orderBySpec.sql());
            params.addAll(orderBySpec.parameters());
        }
        sql.append(")");

        return new PreparedStatementSpec(sql.toString(), params);
    }
}
