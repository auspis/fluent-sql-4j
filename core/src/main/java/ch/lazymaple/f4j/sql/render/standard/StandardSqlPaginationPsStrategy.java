package ch.lazymaple.f4j.sql.render.standard;

import java.util.List;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.query.Fetch;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.FetchPsStrategy;

public class StandardSqlPaginationPsStrategy implements FetchPsStrategy {

    @Override
    public PreparedStatementSpec handle(
            Fetch pagination, AstToPreparedStatementSpecVisitor astToPsSpecVisitor, AstContext ctx) {
        StringBuilder sql = new StringBuilder();

        // SQL 2008 standard uses OFFSET ... ROWS FETCH NEXT ... ROWS ONLY
        // Add OFFSET clause if offset > 0
        if (pagination.offset() > 0) {
            sql.append("OFFSET ").append(pagination.offset()).append(" ROWS ");
        }

        // Add FETCH clause (SQL 2008 standard)
        sql.append("FETCH NEXT ").append(pagination.rows()).append(" ROWS ONLY");

        return new PreparedStatementSpec(sql.toString(), List.of());
    }
}
