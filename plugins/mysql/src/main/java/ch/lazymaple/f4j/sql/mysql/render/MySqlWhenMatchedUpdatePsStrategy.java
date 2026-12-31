package ch.lazymaple.f4j.sql.mysql.render;

import static ch.lazymaple.f4j.sql.mysql.render.MysqlSyntax.ON_DUPLICATE_KEY_UPDATE;
import static ch.lazymaple.f4j.sql.mysql.render.MysqlSyntax.PROPOSED_VALUE;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.CLOSE;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.COMMA;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.EQUALS;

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
        return visitor.spec()
                .syntax(ON_DUPLICATE_KEY_UPDATE)
                .join(
                        COMMA,
                        item.updateItems().stream()
                                .map(updateItem -> renderUpdateItem(updateItem, visitor, ctx))
                                .toList())
                .build();
    }

    private PreparedStatementSpec renderUpdateItem(
            UpdateItem updateItem, AstToPreparedStatementSpecVisitor visitor, AstContext ctx) {
        PreparedStatementSpec.Builder spec =
                visitor.spec().append(updateItem.column().accept(visitor, ctx)).syntax(EQUALS);
        // a column of the source is the value that the INSERT proposed for it
        if (updateItem.value() instanceof ColumnReference sourceColumn) {
            return spec.syntax(PROPOSED_VALUE)
                    .name(sourceColumn.column())
                    .syntax(CLOSE)
                    .build();
        }
        return spec.append(updateItem.value().accept(visitor, ctx)).build();
    }
}
