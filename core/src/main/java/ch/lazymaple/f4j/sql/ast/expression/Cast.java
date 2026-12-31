package ch.lazymaple.f4j.sql.ast.expression;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.ddl.DataType;
import ch.lazymaple.f4j.sql.ast.function.FunctionCall;

public record Cast(ScalarExpression expression, DataType dataType) implements FunctionCall {

    public static Cast of(ScalarExpression expression, DataType dataType) {
        return new Cast(expression, dataType);
    }

    @Override
    public <T> T accept(Visitor<T> visitor, AstContext ctx) {
        return visitor.visit(this, ctx);
    }
}
