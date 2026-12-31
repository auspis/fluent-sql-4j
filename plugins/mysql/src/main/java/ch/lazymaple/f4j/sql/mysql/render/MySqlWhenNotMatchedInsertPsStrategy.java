package ch.lazymaple.f4j.sql.mysql.render;

import java.util.ArrayList;
import java.util.List;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.dml.InsertData;
import ch.lazymaple.f4j.sql.ast.dml.MergeAction.WhenNotMatchedInsert;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReferenceUtil;
import ch.lazymaple.f4j.sql.ast.expression.Expression;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.WhenNotMatchedInsertPsStrategy;

/**
 * MySQL-specific strategy for WHEN NOT MATCHED THEN INSERT in MERGE statements.
 * Renders the column list and SELECT portion of INSERT...ON DUPLICATE KEY UPDATE syntax.
 */
public class MySqlWhenNotMatchedInsertPsStrategy implements WhenNotMatchedInsertPsStrategy {

    @Override
    public PreparedStatementSpec handle(
            WhenNotMatchedInsert item, AstToPreparedStatementSpecVisitor visitor, AstContext ctx) {
        List<Object> allParameters = new ArrayList<>();
        StringBuilder sql = new StringBuilder();

        // MySQL: Build column list
        if (!item.columns().isEmpty()) {
            List<String> columns = new ArrayList<>();
            for (ColumnReference col : item.columns()) {
                columns.add(visitor.getIdentifierQuoting().quote(col.column()));
            }
            sql.append("(").append(String.join(", ", columns)).append(")");
        }

        // MySQL: Build SELECT clause
        sql.append(" SELECT ");
        List<String> selectExprs = buildSelectExpressions(item, visitor, allParameters);
        sql.append(String.join(", ", selectExprs));

        return new PreparedStatementSpec(sql.toString(), allParameters);
    }

    private List<String> buildSelectExpressions(
            WhenNotMatchedInsert item, AstToPreparedStatementSpecVisitor visitor, List<Object> params) {
        List<String> selectExprs = new ArrayList<>();
        AstContext selectCtx = new AstContext(AstContext.Feature.JOIN_ON);

        if (item.insertData() instanceof InsertData.InsertValues(List<Expression> valueExpressions)) {
            // Render value expressions directly (can be column references or literals)
            for (Expression expr : valueExpressions) {
                PreparedStatementSpec exprDto = expr.accept(visitor, selectCtx);
                selectExprs.add(exprDto.sql());
                params.addAll(exprDto.parameters());
            }
        } else {
            // Fallback: build column references from source
            String sourceAlias = "src"; // Default fallback
            for (ColumnReference col : item.columns()) {
                ColumnReference sourceCol =
                        ColumnReferenceUtil.createValidatedWithTrustedTable(sourceAlias, col.column());
                PreparedStatementSpec colDto = sourceCol.accept(visitor, selectCtx);
                selectExprs.add(colDto.sql());
            }
        }

        return selectExprs;
    }
}
