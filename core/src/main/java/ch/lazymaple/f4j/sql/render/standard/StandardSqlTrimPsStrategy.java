package ch.lazymaple.f4j.sql.render.standard;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.CLOSE;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.FROM;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.SPACE;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.TRIM;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.expression.ScalarExpression;
import ch.lazymaple.f4j.sql.ast.function.Trim;
import ch.lazymaple.f4j.sql.ast.function.Trim.TrimMode;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.TrimPsStrategy;

public class StandardSqlTrimPsStrategy implements TrimPsStrategy {

    @Override
    public PreparedStatementSpec handle(
            Trim functionCall, AstToPreparedStatementSpecVisitor astToPsSpecVisitor, AstContext ctx) {
        final TrimMode mode = functionCall.mode();
        final ScalarExpression charactersToRemove = functionCall.charactersToRemove();
        final PreparedStatementSpec.Builder spec = astToPsSpecVisitor.spec().syntax(TRIM);
        if (mode != null) {
            spec.syntax(mode);
        }
        if (mode != null && charactersToRemove != null) {
            spec.syntax(SPACE);
        }
        if (charactersToRemove != null) {
            spec.append(charactersToRemove.accept(astToPsSpecVisitor, ctx));
        }
        if (mode != null || charactersToRemove != null) {
            spec.syntax(FROM);
        }
        return spec.append(functionCall.stringExpression().accept(astToPsSpecVisitor, ctx))
                .syntax(CLOSE)
                .build();
    }
}
