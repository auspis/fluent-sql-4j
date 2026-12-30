package ch.lazymaple.f4j.sql.render.standard;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.predicate.NullPredicate;
import ch.lazymaple.f4j.sql.ast.predicate.Predicate;
import ch.lazymaple.f4j.sql.ast.query.Where;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.WhereClausePsStrategy;
import java.util.List;

public class StandardSqlWhereClausePsStrategy implements WhereClausePsStrategy {
    @Override
    public PreparedStatementSpec handle(Where where, Visitor<PreparedStatementSpec> renderer, AstContext ctx) {
        Predicate cond = where.condition();
        if (cond instanceof NullPredicate) {
            return new PreparedStatementSpec("", List.of());
        }
        return cond.accept(renderer, ctx);
    }
}
