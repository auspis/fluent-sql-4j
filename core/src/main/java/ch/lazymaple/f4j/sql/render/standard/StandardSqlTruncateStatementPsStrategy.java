package ch.lazymaple.f4j.sql.render.standard;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.TRUNCATE_TABLE;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.dml.TruncateStatement;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.TruncateStatementPsStrategy;

public class StandardSqlTruncateStatementPsStrategy implements TruncateStatementPsStrategy {

    @Override
    public PreparedStatementSpec handle(
            TruncateStatement truncateStatement, AstToPreparedStatementSpecVisitor visitor, AstContext ctx) {
        return visitor.spec()
                .syntax(TRUNCATE_TABLE)
                .append(truncateStatement.table().accept(visitor, ctx))
                .build();
    }
}
