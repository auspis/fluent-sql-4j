package ch.lazymaple.f4j.sql.ast.expression;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;

public record ColumnReference(String table, String column) implements ScalarExpression {

    public static ColumnReference of(String table, String name) {
        return new ColumnReference(table, name);
    }

    public static ColumnReference star() {
        return new ColumnReference("", "*");
    }

    @Override
    public <T> T accept(Visitor<T> visitor, AstContext ctx) {
        return visitor.visit(this, ctx);
    }
}
