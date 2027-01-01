package ch.lazymaple.f4j.sql.ast.ddl;

import java.util.List;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.TableIdentifier;
import ch.lazymaple.f4j.sql.ast.Visitable;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.ddl.ConstraintDefinition.PrimaryKeyDefinition;
import ch.lazymaple.f4j.sql.ast.ddl.ConstraintDefinition.UniqueConstraintDefinition;
import ch.lazymaple.f4j.sql.ast.expression.TableExpression;

public record TableDefinition(
        TableExpression table,
        List<ColumnDefinition> columns,
        PrimaryKeyDefinition primaryKey,
        List<ConstraintDefinition> constraints)
        implements Visitable {

    @Override
    public <T> T accept(Visitor<T> visitor, AstContext ctx) {
        return visitor.visit(this, ctx);
    }

    public static TableDefinitionBuilder builder() {
        return new TableDefinitionBuilder();
    }

    public static TableDefinition nullObject() {
        return new TableDefinition(null, List.of(), null, List.of());
    }

    public static class TableDefinitionBuilder {
        private TableExpression table;
        private List<ColumnDefinition> columns = List.of();
        private PrimaryKeyDefinition primaryKey;
        private List<ConstraintDefinition> constraints = List.of();

        public TableDefinitionBuilder table(TableExpression table) {
            this.table = table;
            return this;
        }

        public TableDefinitionBuilder columns(List<ColumnDefinition> columns) {
            this.columns = columns != null ? List.copyOf(columns) : List.of();
            return this;
        }

        public TableDefinitionBuilder column(ColumnDefinition column) {
            List<ColumnDefinition> newColumns = new java.util.ArrayList<>(this.columns);
            newColumns.add(column);
            this.columns = List.copyOf(newColumns);
            return this;
        }

        public TableDefinitionBuilder primaryKey(PrimaryKeyDefinition primaryKey) {
            this.primaryKey = primaryKey;
            return this;
        }

        public TableDefinitionBuilder primaryKey(List<String> columns) {
            this.primaryKey = new PrimaryKeyDefinition(columns.toArray(new String[0]));
            return this;
        }

        public TableDefinitionBuilder constraints(List<ConstraintDefinition> constraints) {
            this.constraints = constraints != null ? List.copyOf(constraints) : List.of();
            return this;
        }

        public TableDefinitionBuilder constraint(ConstraintDefinition constraint) {
            List<ConstraintDefinition> newConstraints = new java.util.ArrayList<>(this.constraints);
            newConstraints.add(constraint);
            this.constraints = List.copyOf(newConstraints);
            return this;
        }

        public TableDefinitionBuilder unique(List<String> columns) {
            UniqueConstraintDefinition unique = new UniqueConstraintDefinition(columns.toArray(new String[0]));
            return constraint(unique);
        }

        public TableDefinition build() {
            return new TableDefinition(table, columns, primaryKey, constraints);
        }

        public TableDefinitionBuilder name(String value) {
            return table(new TableIdentifier(value));
        }
    }
}
