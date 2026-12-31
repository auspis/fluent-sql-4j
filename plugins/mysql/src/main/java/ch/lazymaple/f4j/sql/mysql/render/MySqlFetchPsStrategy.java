package ch.lazymaple.f4j.sql.mysql.render;

import static ch.lazymaple.f4j.sql.mysql.render.MysqlSyntax.LIMIT;
import static ch.lazymaple.f4j.sql.mysql.render.MysqlSyntax.OFFSET;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.query.Fetch;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.FetchPsStrategy;

public class MySqlFetchPsStrategy implements FetchPsStrategy {

    @Override
    public PreparedStatementSpec handle(
            Fetch clause, AstToPreparedStatementSpecVisitor astToPsSpecVisitor, AstContext ctx) {
        if (!clause.isActive()) {
            return astToPsSpecVisitor.spec().build();
        }
        return astToPsSpecVisitor
                .spec()
                .syntax(LIMIT)
                .number(clause.rows())
                .syntax(OFFSET)
                .number(clause.offset())
                .build();
    }
}
