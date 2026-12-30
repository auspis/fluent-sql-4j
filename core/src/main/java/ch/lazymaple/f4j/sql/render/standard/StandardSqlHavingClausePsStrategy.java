package ch.lazymaple.f4j.sql.render.standard;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.predicate.NullPredicate;
import ch.lazymaple.f4j.sql.ast.query.Having;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.HavingClausePsStrategy;

public class StandardSqlHavingClausePsStrategy implements HavingClausePsStrategy {
    @Override
    public PreparedStatementSpec handle(Having clause, Visitor<PreparedStatementSpec> renderer, AstContext ctx) {
        if (clause.condition() == null || clause.condition() instanceof NullPredicate) {
            return new PreparedStatementSpec("", java.util.List.of());
        }
        return clause.condition().accept(renderer, ctx);
    }
}
