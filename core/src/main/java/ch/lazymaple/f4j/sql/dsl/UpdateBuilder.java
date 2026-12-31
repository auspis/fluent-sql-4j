package ch.lazymaple.f4j.sql.dsl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

import ch.lazymaple.f4j.sql.ast.TableIdentifier;
import ch.lazymaple.f4j.sql.ast.dml.UpdateItem;
import ch.lazymaple.f4j.sql.ast.dml.UpdateStatement;
import ch.lazymaple.f4j.sql.ast.expression.Literal;
import ch.lazymaple.f4j.sql.ast.expression.ScalarExpression;
import ch.lazymaple.f4j.sql.ast.predicate.NullPredicate;
import ch.lazymaple.f4j.sql.ast.predicate.Predicate;
import ch.lazymaple.f4j.sql.ast.query.Where;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpecFactory;

public class UpdateBuilder implements SupportsWhere<UpdateBuilder>, StatementBuilder {
    private UpdateStatement.UpdateStatementBuilder statementBuilder = UpdateStatement.builder();
    private final PreparedStatementSpecFactory specFactory;
    private TableIdentifier table;
    private final List<UpdateItem> setItems = new ArrayList<>();

    UpdateBuilder(PreparedStatementSpecFactory specFactory, String tableName) {
        this.specFactory = specFactory;
        if (tableName == null || tableName.trim().isEmpty()) {
            throw new IllegalArgumentException("Table name cannot be null or empty");
        }
        this.table = new TableIdentifier(tableName);
        statementBuilder = statementBuilder.table(table);
    }

    public UpdateBuilder set(String columnName, String value) {
        return addSetItem(columnName, value);
    }

    public UpdateBuilder set(String columnName, Number value) {
        return addSetItem(columnName, value);
    }

    public UpdateBuilder set(String columnName, Boolean value) {
        return addSetItem(columnName, value);
    }

    public UpdateBuilder set(String columnName, LocalDate value) {
        return addSetItem(columnName, value);
    }

    public UpdateBuilder set(String columnName, LocalDateTime value) {
        return addSetItem(columnName, value);
    }

    public UpdateBuilder set(String columnName, ScalarExpression expression) {
        if (columnName == null || columnName.trim().isEmpty()) {
            throw new IllegalArgumentException("Column name cannot be null or empty");
        }
        if (expression == null) {
            throw new IllegalArgumentException("Expression cannot be null");
        }
        setItems.add(UpdateItem.of(columnName, expression));
        return this;
    }

    private UpdateBuilder addSetItem(String columnName, Object value) {
        if (columnName == null || columnName.trim().isEmpty()) {
            throw new IllegalArgumentException("Column name cannot be null or empty");
        }
        ScalarExpression literal = value == null ? Literal.ofNull() : LiteralUtil.createLiteral(value);
        setItems.add(UpdateItem.of(columnName, literal));
        return this;
    }

    /**
     * Start building a WHERE clause with support for both regular columns and JSON functions.
     *
     * @return a WHERE builder
     */
    public ch.lazymaple.f4j.sql.dsl.WhereBuilder<UpdateBuilder> where() {
        return new ch.lazymaple.f4j.sql.dsl.WhereBuilder<>(this, LogicalCombinator.AND);
    }

    /**
     * Continue building WHERE clause with AND combinator.
     *
     * @return a WHERE builder with AND combinator
     */
    public ch.lazymaple.f4j.sql.dsl.WhereBuilder<UpdateBuilder> and() {
        return new ch.lazymaple.f4j.sql.dsl.WhereBuilder<>(this, LogicalCombinator.AND);
    }

    /**
     * Continue building WHERE clause with OR combinator.
     *
     * @return a WHERE builder with OR combinator
     */
    public ch.lazymaple.f4j.sql.dsl.WhereBuilder<UpdateBuilder> or() {
        return new ch.lazymaple.f4j.sql.dsl.WhereBuilder<>(this, LogicalCombinator.OR);
    }

    @Override
    public String getTableReference() {
        return table != null ? table.getTableReference() : "";
    }

    @Override
    public UpdateBuilder updateWhere(Function<Where, Where> updater) {
        Where currentWhere = getCurrentStatement().where();
        Where newWhere = updater.apply(currentWhere);
        statementBuilder = statementBuilder.where(newWhere);
        return this;
    }

    static Where combineConditions(Where currentWhere, Predicate newCondition, LogicalCombinator combinator) {
        if (newCondition instanceof NullPredicate) {
            return currentWhere != null ? currentWhere : Where.of(newCondition);
        }
        return Optional.ofNullable(currentWhere)
                .filter(UpdateBuilder::hasValidCondition)
                .map(where -> combineWithExisting(where, newCondition, combinator))
                .orElse(Where.of(newCondition));
    }

    static boolean hasValidCondition(Where where) {
        return !(where.condition() instanceof NullPredicate);
    }

    static Where combineWithExisting(Where where, Predicate newCondition, LogicalCombinator combinator) {
        Predicate existingCondition = where.condition();
        Predicate combinedCondition = combinator.combine(existingCondition, newCondition);
        return Where.of(combinedCondition);
    }

    @Override
    public UpdateBuilder addWhereCondition(Predicate condition, LogicalCombinator combinator) {
        return updateWhere(where -> UpdateBuilder.combineConditions(where, condition, combinator));
    }

    private UpdateStatement getCurrentStatement() {
        return statementBuilder.set(setItems).build();
    }

    /**
     * Builds and returns a PreparedStatement with bound parameters.
     * <p>
     * <strong>Note:</strong> The caller is responsible for closing the returned PreparedStatement.
     * Consider using try-with-resources:
     * <pre>
     * try (PreparedStatement ps = builder.build(connection)) {
     *     // use ps
     * }
     * </pre>
     *
     * @param connection the database connection
     * @return a PreparedStatement ready for execution
     * @throws SQLException if a database error occurs
     */
    public PreparedStatement build(Connection connection) throws SQLException {
        validateState();
        UpdateStatement statement = getCurrentStatement();
        PreparedStatementSpec result = specFactory.create(statement);

        @SuppressWarnings("java:S2095")
        PreparedStatement ps = connection.prepareStatement(result.sql());
        for (int i = 0; i < result.parameters().size(); i++) {
            ps.setObject(i + 1, result.parameters().get(i));
        }
        return ps;
    }

    private void validateState() {
        if (table == null) {
            throw new IllegalStateException("Table must be specified");
        }
        if (setItems.isEmpty()) {
            throw new IllegalStateException("At least one SET clause must be specified");
        }
    }
}
