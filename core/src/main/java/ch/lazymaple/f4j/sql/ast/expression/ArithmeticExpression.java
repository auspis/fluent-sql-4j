package ch.lazymaple.f4j.sql.ast.expression;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;

public interface ArithmeticExpression extends ScalarExpression {

    public static BinaryArithmeticExpression addition(ScalarExpression lhs, ScalarExpression rhs) {
        return new BinaryArithmeticExpression(lhs, ArithmeticOperator.ADDITION, rhs);
    }

    public static BinaryArithmeticExpression subtraction(ScalarExpression lhs, ScalarExpression rhs) {
        return new BinaryArithmeticExpression(lhs, ArithmeticOperator.SUBTRACTION, rhs);
    }

    public static BinaryArithmeticExpression multiplication(ScalarExpression lhs, ScalarExpression rhs) {
        return new BinaryArithmeticExpression(lhs, ArithmeticOperator.MULTIPLICATION, rhs);
    }

    public static BinaryArithmeticExpression division(ScalarExpression lhs, ScalarExpression rhs) {
        return new BinaryArithmeticExpression(lhs, ArithmeticOperator.DIVISION, rhs);
    }

    public static BinaryArithmeticExpression modulo(ScalarExpression lhs, ScalarExpression rhs) {
        return new BinaryArithmeticExpression(lhs, ArithmeticOperator.MODULO, rhs);
    }

    public static UnaryArithmeticExpression negation(ScalarExpression expression) {
        return new UnaryArithmeticExpression(ArithmeticOperator.SUBTRACTION, expression);
    }

    public static record BinaryArithmeticExpression(
            ScalarExpression lhs, ArithmeticOperator operator, ScalarExpression rhs) implements ArithmeticExpression {
        @Override
        public <T> T accept(Visitor<T> visitor, AstContext ctx) {
            return visitor.visit(this, ctx);
        }
    }

    public static record UnaryArithmeticExpression(ArithmeticOperator operator, ScalarExpression expression)
            implements ArithmeticExpression {

        @Override
        public <T> T accept(Visitor<T> visitor, AstContext ctx) {
            return visitor.visit(this, ctx);
        }
    }
}
