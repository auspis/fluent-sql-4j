package ch.lazymaple.f4j.sql.ast.function;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.SqlSyntax;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.expression.Literal;
import ch.lazymaple.f4j.sql.ast.expression.ScalarExpression;

public record UnaryNumeric(FunctionName functionName, ScalarExpression numericExpression) implements FunctionCall {

    public enum FunctionName implements SqlSyntax {
        ABS,
        CEIL,
        FLOOR,
        SQRT;

        @Override
        public String sql() {
            return name();
        }
    }

    public static UnaryNumeric abs(Number value) {
        return abs(Literal.of(value));
    }

    public static UnaryNumeric abs(ScalarExpression numericExpression) {
        return new UnaryNumeric(FunctionName.ABS, numericExpression);
    }

    public static UnaryNumeric ceil(Number value) {
        return ceil(Literal.of(value));
    }

    public static UnaryNumeric ceil(ScalarExpression numericExpression) {
        return new UnaryNumeric(FunctionName.CEIL, numericExpression);
    }

    public static UnaryNumeric floor(Number value) {
        return floor(Literal.of(value));
    }

    public static UnaryNumeric floor(ScalarExpression numericExpression) {
        return new UnaryNumeric(FunctionName.FLOOR, numericExpression);
    }

    public static UnaryNumeric sqrt(Number value) {
        return sqrt(Literal.of(value));
    }

    public static UnaryNumeric sqrt(ScalarExpression numericExpression) {
        return new UnaryNumeric(FunctionName.SQRT, numericExpression);
    }

    @Override
    public <T> T accept(Visitor<T> visitor, AstContext ctx) {
        return visitor.visit(this, ctx);
    }
}
