package ch.lazymaple.f4j.sql.ast.expression;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;

public record ExceptExpression(SetExpression left, SetExpression right, boolean distinct) implements SetExpression {

    public static ExceptExpression except(SetExpression left, SetExpression right) {
        return new ExceptExpression(left, right, true);
    }

    public static ExceptExpression exceptAll(SetExpression left, SetExpression right) {
        return new ExceptExpression(left, right, false);
    }

    @Override
    public <T> T accept(Visitor<T> visitor, AstContext ctx) {
        return visitor.visit(this, ctx);
    }
}
