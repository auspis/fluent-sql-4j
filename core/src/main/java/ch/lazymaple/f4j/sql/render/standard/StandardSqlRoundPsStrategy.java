package ch.lazymaple.f4j.sql.render.standard;

import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.CLOSE;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.COMMA;
import static ch.lazymaple.f4j.sql.render.standard.StandardSqlSyntax.ROUND;

import ch.lazymaple.f4j.sql.ast.AstContext;
import ch.lazymaple.f4j.sql.ast.expression.NullScalarExpression;
import ch.lazymaple.f4j.sql.ast.function.Round;
import ch.lazymaple.f4j.sql.render.AstToPreparedStatementSpecVisitor;
import ch.lazymaple.f4j.sql.render.PreparedStatementSpec;
import ch.lazymaple.f4j.sql.render.strategy.RoundPsStrategy;

public class StandardSqlRoundPsStrategy implements RoundPsStrategy {

    @Override
    public PreparedStatementSpec handle(
            Round round, AstToPreparedStatementSpecVisitor astToPsSpecVisitor, AstContext ctx) {
        PreparedStatementSpec.Builder spec = astToPsSpecVisitor
                .spec()
                .syntax(ROUND)
                .append(round.numericExpression().accept(astToPsSpecVisitor, ctx));
        if (!(round.decimalPlaces() instanceof NullScalarExpression)) {
            spec.syntax(COMMA).append(round.decimalPlaces().accept(astToPsSpecVisitor, ctx));
        }
        return spec.syntax(CLOSE).build();
    }
}
