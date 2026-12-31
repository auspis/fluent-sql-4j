package ch.lazymaple.f4j.sql.mysql.render;

import java.util.ArrayList;
import java.util.List;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.dml.MergeAction.WhenMatchedUpdate;
import ch.lazymaple.f4j.sql.ast.dml.UpdateItem;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.WhenMatchedUpdatePsStrategy;

/**
 * MySQL-specific strategy for WHEN MATCHED THEN UPDATE in MERGE statements.
 * Renders the ON DUPLICATE KEY UPDATE clause with MySQL-specific VALUES() function.
 */
public class MySqlWhenMatchedUpdatePsStrategy implements WhenMatchedUpdatePsStrategy {

    @Override
    public PreparedStatementSpec handle(
            WhenMatchedUpdate item, AstToPreparedStatementSpecVisitor visitor, AstContext ctx) {
        List<Object> allParameters = new ArrayList<>();
        StringBuilder sql = new StringBuilder("ON DUPLICATE KEY UPDATE ");

        List<String> updateClauses = buildUpdateClauses(item, visitor, ctx, allParameters);
        sql.append(String.join(", ", updateClauses));

        return new PreparedStatementSpec(sql.toString(), allParameters);
    }

    private List<String> buildUpdateClauses(
            WhenMatchedUpdate item, AstToPreparedStatementSpecVisitor visitor, AstContext ctx, List<Object> params) {
        List<String> updateClauses = new ArrayList<>();

        for (UpdateItem updateItem : item.updateItems()) {
            PreparedStatementSpec colDto = updateItem.column().accept(visitor, ctx);
            String columnName = colDto.sql();

            // MySQL-specific: Use VALUES() function when value is a ColumnReference
            if (updateItem.value() instanceof ColumnReference colRef) {
                String quotedColumnName = visitor.getIdentifierQuoting().quote(colRef.column());
                updateClauses.add(columnName + " = VALUES(" + quotedColumnName + ")");
            } else {
                // For literals and other expressions, use parameterized value
                PreparedStatementSpec valDto = updateItem.value().accept(visitor, ctx);
                updateClauses.add(columnName + " = " + valDto.sql());
                params.addAll(valDto.parameters());
            }
        }

        return updateClauses;
    }
}
