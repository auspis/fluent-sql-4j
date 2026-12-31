package ch.lazymaple.f4j.sql.render.standard;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.CLOSE;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.COMMA;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.CONCAT;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.CONCAT_WS;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.function.Concat;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.ConcatPsStrategy;

public class StandardSqlConcatPsStrategy implements ConcatPsStrategy {

    @Override
    public PreparedStatementSpec handle(
            Concat concat, AstToPreparedStatementSpecVisitor astToPsSpecVisitor, AstContext ctx) {
        PreparedStatementSpec.Builder spec = astToPsSpecVisitor.spec();
        if (concat.separator().isEmpty()) {
            spec.syntax(CONCAT);
        } else {
            spec.syntax(CONCAT_WS).value(concat.separator()).syntax(COMMA);
        }
        return spec.join(
                        COMMA,
                        concat.stringExpressions().stream()
                                .map(expression -> expression.accept(astToPsSpecVisitor, ctx))
                                .toList())
                .syntax(CLOSE)
                .build();
    }
}
