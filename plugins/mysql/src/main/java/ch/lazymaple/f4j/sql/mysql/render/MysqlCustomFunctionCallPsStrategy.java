package ch.lazymaple.f4j.sql.mysql.render;

import static ch.lazymaple.f4j.sql.mysql.render.MysqlSyntax.SEPARATOR;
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
        Map<String, Object> options = functionCall.options();
        PreparedStatementSpec.Builder spec = astToPsSpecVisitor
                .spec()
                .term(functionCall.functionName().term())
                .syntax(OPEN);
        if (Boolean.TRUE.equals(options.get(FunctionOptionKeys.DISTINCT))) {
            spec.syntax(DISTINCT);
        }
        spec.join(
                COMMA,
                functionCall.arguments().stream()
                        .map(argument -> argument.accept(astToPsSpecVisitor, ctx))
                        .toList());
        OrderBy orderBy = (OrderBy) options.get(FunctionOptionKeys.ORDER_BY);
        if (orderBy != null) {
            spec.syntax(ORDER_BY).append(orderBy.accept(astToPsSpecVisitor, ctx));
        }
        if (options.containsKey(FunctionOptionKeys.SEPARATOR)) {
            spec.syntax(SEPARATOR).value(options.get(FunctionOptionKeys.SEPARATOR));
        }
        return spec.syntax(CLOSE).build();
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
