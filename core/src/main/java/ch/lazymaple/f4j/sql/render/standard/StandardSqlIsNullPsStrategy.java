package ch.lazymaple.f4j.sql.render.standard;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.IS_NULL;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.predicate.IsNull;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.IsNullPsStrategy;

public class StandardSqlIsNullPsStrategy implements IsNullPsStrategy {
    @Override
    public PreparedStatementSpec handle(IsNull isNull, AstToPreparedStatementSpecVisitor renderer, AstContext ctx) {
        return renderer.spec()
                .append(isNull.expression().accept(renderer, ctx))
                .syntax(IS_NULL)
                .build();
    }
}
