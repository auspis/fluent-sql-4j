package ch.lazymaple.f4j.sql.render.standard;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.NULL;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.predicate.NullPredicate;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.NullPredicatePsStrategy;

public class StandardSqlNullPredicatePsStrategy implements NullPredicatePsStrategy {

    @Override
    public PreparedStatementSpec handle(
            NullPredicate expression, AstToPreparedStatementSpecVisitor renderer, AstContext ctx) {
        return renderer.spec().syntax(NULL).build();
    }
}
