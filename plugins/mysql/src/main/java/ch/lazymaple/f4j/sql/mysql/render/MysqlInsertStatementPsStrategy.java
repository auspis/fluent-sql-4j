package ch.lazymaple.f4j.sql.mysql.render;

import static ch.lazymaple.f4j.sql.mysql.render.MysqlSyntax.ON_DUPLICATE_KEY_UPDATE;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.COMMA;

import java.util.List;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.dml.InsertData;
import ch.lazymaple.f4j.sql.ast.dml.InsertStatement;
import ch.lazymaple.f4j.sql.ast.dml.UpdateItem;
import ch.lazymaple.f4j.sql.mysql.MysqlOnDuplicateKeyUpdate;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.standard.StandardSqlInsertStatementPsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.InsertStatementPsStrategy;

/** Writes an insert for MySQL as the standard does, and the {@link MysqlOnDuplicateKeyUpdate} that it holds. */
public class MysqlInsertStatementPsStrategy implements InsertStatementPsStrategy {

    private final InsertStatementPsStrategy standardStrategy = new StandardSqlInsertStatementPsStrategy();

    @Override
    public PreparedStatementSpec handle(
            InsertStatement insert, AstToPreparedStatementSpecVisitor visitor, AstContext ctx) {
        if (insert.data() instanceof MysqlOnDuplicateKeyUpdate(InsertData insertData, List<UpdateItem> updateItems)) {
            final AstContext updateCtx = ctx.withFeatures(AstContext.Feature.SUBQUERY);
            return visitor.spec()
                    .append(standardStrategy.handle(
                            new InsertStatement(insert.table(), insert.columns(), insertData), visitor, ctx))
                    .syntax(ON_DUPLICATE_KEY_UPDATE)
                    .join(
                            COMMA,
                            updateItems.stream()
                                    .map(updateItem -> updateItem.accept(visitor, updateCtx))
                                    .toList())
                    .build();
        }
        return standardStrategy.handle(insert, visitor, ctx);
    }
}
