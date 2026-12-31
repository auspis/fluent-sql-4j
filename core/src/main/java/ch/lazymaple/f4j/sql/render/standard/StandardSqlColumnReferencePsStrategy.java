package ch.lazymaple.f4j.sql.render.standard;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.DOT;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.ColumnReferencePsStrategy;

public class StandardSqlColumnReferencePsStrategy implements ColumnReferencePsStrategy {
    @Override
    public PreparedStatementSpec handle(
            ColumnReference col, AstToPreparedStatementSpecVisitor renderer, AstContext ctx) {
        // Qualify column references in JOIN, UNION, and SUBQUERY contexts to avoid ambiguity
        boolean qualify = ctx.hasFeature(AstContext.Feature.JOIN_ON)
                || ctx.hasFeature(AstContext.Feature.UNION)
                || ctx.hasFeature(AstContext.Feature.SUBQUERY);
        PreparedStatementSpec.Builder spec = renderer.spec();
        if (qualify && !col.table().isBlank()) {
            spec.name(col.table()).syntax(DOT);
        }
        return spec.name(col.column()).build();
    }
}
