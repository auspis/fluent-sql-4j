package ch.lazymaple.f4j.sql.render.standard;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.dml.TruncateStatement;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.TruncateStatementPsStrategy;
import java.util.List;

public class StandardSqlTruncateStatementPsStrategy implements TruncateStatementPsStrategy {

    @Override
    public PreparedStatementSpec handle(
            TruncateStatement truncateStatement, Visitor<PreparedStatementSpec> visitor, AstContext ctx) {
        String tableSql = truncateStatement.table().accept(visitor, ctx).sql();
        return new PreparedStatementSpec("TRUNCATE TABLE " + tableSql, List.of());
    }
}
