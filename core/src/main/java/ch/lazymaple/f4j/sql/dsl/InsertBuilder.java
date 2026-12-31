package ch.lazymaple.f4j.sql.dsl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import ch.lazymaple.f4j.sql.ast.TableIdentifier;
import ch.lazymaple.f4j.sql.ast.dml.InsertData;
import ch.lazymaple.f4j.sql.ast.dml.InsertData.DefaultValues;
import ch.lazymaple.f4j.sql.ast.dml.InsertData.InsertValues;
import ch.lazymaple.f4j.sql.ast.dml.InsertStatement;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReferenceUtil;
import ch.lazymaple.f4j.sql.ast.expression.Expression;
import ch.lazymaple.f4j.sql.ast.expression.Literal;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpecFactory;

public class InsertBuilder implements StatementBuilder {
    private final PreparedStatementSpecFactory specFactory;
    private TableIdentifier table;
    private final List<ColumnReference> columns = new ArrayList<>();
    private InsertData data = new DefaultValues();

    InsertBuilder(PreparedStatementSpecFactory specFactory, String tableName) {
        if (tableName == null || tableName.trim().isEmpty()) {
            throw new IllegalArgumentException("Table name cannot be null or empty");
        }
        this.specFactory = specFactory;
        this.table = new TableIdentifier(tableName);
    }

    public InsertBuilder defaultValues() {
        this.data = new DefaultValues();
        return this;
    }

    public InsertBuilder set(String columnName, String value) {
        return setValue(columnName, value);
    }

    public InsertBuilder set(String columnName, Number value) {
        return setValue(columnName, value);
    }

    public InsertBuilder set(String columnName, Boolean value) {
        return setValue(columnName, value);
    }

    public InsertBuilder set(String columnName, LocalDate value) {
        return setValue(columnName, value);
    }

    public InsertBuilder set(String columnName, LocalDateTime value) {
        return setValue(columnName, value);
    }

    private List<Expression> getOrCreateExpressionList() {
        if (data instanceof InsertValues insertValues) {
            return new ArrayList<>(insertValues.valueExpressions());
        }
        return new ArrayList<>();
    }

    private InsertBuilder setValue(String columnName, Object value) {
        columns.add(ColumnReferenceUtil.createWithTableReference(table.name(), columnName));

        List<Expression> expressions = getOrCreateExpressionList();
        expressions.add(value == null ? Literal.ofNull() : LiteralUtil.createLiteral(value));
        this.data = new InsertValues(expressions);
        return this;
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
     * <pre>
     * try (PreparedStatement ps = builder.build(connection)) {
     *     ps.executeUpdate();
     *     try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
     *         if (generatedKeys.next()) {
     *             long id = generatedKeys.getLong(1);
     *         }
     *     }
     * }
     * </pre>
     *
     * @param connection the database connection
     * @return a PreparedStatement configured for auto-generated key retrieval
     * @throws SQLException if a database error occurs
     */
    public PreparedStatement build(Connection connection) throws SQLException {
        validateState();
        InsertStatement statement = getCurrentStatement();
        PreparedStatementSpec result = specFactory.create(statement);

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

    private InsertStatement getCurrentStatement() {
        return InsertStatement.builder()
                .table(table)
                .columns(columns)
                .data(data)
                .build();
    }
}
