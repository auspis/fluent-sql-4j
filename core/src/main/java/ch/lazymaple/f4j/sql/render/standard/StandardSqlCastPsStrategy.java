package ch.lazymaple.f4j.sql.render.standard;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.AS;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.CAST;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.CLOSE;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.expression.Cast;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.CastPsStrategy;

public class StandardSqlCastPsStrategy implements CastPsStrategy {

    @Override
    public PreparedStatementSpec handle(
            Cast cast, AstToPreparedStatementSpecVisitor astToPsSpecVisitor, AstContext ctx) {
        return astToPsSpecVisitor
                .spec()
                .syntax(CAST)
                .append(cast.expression().accept(astToPsSpecVisitor, ctx))
                .syntax(AS)
                .append(cast.dataType().accept(astToPsSpecVisitor, ctx))
                .syntax(CLOSE)
                .build();
    }
}
