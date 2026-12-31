package ch.lazymaple.f4j.sql.postgresql.render;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.function.CustomFunctionCall;
import ch.lazymaple.f4j.sql.postgresql.render.PostgreSqlFunctionCallNames.Options;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlCustomFunctionCallPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.CustomFunctionCallPsStrategy;

/**
 * PostgreSQL-aware rendering for custom function calls.
 */
public final class PostgreSqlCustomFunctionCallPsStrategy implements CustomFunctionCallPsStrategy {

    private final CustomFunctionCallPsStrategy fallback = new StandardSqlCustomFunctionCallPsStrategy();

    @Override
    public PreparedStatementSpec handle(
            CustomFunctionCall functionCall, AstToPreparedStatementSpecVisitor astToPsSpecVisitor, AstContext ctx) {
        String name = functionCall.functionName().toUpperCase();
        return switch (name) {
            case PostgreSqlFunctionCallNames.STRING_AGG -> renderStringAgg(functionCall, astToPsSpecVisitor, ctx);
            case PostgreSqlFunctionCallNames.ARRAY_AGG, PostgreSqlFunctionCallNames.JSONB_AGG ->
                renderAggregateWithOrdering(functionCall, astToPsSpecVisitor, ctx);
            default -> fallback.handle(functionCall, astToPsSpecVisitor, ctx);
        };
    }

    private PreparedStatementSpec renderStringAgg(
            CustomFunctionCall functionCall, AstToPreparedStatementSpecVisitor visitor, AstContext ctx) {
        PreparedStatementSpec valueSpec = functionCall.arguments().getFirst().accept(visitor, ctx);
        List<Object> params = new ArrayList<>(valueSpec.parameters());

        Map<String, Object> options = functionCall.options();
        boolean distinct = Boolean.TRUE.equals(options.get(Options.DISTINCT));
        String orderBy = (String) options.get(Options.ORDER_BY);
        String separator = (String) options.getOrDefault(Options.SEPARATOR, ",");

        StringBuilder sql = new StringBuilder("STRING_AGG(");
        if (distinct) {
            sql.append("DISTINCT ");
        }
        sql.append(valueSpec.sql()).append(", ?");
        if (orderBy != null) {
            sql.append(" ORDER BY ").append(orderBy);
        }
        sql.append(")");

        params.add(separator);
        return new PreparedStatementSpec(sql.toString(), params);
    }

    private PreparedStatementSpec renderAggregateWithOrdering(
            CustomFunctionCall functionCall, AstToPreparedStatementSpecVisitor visitor, AstContext ctx) {
        PreparedStatementSpec valueSpec = functionCall.arguments().getFirst().accept(visitor, ctx);
        List<Object> params = new ArrayList<>(valueSpec.parameters());

        Map<String, Object> options = functionCall.options();
        boolean distinct = Boolean.TRUE.equals(options.get(Options.DISTINCT));
        String orderBy = (String) options.get(Options.ORDER_BY);

        StringBuilder sql = new StringBuilder(functionCall.functionName()).append("(");
        if (distinct) {
            sql.append("DISTINCT ");
        }
        sql.append(valueSpec.sql());
        if (orderBy != null) {
            sql.append(" ORDER BY ").append(orderBy);
        }
        sql.append(")");

        return new PreparedStatementSpec(sql.toString(), params);
    }
}
