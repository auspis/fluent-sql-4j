package ch.lazymaple.f4j.sql.mysql.render;

import static ch.lazymaple.f4j.sql.mysql.render.MysqlSyntax.WHERE_NOT_EXISTS;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.CLOSE;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.FROM;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.INSERT_INTO;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.SPACE;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.WHERE;

import java.util.List;
import java.util.stream.IntStream;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.dml.MergeAction;
import ch.lazymaple.f4j.sql.ast.dml.MergeAction.WhenMatchedDelete;
import ch.lazymaple.f4j.sql.ast.dml.MergeAction.WhenMatchedUpdate;
import ch.lazymaple.f4j.sql.ast.dml.MergeAction.WhenNotMatchedInsert;
import ch.lazymaple.f4j.sql.ast.dml.MergeStatement;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.expression.Expression;
import ch.lazymaple.f4j.sql.ast.expression.ValueExpression;
import ch.lazymaple.f4j.sql.ast.predicate.AndOr;
import ch.lazymaple.f4j.sql.ast.predicate.Comparison;
import ch.lazymaple.f4j.sql.ast.predicate.Comparison.ComparisonOperator;
import ch.lazymaple.f4j.sql.ast.predicate.LogicalOperator;
import ch.lazymaple.f4j.sql.ast.predicate.Predicate;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.MergeStatementPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.WhenMatchedDeletePsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.WhenMatchedUpdatePsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.WhenNotMatchedInsertPsStrategy;

/**
 * Writes a {@link MergeStatement} for MySQL, which has no {@code MERGE}, as an {@code INSERT ... SELECT}.
 * <p>
 * A merge that only inserts leaves out the rows that match with {@code WHERE NOT EXISTS}, whatever its condition. One
 * that also updates becomes {@code ON DUPLICATE KEY UPDATE}, where MySQL matches the rows on the keys of the table: its
 * condition has to compare columns with the values inserted in them, and those columns have to be a key.
 */
public class MySqlMergeStatementPsStrategy implements MergeStatementPsStrategy {

    private final WhenMatchedUpdatePsStrategy whenMatchedUpdateStrategy;
    private final WhenNotMatchedInsertPsStrategy whenNotMatchedInsertStrategy;
    private final WhenMatchedDeletePsStrategy whenMatchedDeleteStrategy;

    public MySqlMergeStatementPsStrategy() {
        this.whenMatchedUpdateStrategy = new MySqlWhenMatchedUpdatePsStrategy();
        this.whenNotMatchedInsertStrategy = new MySqlWhenNotMatchedInsertPsStrategy();
        this.whenMatchedDeleteStrategy = new MySqlWhenMatchedDeletePsStrategy();
    }

    @Override
    public PreparedStatementSpec handle(
            MergeStatement stmt, AstToPreparedStatementSpecVisitor astToPsSpecVisitor, AstContext ctx) {
        WhenNotMatchedInsert insert = findInsertAction(stmt);
        List<MergeAction> actionsOnMatch = stmt.actions().stream()
                .filter(action -> !(action instanceof WhenNotMatchedInsert))
                .toList();
        PreparedStatementSpec.Builder spec = astToPsSpecVisitor
                .spec()
                .syntax(INSERT_INTO)
                .name(stmt.targetTable().name())
                .syntax(SPACE)
                .append(whenNotMatchedInsertStrategy.handle(insert, astToPsSpecVisitor, ctx))
                .syntax(FROM)
                .append(stmt.using().accept(astToPsSpecVisitor, ctx));
        if (actionsOnMatch.isEmpty()) {
            return spec.syntax(WHERE_NOT_EXISTS)
                    .append(stmt.targetTable().accept(astToPsSpecVisitor, ctx))
                    .syntax(WHERE)
                    .append(stmt.onCondition().accept(astToPsSpecVisitor, new AstContext(AstContext.Feature.JOIN_ON)))
                    .syntax(CLOSE)
                    .build();
        }
        requireConditionOnInsertedValues(stmt, insert);
        actionsOnMatch.forEach(action -> spec.syntax(SPACE).append(renderAction(action, astToPsSpecVisitor, ctx)));
        return spec.build();
    }

    private static void requireConditionOnInsertedValues(MergeStatement stmt, WhenNotMatchedInsert insert) {
        if (!comparesInsertedValues(stmt.onCondition(), stmt.targetTable().getTableReference(), insert)) {
            throw new IllegalArgumentException(
                    "On MySQL the ON condition of a MERGE that updates has to compare columns"
                            + " of the target with the values that WHEN NOT MATCHED inserts in them, such as a key");
        }
    }

    private static boolean comparesInsertedValues(Predicate condition, String target, WhenNotMatchedInsert insert) {
        return switch (condition) {
            case AndOr(LogicalOperator operator, List<Predicate> operands) ->
                operator == LogicalOperator.AND
                        && !operands.isEmpty()
                        && operands.stream().allMatch(operand -> comparesInsertedValues(operand, target, insert));
            case Comparison(ValueExpression lhs, ComparisonOperator operator, ValueExpression rhs) ->
                operator == ComparisonOperator.EQUALS
                        && (isInserted(lhs, rhs, target, insert) || isInserted(rhs, lhs, target, insert));
            default -> false;
        };
    }

    private static boolean isInserted(
            ValueExpression column, ValueExpression value, String target, WhenNotMatchedInsert insert) {
        List<? extends Expression> insertedValues = MySqlWhenNotMatchedInsertPsStrategy.selectExpressions(insert);
        return column instanceof ColumnReference(String table, String name)
                && table.equals(target)
                && IntStream.range(0, insertedValues.size())
                        .filter(i -> insert.columns().get(i).column().equalsIgnoreCase(name))
                        .anyMatch(i -> isSameValue(insertedValues.get(i), value));
    }

    // MySQL ignores the case of the columns, not the one of the tables
    private static boolean isSameValue(Expression inserted, ValueExpression compared) {
        return inserted instanceof ColumnReference(String insertedTable, String insertedColumn)
                        && compared instanceof ColumnReference(String comparedTable, String comparedColumn)
                ? insertedTable.equals(comparedTable) && insertedColumn.equalsIgnoreCase(comparedColumn)
                : inserted.equals(compared);
    }

    private WhenNotMatchedInsert findInsertAction(MergeStatement stmt) {
        return stmt.actions().stream()
                .filter(WhenNotMatchedInsert.class::isInstance)
                .map(WhenNotMatchedInsert.class::cast)
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException("MySQL MERGE requires a WHEN NOT MATCHED THEN INSERT clause"));
    }

    private PreparedStatementSpec renderAction(
            MergeAction action, AstToPreparedStatementSpecVisitor astToPsSpecVisitor, AstContext ctx) {
        return switch (action) {
            case WhenMatchedUpdate whenMatchedUpdate ->
                whenMatchedUpdateStrategy.handle(whenMatchedUpdate, astToPsSpecVisitor, ctx);
            case WhenMatchedDelete whenMatchedDelete ->
                whenMatchedDeleteStrategy.handle(whenMatchedDelete, astToPsSpecVisitor, ctx);
            default -> throw new IllegalArgumentException("Unknown merge action type: " + action.getClass());
        };
    }
}
