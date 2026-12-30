package ch.lazymaple.f4j.sql.ast.function;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.expression.ScalarExpression;

public record Replace(ScalarExpression expression, ScalarExpression oldSubstring, ScalarExpression newSubstring)
        implements FunctionCall {

    @Override
    public <T> T accept(Visitor<T> visitor, AstContext ctx) {
        return visitor.visit(this, ctx);
    }
}
