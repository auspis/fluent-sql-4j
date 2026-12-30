package ch.lazymaple.f4j.sql.render.standard;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.predicate.IsNotNull;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.IsNotNullPsStrategy;

public class StandardSqlIsNotNullPsStrategy implements IsNotNullPsStrategy {
    @Override
    public PreparedStatementSpec handle(IsNotNull isNotNull, Visitor<PreparedStatementSpec> renderer, AstContext ctx) {
        PreparedStatementSpec inner = isNotNull.expression().accept(renderer, ctx);
        return new PreparedStatementSpec(inner.sql() + " IS NOT NULL", inner.parameters());
    }
}
