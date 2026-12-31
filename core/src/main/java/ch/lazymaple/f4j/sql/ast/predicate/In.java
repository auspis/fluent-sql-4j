package ch.lazymaple.f4j.sql.ast.predicate;

import java.util.List;
import java.util.stream.Stream;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.expression.ValueExpression;

/**
 * Represents an IN predicate: {@code expression IN (value1, value2, ...)}.
 *
 * <p>Both the expression and all values in the list must be {@link ValueExpression
 * value-producing expressions}, as IN requires comparable values.
 */
public record In(ValueExpression expression, List<ValueExpression> values) implements Predicate {

    public In(ValueExpression expression, ValueExpression... values) {
        this(expression, Stream.of(values).toList());
    }

    @Override
    public <T> T accept(Visitor<T> visitor, AstContext ctx) {
        return visitor.visit(this, ctx);
    }
}
