package ch.lazymaple.f4j.sql.ast.function;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.expression.ScalarExpression;

/**
 * Represents the JSON_EXISTS function from SQL:2016 standard.
 * JSON_EXISTS checks whether a JSON path expression returns any data.
 *
 * <p>Syntax: JSON_EXISTS(json_doc, path [ON ERROR behavior])
 *
 * <p>Example usage:
 * <pre>{@code
 * // Basic usage with defaults
 * JsonExists jsonExists = new JsonExists(
 *     ColumnReference.of("products", "data"),
 *     Literal.of("$.price")
 * );
 *
 * // With error behavior
 * JsonExists withError = new JsonExists(
 *     ColumnReference.of("products", "data"),
 *     Literal.of("$.price"),
 *     BehaviorKind.ERROR
 * );
 * }</pre>
 */
public record JsonExists(ScalarExpression jsonDocument, ScalarExpression path, BehaviorKind onErrorBehavior)
        implements FunctionCall {

    /**
     * Compact constructor that sets default values for null parameters.
     * By default, the database decides what an error gives.
     */
    public JsonExists {
        if (onErrorBehavior == null) {
            onErrorBehavior = BehaviorKind.NONE;
        }
    }

    /**
     * Creates a JsonExists that leaves to the database what an error gives.
     *
     * @param jsonDocument the JSON document expression
     * @param path the JSON path expression
     */
    public JsonExists(ScalarExpression jsonDocument, ScalarExpression path) {
        this(jsonDocument, path, null);
    }

    @Override
    public <T> T accept(Visitor<T> visitor, AstContext ctx) {
        return visitor.visit(this, ctx);
    }
}
