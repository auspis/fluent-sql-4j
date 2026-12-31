package ch.lazymaple.f4j.sql.mysql.render;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.CLOSE;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.COMMA;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.OPEN;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.SELECT;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.SPACE;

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
        PreparedStatementSpec.Builder spec = visitor.spec();
        if (!item.columns().isEmpty()) {
            spec.syntax(OPEN)
                    .names(item.columns().stream().map(ColumnReference::column).toList())
                    .syntax(CLOSE);
        }
        AstContext selectCtx = new AstContext(AstContext.Feature.JOIN_ON);
        return spec.syntax(SPACE)
                .syntax(SELECT)
                .join(
                        COMMA,
                        selectExpressions(item).stream()
                                .map(expression -> expression.accept(visitor, selectCtx))
                                .toList())
                .build();
    }

    private List<? extends Expression> selectExpressions(WhenNotMatchedInsert item) {
        // without values, the columns are read from the source, whose default alias is src
        return item.insertData() instanceof InsertData.InsertValues(List<Expression> valueExpressions)
                ? valueExpressions
                : item.columns().stream()
                        .map(column -> ColumnReferenceUtil.createValidatedWithTrustedTable("src", column.column()))
                        .toList();
    }
}
