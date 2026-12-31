package ch.lazymaple.f4j.sql.render.standard;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.IS_NOT_NULL;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.predicate.IsNotNull;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.IsNotNullPsStrategy;

public class StandardSqlIsNotNullPsStrategy implements IsNotNullPsStrategy {
    @Override
    public PreparedStatementSpec handle(
            IsNotNull isNotNull, AstToPreparedStatementSpecVisitor renderer, AstContext ctx) {
        return renderer.spec()
                .append(isNotNull.expression().accept(renderer, ctx))
                .syntax(IS_NOT_NULL)
                .build();
    }
}
