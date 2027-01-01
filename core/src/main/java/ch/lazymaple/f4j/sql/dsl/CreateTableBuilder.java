package ch.lazymaple.f4j.sql.dsl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import ch.lazymaple.f4j.sql.ast.ddl.ColumnDefinition;
import ch.lazymaple.f4j.sql.ast.ddl.ConstraintDefinition;
import ch.lazymaple.f4j.sql.ast.ddl.ConstraintDefinition.NotNullConstraintDefinition;
import ch.lazymaple.f4j.sql.ast.ddl.ConstraintDefinition.PrimaryKeyDefinition;
import ch.lazymaple.f4j.sql.ast.ddl.CreateTableStatement;
import ch.lazymaple.f4j.sql.ast.ddl.DataType;
import ch.lazymaple.f4j.sql.ast.ddl.ReferencesItem;
import ch.lazymaple.f4j.sql.ast.ddl.TableDefinition;
import ch.lazymaple.f4j.sql.ast.predicate.Predicate;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpecFactory;

/** Creates a table: {@code dsl.createTable("users").column("id").integer().primaryKey("id")}. */
public abstract class CreateTableBuilder<
        SELF extends CreateTableBuilder<SELF, COLUMN>, COLUMN extends ColumnBuilder<COLUMN, SELF>> {

    private TableDefinition.TableDefinitionBuilder definitionBuilder;
    private List<ColumnDefinition> columns = new ArrayList<>();
    private PreparedStatementSpecFactory specFactory;

    protected CreateTableBuilder(PreparedStatementSpecFactory specFactory, String tableName) {
        this.specFactory = specFactory;
        this.definitionBuilder = TableDefinition.builder().name(tableName);
    }

    /** Starts a column of the table: {@code .column("email").varchar(100)}. */
    public abstract COLUMN column(String columnName);

    @SuppressWarnings("unchecked")
    protected SELF self() {
        return (SELF) this;
    }

    /**
     * Adds a PRIMARY KEY constraint with the specified column names.
     *
     * @param columnNames the names of columns to include in the primary key
     * @return this builder instance
     * @throws IllegalArgumentException if columnNames is empty
     */
    public SELF primaryKey(String... columnNames) {
        if (columnNames == null || columnNames.length == 0) {
            throw new IllegalArgumentException("Column names cannot be empty in primaryKey()");
        }
        definitionBuilder = definitionBuilder.primaryKey(new PrimaryKeyDefinition(List.of(columnNames)));
        return self();
    }

    public SELF columnIntegerPrimaryKey(String columnName) {
        ColumnDefinition columnDef = ColumnDefinition.builder()
                .name(columnName)
                .type(DataType.integer())
                .notNullConstraint(new NotNullConstraintDefinition())
                .build();

        addColumn(columnDef);
        return primaryKey(columnName);
    }

    public SELF columnStringPrimaryKey(String columnName, int length) {
        ColumnDefinition columnDef = ColumnDefinition.builder()
                .name(columnName)
                .type(DataType.varchar(length))
                .notNullConstraint(new NotNullConstraintDefinition())
                .build();

        addColumn(columnDef);
        return primaryKey(columnName);
    }

    public SELF columnTimestampNotNull(String columnName) {
        ColumnDefinition columnDef = ColumnDefinition.builder()
                .name(columnName)
                .type(DataType.timestamp())
                .notNullConstraint(new NotNullConstraintDefinition())
                .build();

        addColumn(columnDef);
        return self();
    }

    public SELF columnVarcharNotNull(String columnName, int length) {
        ColumnDefinition columnDef = ColumnDefinition.builder()
                .name(columnName)
                .type(DataType.varchar(length))
                .notNullConstraint(new NotNullConstraintDefinition())
                .build();

        addColumn(columnDef);
        return self();
    }

    public SELF columnDecimalNotNull(String columnName, int precision, int scale) {
        ColumnDefinition columnDef = ColumnDefinition.builder()
                .name(columnName)
                .type(DataType.decimal(precision, scale))
                .notNullConstraint(new NotNullConstraintDefinition())
                .build();

        addColumn(columnDef);
        return self();
    }

    void addColumn(ColumnDefinition column) {
        // replace existing column with same name if present
        columns.removeIf(c -> c.name().equals(column.name()));
        columns.add(column);
    }

    /**
     * Adds a UNIQUE constraint with the specified columns.
     *
     * @param columns the names of columns to include in the unique constraint (cannot be empty)
     * @return this builder instance
     * @throws IllegalArgumentException if columns is empty
     */
    public SELF unique(String... columns) {
        if (columns == null || columns.length == 0) {
            throw new IllegalArgumentException("Column names cannot be empty in unique()");
        }
        return constraint(new ConstraintDefinition.UniqueConstraintDefinition(columns));
    }

    /**
     * Adds a foreign key constraint on the specified column referencing another table.
     *
     * @param column the column name to which the foreign key applies (cannot be null)
     * @param refTable the referenced table name (cannot be null)
     * @param refColumns the referenced column names (at least one required)
     * @return this builder instance
     * @throws IllegalArgumentException if column or refTable is null, or refColumns is empty
     */
    public SELF foreignKey(String column, String refTable, String... refColumns) {
        if (column == null) {
            throw new IllegalArgumentException("Column name cannot be null in foreignKey()");
        }
        if (refTable == null) {
            throw new IllegalArgumentException("Referenced table name cannot be null in foreignKey()");
        }
        if (refColumns == null || refColumns.length == 0) {
            throw new IllegalArgumentException("Referenced column names cannot be empty in foreignKey()");
        }
        return constraint(new ConstraintDefinition.ForeignKeyConstraintDefinition(
                List.of(column), new ReferencesItem(refTable, refColumns)));
    }

    /**
     * Adds a CHECK constraint with the specified predicate expression.
     *
     * @param expr the predicate to check (cannot be null)
     * @return this builder instance
     * @throws IllegalArgumentException if expr is null
     */
    public SELF check(Predicate expr) {
        if (expr == null) {
            throw new IllegalArgumentException("Predicate cannot be null in check()");
        }
        return constraint(new ConstraintDefinition.CheckConstraintDefinition(expr));
    }

    /**
     * Marks the specified column with a NOT NULL constraint.
     *
     * @param columnName the name of the column to mark as NOT NULL (cannot be null)
     * @return this builder instance
     * @throws IllegalArgumentException if columnName is null, empty, or column does not exist
     */
    public SELF notNullColumn(String columnName) {
        if (columnName == null || columnName.trim().isEmpty()) {
            throw new IllegalArgumentException("Column name cannot be null or empty in notNullColumn()");
        }
        for (int i = 0; i < columns.size(); i++) {
            ColumnDefinition c = columns.get(i);
            if (c.name().equals(columnName)) {
                ColumnDefinition updated = ColumnDefinition.builder()
                        .name(c.name())
                        .type(c.type())
                        .notNullConstraint(new NotNullConstraintDefinition())
                        .defaultConstraint(c.defaultConstraint())
                        .build();

                columns.set(i, updated);
                // columns list updated; will be applied once during build()
                return self();
            }
        }
        throw new IllegalArgumentException("Column not found: " + columnName);
    }

    /** Adds a constraint to the table, also one that a single dialect has. */
    protected SELF constraint(ConstraintDefinition constraintDefinition) {
        definitionBuilder = definitionBuilder.constraint(constraintDefinition);
        return self();
    }

    public PreparedStatement build(Connection connection) throws SQLException {
        TableDefinition.TableDefinitionBuilder finalBuilder = definitionBuilder;
        if (!columns.isEmpty()) {
            finalBuilder = finalBuilder.columns(columns);
        }
        CreateTableStatement statement = new CreateTableStatement(finalBuilder.build());
        PreparedStatementSpec spec = specFactory.create(statement);
        return PsUtil.preparedStatement(spec, connection);
    }
}
