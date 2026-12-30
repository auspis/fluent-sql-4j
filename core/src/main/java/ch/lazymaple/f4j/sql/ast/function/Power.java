package ch.lazymaple.f4j.sql.ast.function;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.expression.Literal;
import ch.lazymaple.f4j.sql.ast.expression.ScalarExpression;

public record Power(ScalarExpression base, ScalarExpression exponent) implements FunctionCall {
    public static Power of(Number base, Number exponent) {
        return of(Literal.of(base), Literal.of(exponent));
    }

    public static Power of(ScalarExpression base, Number exponent) {
        return of(base, Literal.of(exponent));
    }

    public static Power of(Number base, ScalarExpression exponent) {
        return of(Literal.of(base), exponent);
    }

    public static Power of(ScalarExpression base, ScalarExpression exponent) {
        return new Power(base, exponent);
    }

    @Override
    public <T> T accept(Visitor<T> visitor, AstContext ctx) {
        return visitor.visit(this, ctx);
    }
}
