package ch.lazymaple.f4j.sql.ast.predicate;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.expression.ValueExpression;

/**
 * Represents an IS NULL predicate: {@code expression IS NULL}.
 *
 * <p>Accepts {@link ValueExpression value-producing expressions}, which includes:
 * <ul>
 *   <li>Scalar expressions: columns, literals, functions
 *   <li>Aggregate expressions: COUNT, SUM, AVG, etc. (in GROUP BY context)
 * </ul>
 *
 * <p>Example SQL:
 * <pre>
 *   WHERE email IS NULL
 *   HAVING COUNT(*) IS NULL
 * </pre>
 */
public record IsNull(ValueExpression expression) implements Predicate {

    @Override
    public <T> T accept(Visitor<T> visitor, AstContext ctx) {
        return visitor.visit(this, ctx);
    }
}
