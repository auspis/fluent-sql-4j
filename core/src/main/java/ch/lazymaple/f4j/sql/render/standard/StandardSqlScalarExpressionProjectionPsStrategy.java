package ch.lazymaple.f4j.sql.render.standard;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.AS;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.query.ScalarExpressionProjection;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.ScalarExpressionProjectionPsStrategy;

public class StandardSqlScalarExpressionProjectionPsStrategy implements ScalarExpressionProjectionPsStrategy {
    @Override
    public PreparedStatementSpec handle(
            ScalarExpressionProjection scalarExpressionProjection,
            AstToPreparedStatementSpecVisitor renderer,
            AstContext ctx) {
        PreparedStatementSpec.Builder spec =
                renderer.spec().append(scalarExpressionProjection.expression().accept(renderer, ctx));
        String alias = scalarExpressionProjection.as().name();
        if (!alias.isBlank()) {
            spec.syntax(AS).name(alias);
        }
        return spec.build();
    }
}
