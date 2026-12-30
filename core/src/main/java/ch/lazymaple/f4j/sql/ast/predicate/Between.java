package ch.lazymaple.f4j.sql.ast.predicate;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.expression.ValueExpression;

/**
 * Represents a BETWEEN predicate: {@code expression BETWEEN startExpression AND endExpression}.
 *
 * <p>All three expressions must be {@link ValueExpression value-producing expressions}, as BETWEEN
 * requires comparable values.
 */
public record Between(ValueExpression testExpression, ValueExpression startExpression, ValueExpression endExpression)
        implements Predicate {

    @Override
    public <T> T accept(Visitor<T> visitor, AstContext ctx) {
        return visitor.visit(this, ctx);
    }
}
