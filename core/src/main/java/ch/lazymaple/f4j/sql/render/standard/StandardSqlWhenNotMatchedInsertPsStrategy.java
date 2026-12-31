package ch.lazymaple.f4j.sql.render.standard;

import java.util.ArrayList;
import java.util.List;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.dml.InsertData.InsertValues;
import ch.lazymaple.f4j.sql.ast.dml.MergeAction.WhenNotMatchedInsert;
import ch.lazymaple.f4j.sql.ast.expression.Expression;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.WhenNotMatchedInsertPsStrategy;

public class StandardSqlWhenNotMatchedInsertPsStrategy implements WhenNotMatchedInsertPsStrategy {

    @Override
    public PreparedStatementSpec handle(
            WhenNotMatchedInsert item, AstToPreparedStatementSpecVisitor visitor, AstContext ctx) {
        List<Object> allParameters = new ArrayList<>();
        StringBuilder sql = new StringBuilder("WHEN NOT MATCHED");

        if (item.condition() != null) {
            PreparedStatementSpec conditionDto = item.condition().accept(visitor, ctx);
            allParameters.addAll(conditionDto.parameters());
            sql.append(" AND ").append(conditionDto.sql());
        }

        sql.append(" THEN INSERT");

        if (!item.columns().isEmpty()) {
            String columns = item.columns().stream()
                    .map(col -> {
                        PreparedStatementSpec colDto = col.accept(visitor, ctx);
                        allParameters.addAll(colDto.parameters());
                        return colDto.sql();
                    })
                    .collect(java.util.stream.Collectors.joining(", "));
            sql.append(" (").append(columns).append(")");
        }

        // For INSERT VALUES in MERGE, we need to render the expressions directly
        // since they can be column references from the source table
        if (item.insertData() instanceof InsertValues(List<Expression> valueExpressions)) {
            List<String> valueClauses = new ArrayList<>();
            for (Expression expr : valueExpressions) {
                PreparedStatementSpec exprDto = expr.accept(visitor, ctx);
                valueClauses.add(exprDto.sql());
                allParameters.addAll(exprDto.parameters());
            }
            sql.append(" VALUES (").append(String.join(", ", valueClauses)).append(")");
        } else {
            // Fallback for other insert data types
            PreparedStatementSpec insertDataDto = item.insertData().accept(visitor, ctx);
            allParameters.addAll(insertDataDto.parameters());
            sql.append(" ").append(insertDataDto.sql());
        }

        return new PreparedStatementSpec(sql.toString(), allParameters);
    }
}
