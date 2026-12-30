package ch.lazymaple.f4j.sql.ast.function;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.expression.ScalarExpression;

public record DateArithmetic(Operation operation, ScalarExpression dateExpression, Interval interval)
        implements FunctionCall {

    public enum Operation {
        ADDITION,
        SUBTRACTION
    }

    public static DateArithmetic addition(ScalarExpression dateExpression, Interval interval) {
        return new DateArithmetic(Operation.ADDITION, dateExpression, interval);
    }

    public static DateArithmetic subtraction(ScalarExpression dateExpression, Interval interval) {
        return new DateArithmetic(Operation.SUBTRACTION, dateExpression, interval);
    }

    public boolean isAddition() {
        return operation == Operation.ADDITION;
    }

    @Override
    public <T> T accept(Visitor<T> visitor, AstContext ctx) {
        return visitor.visit(this, ctx);
    }
}
