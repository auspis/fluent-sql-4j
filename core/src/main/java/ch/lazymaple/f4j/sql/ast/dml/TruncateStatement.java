package ch.lazymaple.f4j.sql.ast.dml;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.TableIdentifier;
import ch.lazymaple.f4j.sql.ast.Visitor;

public record TruncateStatement(TableIdentifier table) implements DataManipulationStatement {

    @Override
    public <T> T accept(Visitor<T> visitor, AstContext ctx) {
        return visitor.visit(this, ctx);
    }

    public static TruncateStatementBuilder builder() {
        return new TruncateStatementBuilder();
    }

    public static class TruncateStatementBuilder {
        private TableIdentifier table;

        public TruncateStatementBuilder table(TableIdentifier table) {
            this.table = table;
            return this;
        }

        public TruncateStatement build() {
            return new TruncateStatement(table);
        }
    }
}
