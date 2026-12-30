package ch.lazymaple.f4j.sql.ast.dml;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.expression.TableExpression;
import ch.lazymaple.f4j.sql.ast.query.Where;

public record DeleteStatement(TableExpression table, Where where) implements DataManipulationStatement {

    public DeleteStatement {
        if (where == null) where = Where.nullObject();
    }

    @Override
    public <T> T accept(Visitor<T> visitor, AstContext ctx) {
        return visitor.visit(this, ctx);
    }

    public static DeleteStatementBuilder builder() {
        return new DeleteStatementBuilder();
    }

    public static class DeleteStatementBuilder {
        private TableExpression table;
        private Where where;

        public DeleteStatementBuilder table(TableExpression table) {
            this.table = table;
            return this;
        }

        public DeleteStatementBuilder where(Where where) {
            this.where = where;
            return this;
        }

        public DeleteStatement build() {
            return new DeleteStatement(table, where);
        }
    }
}
