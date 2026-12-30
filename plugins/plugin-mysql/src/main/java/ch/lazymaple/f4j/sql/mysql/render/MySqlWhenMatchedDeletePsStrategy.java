package ch.lazymaple.f4j.sql.mysql.render;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.dml.MergeAction.WhenMatchedDelete;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.WhenMatchedDeletePsStrategy;

/**
 * MySQL-specific strategy for WHEN MATCHED THEN DELETE in MERGE statements.
 * MySQL does not support DELETE in MERGE...INSERT...ON DUPLICATE KEY UPDATE syntax.
 * This strategy throws UnsupportedOperationException to indicate the limitation.
 */
public class MySqlWhenMatchedDeletePsStrategy implements WhenMatchedDeletePsStrategy {

    @Override
    public PreparedStatementSpec handle(
            WhenMatchedDelete item, AstToPreparedStatementSpecVisitor visitor, AstContext ctx) {
        throw new UnsupportedOperationException("MySQL does not support WHEN MATCHED THEN DELETE in MERGE statements. "
                + "MERGE is translated to INSERT...ON DUPLICATE KEY UPDATE which does not support DELETE.");
    }
}
