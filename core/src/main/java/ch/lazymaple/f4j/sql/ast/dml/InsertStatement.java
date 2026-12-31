package ch.lazymaple.f4j.sql.ast.dml;

import java.util.ArrayList;
import java.util.List;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.dml.InsertData.DefaultValues;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.expression.TableExpression;

public record InsertStatement(TableExpression table, List<ColumnReference> columns, InsertData data)
        implements DataManipulationStatement {
    // TODO: prevent table null
    public InsertStatement {
        if (columns == null) columns = new ArrayList<>();
        if (data == null) data = new DefaultValues();
    }

    @Override
    public <T> T accept(Visitor<T> visitor, AstContext ctx) {
        return visitor.visit(this, ctx);
    }

    public static InsertStatementBuilder builder() {
        return new InsertStatementBuilder();
    }

    public static class InsertStatementBuilder {
        private TableExpression table;
        private List<ColumnReference> columns;
        private InsertData data;

        public InsertStatementBuilder table(TableExpression table) {
            this.table = table;
            return this;
        }

        public InsertStatementBuilder columns(List<ColumnReference> columns) {
            this.columns = columns;
            return this;
        }

        public InsertStatementBuilder data(InsertData data) {
            this.data = data;
            return this;
        }

        public InsertStatement build() {
            return new InsertStatement(table, columns, data);
        }
    }
}
