package ch.lazymaple.f4j.sql.dsl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import ch.lazymaple.f4j.sql.ast.ddl.ColumnDefinition;
import ch.lazymaple.f4j.sql.ast.ddl.ConstraintDefinition.DefaultConstraintDefinition;
import ch.lazymaple.f4j.sql.ast.ddl.ConstraintDefinition.NotNullConstraintDefinition;
import ch.lazymaple.f4j.sql.ast.ddl.DataType;
import ch.lazymaple.f4j.sql.ast.expression.ScalarExpression;
import ch.lazymaple.f4j.sql.ast.predicate.Predicate;

/** Describes a column of a table: {@code .column("email").varchar(100).notNull()}. */
public abstract class ColumnBuilder<
        SELF extends ColumnBuilder<SELF, TABLE>, TABLE extends CreateTableBuilder<TABLE, SELF>> {
    private final TABLE tableBuilder;
    private final ColumnDefinition.ColumnDefinitionBuilder columnBuilder;

    protected ColumnBuilder(TABLE tableBuilder, String columnName) {
        this.tableBuilder = tableBuilder;
        this.columnBuilder = ColumnDefinition.builder().name(columnName);
    }

    @SuppressWarnings("unchecked")
    protected SELF self() {
        return (SELF) this;
    }

    public SELF integer() {
        columnBuilder.type(DataType.integer());
        return self();
    }

    public SELF varchar(int length) {
        columnBuilder.type(DataType.varchar(length));
        return self();
    }

    public SELF date() {
        columnBuilder.type(DataType.date());
        return self();
    }

    public SELF timestamp() {
        columnBuilder.type(DataType.timestamp());
        return self();
    }

    public SELF bool() {
        columnBuilder.type(DataType.bool());
        return self();
    }

    public SELF decimal(int precision, int scale) {
        columnBuilder.type(DataType.decimal(precision, scale));
        return self();
    }

    public SELF notNull() {
        columnBuilder.notNullConstraint(new NotNullConstraintDefinition());
        return self();
    }

    /** The value of the column in the rows that do not give one: {@code defaultValue(Literal.of(0))}. */
    public SELF defaultValue(ScalarExpression value) {
        if (value == null) {
            throw new IllegalArgumentException("Default value cannot be null in defaultValue()");
        }
        columnBuilder.defaultConstraint(new DefaultConstraintDefinition(value));
        return self();
    }

    public SELF column(String nextColumnName) {
        return endColumn().column(nextColumnName);
    }

    public TABLE primaryKey(String... columnNames) {
        return endColumn().primaryKey(columnNames);
    }

    public TABLE unique() {
        ColumnDefinition columnDef = buildAndAdd();
        return tableBuilder.unique(columnDef.name());
    }

    public TABLE foreignKey(String refTable, String... refColumns) {
        ColumnDefinition columnDef = buildAndAdd();
        return tableBuilder.foreignKey(columnDef.name(), refTable, refColumns);
    }

    public TABLE check(Predicate expr) {
        return endColumn().check(expr);
    }

    public PreparedStatement build(Connection connection) throws SQLException {
        return endColumn().build(connection);
    }

    /** Adds the column to its table and goes back to the table. */
    protected TABLE endColumn() {
        buildAndAdd();
        return tableBuilder;
    }

    private ColumnDefinition buildAndAdd() {
        ColumnDefinition columnDef = columnBuilder.build();
        tableBuilder.addColumn(columnDef);
        return columnDef;
    }
}
