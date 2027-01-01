package ch.lazymaple.f4j.sql.mysql.render;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.dml.MergeStatement;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.MergeStatementPsStrategy;

/** Refuses a {@code MERGE}, which MySQL does not have. */
public class MySqlMergeStatementPsStrategy implements MergeStatementPsStrategy {

    @Override
    public PreparedStatementSpec handle(
            MergeStatement merge, AstToPreparedStatementSpecVisitor visitor, AstContext ctx) {
        throw new UnsupportedOperationException(
                "MySQL does not support MERGE: use insertInto(...) with onDuplicateKeyUpdate()");
    }
}
