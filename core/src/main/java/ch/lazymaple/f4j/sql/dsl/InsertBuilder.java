package ch.lazymaple.f4j.sql.dsl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import ch.lazymaple.f4j.sql.ast.TableIdentifier;
import ch.lazymaple.f4j.sql.ast.dml.InsertData;
import ch.lazymaple.f4j.sql.ast.dml.InsertData.DefaultValues;
import ch.lazymaple.f4j.sql.ast.dml.InsertData.InsertSource;
import ch.lazymaple.f4j.sql.ast.dml.InsertData.InsertValues;
import ch.lazymaple.f4j.sql.ast.dml.InsertStatement;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReferenceUtil;
import ch.lazymaple.f4j.sql.ast.expression.Expression;
import ch.lazymaple.f4j.sql.ast.expression.Literal;
import ch.lazymaple.f4j.sql.ast.expression.ScalarExpression;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpecFactory;

/** Inserts a row, {@code dsl.insertInto("users").set("name", "Ann")}, or the rows of a query. */
public abstract class InsertBuilder<SELF extends InsertBuilder<SELF>> implements StatementBuilder {

    private static final String SET_AND_QUERY = "An INSERT takes its values from set(...) or from one query";

    private final PreparedStatementSpecFactory specFactory;
    private TableIdentifier table;
    private final List<ColumnReference> columns = new ArrayList<>();
    private InsertData data = new DefaultValues();

    protected InsertBuilder(PreparedStatementSpecFactory specFactory, String tableName) {
        if (tableName == null || tableName.trim().isEmpty()) {
            throw new IllegalArgumentException("Table name cannot be null or empty");
        }
        this.specFactory = specFactory;
        this.table = new TableIdentifier(tableName);
    }

    @SuppressWarnings("unchecked")
    protected SELF self() {
        return (SELF) this;
    }

    public SELF defaultValues() {
        this.data = new DefaultValues();
        return self();
    }

    public SELF set(String columnName, String value) {
        return setValue(columnName, value);
    }

    public SELF set(String columnName, Number value) {
        return setValue(columnName, value);
    }

    public SELF set(String columnName, Boolean value) {
        return setValue(columnName, value);
    }

    public SELF set(String columnName, LocalDate value) {
        return setValue(columnName, value);
    }

    public SELF set(String columnName, LocalDateTime value) {
        return setValue(columnName, value);
    }

    /** Sets a column to a value that the database computes: {@code .set("createdAt", new CurrentDateTime())}. */
    public SELF set(String columnName, ScalarExpression expression) {
        if (expression == null) {
            throw new IllegalArgumentException("Expression cannot be null");
        }
        if (data instanceof InsertSource) {
            throw new IllegalStateException(SET_AND_QUERY);
        }
        columns.add(ColumnReferenceUtil.createWithTableReference(table.name(), columnName));

        List<Expression> expressions = getOrCreateExpressionList();
        expressions.add(expression);
        this.data = new InsertValues(expressions);
        return self();
    }

    /** The columns that the rows of a query fill: {@code .columns("id", "name").select(query)}. */
    public InsertColumnsBuilder<SELF> columns(String... columnNames) {
        if (columnNames == null || columnNames.length == 0) {
            throw new IllegalArgumentException("Column names cannot be empty in columns()");
        }
        return new InsertColumnsBuilder<>(
                this,
                Stream.of(columnNames)
                        .map(columnName -> ColumnReferenceUtil.createWithTableReference(table.name(), columnName))
                        .toList());
    }

    SELF insertRows(List<ColumnReference> columns, InsertSource insertSource) {
        if (!this.columns.isEmpty()) {
            throw new IllegalStateException(SET_AND_QUERY);
        }
        this.columns.addAll(columns);
        this.data = insertSource;
        return self();
    }

    private List<Expression> getOrCreateExpressionList() {
        if (data instanceof InsertValues insertValues) {
            return new ArrayList<>(insertValues.valueExpressions());
        }
        return new ArrayList<>();
    }

    private SELF setValue(String columnName, Object value) {
        return set(columnName, value == null ? Literal.ofNull() : LiteralUtil.createLiteral(value));
    }

    /**
     * Builds and returns a PreparedStatement with bound parameters.
     * <p>
     * The returned PreparedStatement is configured to automatically return auto-generated keys
     * (created with {@code Statement.RETURN_GENERATED_KEYS}), allowing you to retrieve
     * database-generated identifiers after execution.
     * <p>
     * <strong>Important:</strong> The caller is responsible for closing the returned
     * PreparedStatement. Use try-with-resources to ensure proper resource cleanup:
     * <pre>{@code
     * try (PreparedStatement preparedStatement =
     *         dsl.insertInto("users").set("name", "John").build(connection)) {
     *     preparedStatement.executeUpdate();
     *     try (ResultSet generatedKeys = preparedStatement.getGeneratedKeys()) {
     *         if (generatedKeys.next()) {
     *             long id = generatedKeys.getLong(1);
     *         }
     *     }
     * }
     * }</pre>
     *
     * @param connection the database connection
     * @return a PreparedStatement configured for auto-generated key retrieval
     * @throws SQLException if a database error occurs
     */
    public PreparedStatement build(Connection connection) throws SQLException {
        return prepare(statement(), connection);
    }

    /** The insert built so far. */
    protected InsertStatement statement() {
        validateState();
        return InsertStatement.builder()
                .table(table)
                .columns(columns)
                .data(data)
                .build();
    }

    /** Prepares an insert that returns the generated keys. */
    protected PreparedStatement prepare(InsertStatement insertStatement, Connection connection) throws SQLException {
        PreparedStatementSpec result = specFactory.create(insertStatement);

        @SuppressWarnings("java:S2095")
        PreparedStatement ps = connection.prepareStatement(result.sql(), Statement.RETURN_GENERATED_KEYS);
        for (int i = 0; i < result.parameters().size(); i++) {
            ps.setObject(i + 1, result.parameters().get(i));
        }
        return ps;
    }

    private void validateState() {
        if (table == null) {
            throw new IllegalStateException("Table must be specified");
        }
        if (!columns.isEmpty() && data instanceof DefaultValues) {
            throw new IllegalStateException("Columns specified but no values provided");
        }
        if (data instanceof InsertValues insertValues) {
            if (!columns.isEmpty()
                    && columns.size() != insertValues.valueExpressions().size()) {
                throw new IllegalStateException(
                        "Number of columns (" + columns.size() + ") does not match number of values ("
                                + insertValues.valueExpressions().size() + ")");
            }
        }
    }
}
