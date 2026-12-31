package ch.lazymaple.f4j.sql.mysql.render;

import java.util.List;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.query.Fetch;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.FetchPsStrategy;

public class MySqlFetchPsStrategy implements FetchPsStrategy {

    @Override
    public PreparedStatementSpec handle(
            Fetch clause, AstToPreparedStatementSpecVisitor astToPsSpecVisitor, AstContext ctx) {
        // Inlined from MySqlFetchRenderStrategy
        if (!clause.isActive()) {
            return new PreparedStatementSpec("", List.of());
        }
        String sql = String.format("LIMIT %s OFFSET %s", clause.rows(), clause.offset());
        return new PreparedStatementSpec(sql, List.of());
    }
}
