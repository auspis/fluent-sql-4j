package ch.lazymaple.f4j.sql.mysql.render;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.function.CustomFunctionCall;
import ch.lazymaple.f4j.sql.ast.function.FunctionName;
import ch.lazymaple.f4j.sql.ast.function.FunctionOptionKeys;
import ch.lazymaple.f4j.sql.ast.query.OrderBy;
import ch.lazymaple.f4j.sql.mysql.MysqlFunction;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.CustomFunctionCallPsStrategy;

/**
 * Renders a function call, with the options that GROUP_CONCAT takes:
 * {@code GROUP_CONCAT(DISTINCT `name` ORDER BY `name` DESC SEPARATOR ', ')}.
 */
public class MysqlCustomFunctionCallPsStrategy implements CustomFunctionCallPsStrategy {

    private static final FunctionName GROUP_CONCAT = FunctionName.of(MysqlFunction.GROUP_CONCAT);
    private static final Set<String> GROUP_CONCAT_OPTIONS =
            Set.of(FunctionOptionKeys.DISTINCT, FunctionOptionKeys.ORDER_BY, FunctionOptionKeys.SEPARATOR);

    @Override
    public PreparedStatementSpec handle(
            CustomFunctionCall functionCall, AstToPreparedStatementSpecVisitor astToPsSpecVisitor, AstContext ctx) {
        requireKnownOptions(functionCall);

        List<Object> allParams = new ArrayList<>();
        Map<String, Object> options = functionCall.options();
        StringBuilder sql = new StringBuilder(
                        functionCall.functionName().term().sql(astToPsSpecVisitor.getIdentifierQuoting()::quote))
                .append("(");
        if (Boolean.TRUE.equals(options.get(FunctionOptionKeys.DISTINCT))) {
            sql.append("DISTINCT ");
        }
        sql.append(functionCall.arguments().stream()
                .map(arg -> {
                    PreparedStatementSpec argDto = arg.accept(astToPsSpecVisitor, ctx);
                    allParams.addAll(argDto.parameters());
                    return argDto.sql();
                })
                .collect(Collectors.joining(", ")));
        OrderBy orderBy = (OrderBy) options.get(FunctionOptionKeys.ORDER_BY);
        if (orderBy != null) {
            PreparedStatementSpec orderBySpec = orderBy.accept(astToPsSpecVisitor, ctx);
            sql.append(" ORDER BY ").append(orderBySpec.sql());
            allParams.addAll(orderBySpec.parameters());
        }
        if (options.containsKey(FunctionOptionKeys.SEPARATOR)) {
            sql.append(" SEPARATOR ?");
            allParams.add(options.get(FunctionOptionKeys.SEPARATOR));
        }
        sql.append(")");

        return new PreparedStatementSpec(sql.toString(), allParams);
    }

    private void requireKnownOptions(CustomFunctionCall functionCall) {
        Set<String> knownOptions = GROUP_CONCAT.equals(functionCall.functionName()) ? GROUP_CONCAT_OPTIONS : Set.of();
        functionCall.options().keySet().stream()
                .filter(option -> !knownOptions.contains(option))
                .findFirst()
                .ifPresent(option -> {
                    throw new IllegalArgumentException(
                            "Unknown option '%s' of the function %s".formatted(option, functionCall.functionName()));
                });
    }
}
