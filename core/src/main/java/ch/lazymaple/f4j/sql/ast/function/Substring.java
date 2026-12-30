package ch.lazymaple.f4j.sql.ast.function;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.expression.Literal;
import ch.lazymaple.f4j.sql.ast.expression.NullScalarExpression;
import ch.lazymaple.f4j.sql.ast.expression.ScalarExpression;

public record Substring(ScalarExpression expression, ScalarExpression startPosition, ScalarExpression length)
        implements FunctionCall {

    public static Substring of(ScalarExpression expression, int startPosition) {
        return of(expression, Literal.of(startPosition));
    }

    public static Substring of(ScalarExpression expression, int startPosition, int length) {
        return of(expression, Literal.of(startPosition), Literal.of(length));
    }

    public static Substring of(ScalarExpression expression, ScalarExpression startPosition) {
        return of(expression, startPosition, new NullScalarExpression());
    }

    public static Substring of(ScalarExpression expression, ScalarExpression startPosition, ScalarExpression length) {
        return new Substring(expression, startPosition, length);
    }

    @Override
    public <T> T accept(Visitor<T> visitor, AstContext ctx) {
        return visitor.visit(this, ctx);
    }
}
