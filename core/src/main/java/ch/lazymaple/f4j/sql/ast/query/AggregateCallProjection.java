package ch.lazymaple.f4j.sql.ast.query;

import ch.lazymaple.f4j.sql.ast.Alias;
import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.function.AggregateCall;

/**
 * Represents a projection with an {@link AggregateCall}.
 *
 * <p>This is a specialized version of {@link AggregateExpressionProjection} specifically for
 * {@link AggregateCall} expressions (COUNT, SUM, AVG, MAX, MIN, and their variants like
 * COUNT(DISTINCT ...)).
 *
 * <p>Example:
 * <pre>
 *   SELECT COUNT(*) AS cnt, SUM(amount) AS total
 *   // -> AggregateCallProjection for COUNT(*) and SUM(amount)
 * </pre>
 */
public class AggregateCallProjection extends AggregateExpressionProjection {

    public AggregateCallProjection(AggregateCall expression) {
        super(expression);
    }

    public AggregateCallProjection(AggregateCall expression, String as) {
        super(expression, as);
    }

    public AggregateCallProjection(AggregateCall expression, Alias as) {
        super(expression, as);
    }

    @Override
    public <T> T accept(Visitor<T> visitor, AstContext ctx) {
        return visitor.visit(this, ctx);
    }
}
