package ch.lazymaple.f4j.sql.render.standard;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.CLOSE;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.COMMA;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.SUBSTRING;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.expression.NullScalarExpression;
import ch.lazymaple.f4j.sql.ast.function.Substring;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.SubstringPsStrategy;

public class StandardSqlSubstringPsStrategy implements SubstringPsStrategy {

    @Override
    public PreparedStatementSpec handle(
            Substring substring, AstToPreparedStatementSpecVisitor astToPsSpecVisitor, AstContext ctx) {
        PreparedStatementSpec.Builder spec = astToPsSpecVisitor
                .spec()
                .syntax(SUBSTRING)
                .append(substring.expression().accept(astToPsSpecVisitor, ctx))
                .syntax(COMMA)
                .append(substring.startPosition().accept(astToPsSpecVisitor, ctx));
        if (!(substring.length() instanceof NullScalarExpression)) {
            spec.syntax(COMMA).append(substring.length().accept(astToPsSpecVisitor, ctx));
        }
        return spec.syntax(CLOSE).build();
    }
}
