package ch.lazymaple.f4j.sql.render.standard;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.CLOSE;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.COMMA;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.OPEN;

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
        return astToPsSpecVisitor
                .spec()
                .term(functionCall.functionName().term())
                .syntax(OPEN)
                .join(
                        COMMA,
                        functionCall.arguments().stream()
                                .map(argument -> argument.accept(astToPsSpecVisitor, ctx))
                                .toList())
                .syntax(CLOSE)
                .build();
    }
}
