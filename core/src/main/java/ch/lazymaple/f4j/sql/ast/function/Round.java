package ch.lazymaple.f4j.sql.ast.function;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.expression.Literal;
import ch.lazymaple.f4j.sql.ast.expression.NullScalarExpression;
import ch.lazymaple.f4j.sql.ast.expression.ScalarExpression;

public record Round(ScalarExpression numericExpression, ScalarExpression decimalPlaces) implements FunctionCall {

    public static Round of(Number value) {
        return new Round(Literal.of(value), new NullScalarExpression());
    }

    public static Round of(Number value, Number decimalPlaces) {
        return new Round(Literal.of(value), Literal.of(decimalPlaces));
    }

    public static Round of(ScalarExpression numericExpression) {
        return new Round(numericExpression, new NullScalarExpression());
    }

    public static Round of(ScalarExpression numericExpression, int number) {
        return new Round(numericExpression, Literal.of(number));
    }

    @Override
    public <T> T accept(Visitor<T> visitor, AstContext ctx) {
        return visitor.visit(this, ctx);
    }
}
