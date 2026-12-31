package ch.lazymaple.f4j.sql.render.standard;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.FETCH_NEXT;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.OFFSET;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.ROWS;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.ROWS_ONLY;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.query.Fetch;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.FetchPsStrategy;

public class StandardSqlPaginationPsStrategy implements FetchPsStrategy {

    @Override
    public PreparedStatementSpec handle(
            Fetch pagination, AstToPreparedStatementSpecVisitor astToPsSpecVisitor, AstContext ctx) {
        PreparedStatementSpec.Builder spec = astToPsSpecVisitor.spec();
        if (pagination.offset() > 0) {
            spec.syntax(OFFSET).number(pagination.offset()).syntax(ROWS);
        }
        return spec.syntax(FETCH_NEXT)
                .number(pagination.rows())
                .syntax(ROWS_ONLY)
                .build();
    }
}
