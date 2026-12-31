package ch.lazymaple.f4j.sql.render.standard;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.CLOSE;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.FROM;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.SPACE;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.TRIM;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.function.Trim;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.TrimPsStrategy;

public class StandardSqlTrimPsStrategy implements TrimPsStrategy {

    @Override
    public PreparedStatementSpec handle(
            Trim functionCall, AstToPreparedStatementSpecVisitor astToPsSpecVisitor, AstContext ctx) {
        PreparedStatementSpec.Builder spec = astToPsSpecVisitor.spec().syntax(TRIM);
        if (functionCall.mode() != null) {
            spec.syntax(functionCall.mode()).syntax(SPACE);
        }
        if (functionCall.charactersToRemove() != null) {
            spec.append(functionCall.charactersToRemove().accept(astToPsSpecVisitor, ctx))
                    .syntax(FROM);
        }
        return spec.append(functionCall.stringExpression().accept(astToPsSpecVisitor, ctx))
                .syntax(CLOSE)
                .build();
    }
}
