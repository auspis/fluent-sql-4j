package ch.lazymaple.f4j.sql.mysql;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import ch.lazymaple.f4j.sql.ast.dml.UpdateItem;
import ch.lazymaple.f4j.sql.ast.expression.Literal;
import ch.lazymaple.f4j.sql.ast.expression.ScalarExpression;
import ch.lazymaple.f4j.sql.dsl.StatementBuilder;

/**
 * The columns to update in the row that already has the key of the inserted one:
 * {@code .onDuplicateKeyUpdate().set("name", "Ann")}.
 */
public class MysqlOnDuplicateKeyUpdateBuilder implements StatementBuilder {

    private final MysqlInsertBuilder insertBuilder;
    private final List<UpdateItem> updateItems = new ArrayList<>();

    MysqlOnDuplicateKeyUpdateBuilder(MysqlInsertBuilder insertBuilder) {
        this.insertBuilder = insertBuilder;
    }

    public MysqlOnDuplicateKeyUpdateBuilder set(String columnName, String value) {
        return set(columnName, Literal.of(value));
    }

    public MysqlOnDuplicateKeyUpdateBuilder set(String columnName, Number value) {
        return set(columnName, Literal.of(value));
    }

    public MysqlOnDuplicateKeyUpdateBuilder set(String columnName, Boolean value) {
        return set(columnName, Literal.of(value));
    }

    public MysqlOnDuplicateKeyUpdateBuilder set(String columnName, LocalDate value) {
        return set(columnName, Literal.of(value));
    }

    public MysqlOnDuplicateKeyUpdateBuilder set(String columnName, LocalDateTime value) {
        return set(columnName, Literal.of(value));
    }

    /**
     * Sets a column to an expression, which can read the row that is in the table:
     * {@code .set("visits", ArithmeticExpression.addition(ColumnReference.of("users", "visits"), Literal.of(1)))}.
     */
    public MysqlOnDuplicateKeyUpdateBuilder set(String columnName, ScalarExpression expression) {
        if (expression == null) {
            throw new IllegalArgumentException("Expression cannot be null");
        }
        updateItems.add(UpdateItem.of(columnName, expression));
        return this;
    }

    @Override
    public PreparedStatement build(Connection connection) throws SQLException {
        if (updateItems.isEmpty()) {
            throw new IllegalStateException("onDuplicateKeyUpdate() needs at least one set(...)");
        }
        return insertBuilder.build(updateItems, connection);
    }
}
