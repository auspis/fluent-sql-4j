package ch.lazymaple.f4j.sql.ast.function;

import java.util.List;
import java.util.Map;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.expression.ScalarExpression;

/**
 * Represents a custom/dialect-specific SQL function call.
 * <p>
 * This node is used for functions that are not part of standard SQL
 * and are specific to a particular database dialect (e.g., MySQL's GROUP_CONCAT,
 * PostgreSQL's STRING_AGG, etc.).
 * <p>
 * The function is represented by:
 * <ul>
 *   <li><b>functionName</b>: The name of the function, one of the database or one that you created</li>
 *   <li><b>arguments</b>: List of scalar expressions as function arguments</li>
 *   <li><b>options</b>: Additional options/modifiers (see {@link FunctionOptionKeys})</li>
 * </ul>
 *
 * @param functionName the name of the custom function
 * @param arguments the list of arguments to the function
 * @param options additional options/modifiers as key-value pairs
 */
public record CustomFunctionCall(
        FunctionName functionName, List<ScalarExpression> arguments, Map<String, Object> options)
        implements ScalarExpression {

    public CustomFunctionCall {
        if (functionName == null) {
            throw new IllegalArgumentException("Function name cannot be null");
        }
        arguments = arguments == null ? List.of() : List.copyOf(arguments);
        options = options == null ? Map.of() : Map.copyOf(options);
    }

    @Override
    public <T> T accept(Visitor<T> visitor, AstContext ctx) {
        return visitor.visit(this, ctx);
    }
}
