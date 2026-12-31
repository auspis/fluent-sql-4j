package ch.lazymaple.f4j.sql.render.standard;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.function.CustomFunctionCall;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.CustomFunctionCallPsStrategy;

/**
 * Standard SQL strategy for rendering custom function calls in prepared statements.
 * <p>
 * This strategy handles custom functions without any special options or dialect-specific
 * syntax. It simply renders the function name followed by parentheses containing
 * the comma-separated arguments.
 */
public class StandardSqlCustomFunctionCallPsStrategy implements CustomFunctionCallPsStrategy {

    @Override
    public PreparedStatementSpec handle(
            CustomFunctionCall functionCall, AstToPreparedStatementSpecVisitor astToPsSpecVisitor, AstContext ctx) {
        List<Object> allParams = new ArrayList<>();

        String args = functionCall.arguments().stream()
                .map(arg -> {
                    PreparedStatementSpec argDto = arg.accept(astToPsSpecVisitor, ctx);
                    allParams.addAll(argDto.parameters());
                    return argDto.sql();
                })
                .collect(Collectors.joining(", "));

        String sql = functionCall.functionName().term().sql(astToPsSpecVisitor.getIdentifierQuoting()::quote) + "("
                + args + ")";
        return new PreparedStatementSpec(sql, allParams);
    }
}
