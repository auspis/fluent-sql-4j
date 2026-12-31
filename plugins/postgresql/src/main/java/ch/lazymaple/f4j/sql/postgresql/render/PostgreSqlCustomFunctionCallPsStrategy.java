package ch.lazymaple.f4j.sql.postgresql.render;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.CLOSE;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.COMMA;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.DISTINCT;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.OPEN;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.ORDER_BY;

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
            CustomFunctionCall functionCall, AstToPreparedStatementSpecVisitor astToPsSpecVisitor, AstContext ctx) {
        Map<String, Object> options = functionCall.options();
        PreparedStatementSpec.Builder spec = astToPsSpecVisitor
                .spec()
                .term(functionCall.functionName().term())
                .syntax(OPEN);
        if (Boolean.TRUE.equals(options.get(FunctionOptionKeys.DISTINCT))) {
            spec.syntax(DISTINCT);
        }
        spec.append(functionCall.arguments().getFirst().accept(astToPsSpecVisitor, ctx));
        if (STRING_AGG.equals(functionCall.functionName())) {
            spec.syntax(COMMA).value(options.getOrDefault(FunctionOptionKeys.SEPARATOR, ","));
        }
        OrderBy orderBy = (OrderBy) options.get(FunctionOptionKeys.ORDER_BY);
        if (orderBy != null) {
            spec.syntax(ORDER_BY).append(orderBy.accept(astToPsSpecVisitor, ctx));
        }
        return spec.syntax(CLOSE).build();
    }
}
