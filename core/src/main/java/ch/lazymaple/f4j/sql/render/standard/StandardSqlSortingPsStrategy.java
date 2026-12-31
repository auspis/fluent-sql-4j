package ch.lazymaple.f4j.sql.render.standard;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.SPACE;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.query.Sorting;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.SortingPsStrategy;

public class StandardSqlSortingPsStrategy implements SortingPsStrategy {
    @Override
    public PreparedStatementSpec handle(Sorting sorting, AstToPreparedStatementSpecVisitor renderer, AstContext ctx) {
        PreparedStatementSpec.Builder spec =
                renderer.spec().append(sorting.expression().accept(renderer, ctx));
        if (sorting.sortOrder() != Sorting.SortOrder.DEFAULT) {
            spec.syntax(SPACE).syntax(sorting.sortOrder());
        }
        return spec.build();
    }
}
