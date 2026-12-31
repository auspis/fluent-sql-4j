package ch.lazymaple.f4j.sql.ast.function;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.SqlSyntax;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.expression.ScalarExpression;

public record UnaryString(FunctionName functionName, ScalarExpression expression) implements FunctionCall {

    public enum FunctionName implements SqlSyntax {
        LOWER,
        UPPER;

        @Override
        public String sql() {
            return name();
        }
    }

    public static UnaryString lower(ScalarExpression expression) {
        return new UnaryString(FunctionName.LOWER, expression);
    }

    public static UnaryString upper(ScalarExpression expression) {
        return new UnaryString(FunctionName.UPPER, expression);
    }

    @Override
    public <T> T accept(Visitor<T> visitor, AstContext ctx) {
        return visitor.visit(this, ctx);
    }
}
