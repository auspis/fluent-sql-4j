package ch.lazymaple.f4j.sql.render.standard;

import java.util.List;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.render.IdentifierQuoting;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.ColumnReferencePsStrategy;

public class StandardSqlColumnReferencePsStrategy implements ColumnReferencePsStrategy {
    @Override
    public PreparedStatementSpec handle(ColumnReference col, Visitor<PreparedStatementSpec> renderer, AstContext ctx) {
        IdentifierQuoting identifierQuoting = renderer.getIdentifierQuoting();

        // Qualify column references in JOIN, UNION, and SUBQUERY contexts to avoid ambiguity
        boolean qualify = ctx.hasFeature(AstContext.Feature.JOIN_ON)
                || ctx.hasFeature(AstContext.Feature.UNION)
                || ctx.hasFeature(AstContext.Feature.SUBQUERY);
        String sql;
        if (qualify && !col.table().isBlank()) {
            sql = identifierQuoting.quote(col.table()) + "." + identifierQuoting.quote(col.column());
        } else {
            sql = identifierQuoting.quote(col.column());
        }
        return new PreparedStatementSpec(sql, List.of());
    }
}
