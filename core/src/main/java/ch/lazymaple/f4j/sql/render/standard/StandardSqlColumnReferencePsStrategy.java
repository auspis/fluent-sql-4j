package ch.lazymaple.f4j.sql.render.standard;

import java.util.List;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.Visitor;
import ch.lazymaple.f4j.sql.ast.expression.ColumnReference;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.ColumnReferencePsStrategy;
import ch.lazymaple.f4j.sql.render.strategy.EscapeStrategy;

public class StandardSqlColumnReferencePsStrategy implements ColumnReferencePsStrategy {
    @Override
    public PreparedStatementSpec handle(ColumnReference col, Visitor<PreparedStatementSpec> renderer, AstContext ctx) {
        EscapeStrategy escapeStrategy = renderer.getEscapeStrategy();
        if (renderer instanceof AstToPreparedStatementSpecVisitor astToPsSpecVisitor) {
            escapeStrategy = astToPsSpecVisitor.getEscapeStrategy();
        }

        // Asterisk (*) is a special SQL wildcard and should not be escaped
        if ("*".equals(col.column())) {
            return new PreparedStatementSpec("*", List.of());
        }

        // Qualify column references in JOIN, UNION, and SUBQUERY contexts to avoid ambiguity
        boolean qualify = ctx.hasFeature(AstContext.Feature.JOIN_ON)
                || ctx.hasFeature(AstContext.Feature.UNION)
                || ctx.hasFeature(AstContext.Feature.SUBQUERY);
        String sql;
        if (qualify && !col.table().isBlank()) {
            sql = escapeStrategy.apply(col.table()) + "." + escapeStrategy.apply(col.column());
        } else {
            sql = escapeStrategy.apply(col.column());
        }
        return new PreparedStatementSpec(sql, List.of());
    }
}
