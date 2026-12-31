package ch.lazymaple.f4j.sql.render.standard;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.DELETE_FROM;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.WHERE;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.dml.DeleteStatement;
import ch.lazymaple.f4j.sql.ast.predicate.NullPredicate;
import ch.lazymaple.f4j.sql.ast.query.Where;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.DeleteStatementPsStrategy;

public class StandardSqlDeleteStatementPsStrategy implements DeleteStatementPsStrategy {
    @Override
    public PreparedStatementSpec handle(
            DeleteStatement stmt, AstToPreparedStatementSpecVisitor renderer, AstContext ctx) {
        PreparedStatementSpec.Builder spec =
                renderer.spec().syntax(DELETE_FROM).append(stmt.table().accept(renderer, ctx));
        Where where = stmt.where();
        if (where != null && where.condition() != null && !(where.condition() instanceof NullPredicate)) {
            spec.syntax(WHERE).append(where.accept(renderer, ctx));
        }
        return spec.build();
    }
}
