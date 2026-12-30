package ch.lazymaple.f4j.sql.ast.dml;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitable;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReferenceUtil;
import ch.lazymaple.f4j.sql.ast.expression.ScalarExpression;

public record UpdateItem(ColumnReference column, ScalarExpression value) implements Visitable {

    public static UpdateItem of(String column, ScalarExpression value) {
        return new UpdateItem(ColumnReferenceUtil.createValidated(column), value);
    }

    @Override
    public <T> T accept(Visitor<T> visitor, AstContext ctx) {
        return visitor.visit(this, ctx);
    }
}
